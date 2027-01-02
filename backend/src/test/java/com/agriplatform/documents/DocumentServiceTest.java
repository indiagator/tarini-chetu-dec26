package com.agriplatform.documents;

import com.agriplatform.core.api.CurrentUser;
import com.agriplatform.core.api.Role;
import com.agriplatform.orders.api.Orders;
import com.agriplatform.shared.ApiException;
import com.agriplatform.shared.FileStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

import static com.agriplatform.documents.api.TradeDocuments.Status.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class DocumentServiceTest {
    final UUID buyer = UUID.randomUUID(), seller = UUID.randomUUID();
    final UUID certificate = UUID.fromString("00000001-0000-4000-8000-000000000207");
    final UUID export = UUID.fromString("00000001-0000-4000-8000-000000000209");
    final UUID order = DocumentService.ORDER_2;
    final CurrentUser user = mock(CurrentUser.class);
    final Orders orders = mock(Orders.class);
    final FileStore files = mock(FileStore.class);
    final DocumentRepository repo = mock(DocumentRepository.class);
    final DocumentService service = new DocumentService(orders, user, repo, files);
    final Map<UUID, TradeDocument> rows = new HashMap<>();
    final MockMultipartFile pdf = new MockMultipartFile("file", "proof.pdf", "application/pdf", DocumentService.PLACEHOLDER_PDF);

    void orderStatus(Orders.Status status) {
        when(orders.find(order)).thenReturn(Optional.of(new Orders.OrderView(order, "ORD-000002", buyer, seller,
                0L, null, status, null, null, List.of())));
    }

    @BeforeEach
    void setup() {
        orderStatus(Orders.Status.CONFIRMED);
        when(user.companyId()).thenReturn(seller);
        when(repo.findById(any())).thenAnswer(i -> Optional.ofNullable(rows.get(i.getArgument(0))));
        when(repo.findLockedById(any())).thenAnswer(i -> Optional.ofNullable(rows.get(i.getArgument(0))));
        when(repo.findByOrderId(order)).thenAnswer(i -> List.copyOf(rows.values()));
        when(repo.save(any())).thenAnswer(i -> {
            TradeDocument row = i.getArgument(0);
            rows.put(row.getId(), row);
            return row;
        });
        when(files.save(eq("documents"), eq("application/pdf"), anyLong(), any())).thenReturn("key");
    }

    @Test
    void uploadRejectReplaceAcceptAndLock() throws Exception {
        assertThat(service.upload(export, pdf, null, null).status()).isEqualTo(UPLOADED);
        verify(user).require(Role.STAFF);
        when(user.companyId()).thenReturn(buyer);
        when(files.open("key")).thenReturn(new FileStore.StoredFile("application/pdf", pdf.getSize(),
                new ByteArrayInputStream(pdf.getBytes())));
        assertThat(service.file(export).content()).isEqualTo(pdf.getBytes());
        assertThatThrownBy(() -> service.review(export, false, " ")).isInstanceOf(ApiException.class);
        assertThat(service.review(export, false, " illegible ").reason()).isEqualTo("illegible");
        when(user.companyId()).thenReturn(seller);
        assertThat(service.upload(export, pdf, null, null).reason()).isNull();
        when(user.companyId()).thenReturn(buyer);
        assertThat(service.review(export, true, null).status()).isEqualTo(ACCEPTED);
        verify(user, atLeastOnce()).require(Role.OWNER);
        assertThat(service.checklist(order).get(3).status()).isEqualTo(ACCEPTED);
        when(user.companyId()).thenReturn(seller);
        assertThatThrownBy(() -> service.upload(export, pdf, null, null)).hasMessageContaining("locked");
    }

    @Test
    void buyerUploadsImportDeclarationAndSellerOwnerReviews() {
        var declaration = UUID.fromString("00000001-0000-4000-8000-000000000210");
        assertThatThrownBy(() -> service.upload(declaration, pdf, null, null)).hasMessageContaining("other company");
        when(user.companyId()).thenReturn(buyer);
        service.upload(declaration, pdf, null, null);
        assertThatThrownBy(() -> service.review(declaration, true, null)).hasMessageContaining("other company");
        when(user.companyId()).thenReturn(seller);
        doThrow(ApiException.forbidden("Owner required")).when(user).require(Role.OWNER);
        assertThatThrownBy(() -> service.review(declaration, true, null)).hasMessage("Owner required");
        assertThat(service.get(declaration).status()).isEqualTo(UPLOADED);
        doNothing().when(user).require(Role.OWNER);
        assertThat(service.review(declaration, true, null).status()).isEqualTo(ACCEPTED);
    }

    @Test
    void plantHealthCertificateRejectsInvalidDatesBeforeSaving() {
        var plant = UUID.fromString("00000001-0000-4000-8000-000000000208");
        var today = LocalDate.now(ZoneId.of("Asia/Kolkata"));
        assertThatThrownBy(() -> service.upload(plant, pdf, today, today)).isInstanceOf(ApiException.class);
        assertThatThrownBy(() -> service.upload(plant, pdf, today.plusDays(1), today.plusDays(2)))
                .isInstanceOf(ApiException.class);
        assertThatThrownBy(() -> service.upload(plant, pdf, today, null)).isInstanceOf(ApiException.class);
        verifyNoInteractions(files);
        assertThat(service.get(plant).status()).isEqualTo(MISSING);
    }

    @Test
    void invalidReplacementLeavesCurrentFileAlone() {
        service.upload(export, pdf, null, null);
        for (byte[] invalid : List.of(new byte[0], new byte[]{1, 2})) {
            var bad = new MockMultipartFile("file", "bad.pdf", "application/pdf", invalid);
            assertThatThrownBy(() -> service.upload(export, bad, null, null)).isInstanceOf(ApiException.class);
        }
        assertThat(service.get(export).fileName()).isEqualTo("proof.pdf");
        verify(files, times(1)).save(any(), any(), anyLong(), any());
    }

    @Test
    void accessAndCancellation() {
        assertThatThrownBy(() -> service.review(export, true, null)).hasMessageContaining("other company");
        when(user.companyId()).thenReturn(UUID.randomUUID());
        assertThatThrownBy(() -> service.file(export)).hasMessageContaining("not found");
        when(user.companyId()).thenReturn(seller);
        orderStatus(Orders.Status.CANCELLED);
        assertThatThrownBy(() -> service.upload(export, pdf, null, null)).hasMessageContaining("Cancelled");
        orderStatus(Orders.Status.CONFIRMED);
        doThrow(ApiException.forbidden("Viewer")).when(user).require(Role.STAFF);
        assertThatThrownBy(() -> service.upload(export, pdf, null, null)).hasMessage("Viewer");
        verifyNoInteractions(files);
    }

    @Test
    void certificateExpiryBoundaryAndRenewal() {
        var today = LocalDate.now(ZoneId.of("Asia/Kolkata"));
        var issued = today.minusDays(10);
        assertThatThrownBy(() -> service.upload(certificate, pdf, null, null)).isInstanceOf(ApiException.class);
        assertThatThrownBy(() -> service.upload(certificate, pdf, issued, today.minusDays(1))).isInstanceOf(ApiException.class);
        service.upload(certificate, pdf, issued, today);
        when(user.companyId()).thenReturn(buyer);
        rows.get(certificate).expiresOn = today.minusDays(1);
        assertThatThrownBy(() -> service.review(certificate, true, null)).hasMessageContaining("expired");
        rows.get(certificate).expiresOn = today;
        service.review(certificate, true, null);
        rows.get(certificate).expiresOn = today.minusDays(1);
        when(user.companyId()).thenReturn(seller);
        assertThat(service.upload(certificate, pdf, today, today.plusDays(1)).status()).isEqualTo(UPLOADED);
    }
}
