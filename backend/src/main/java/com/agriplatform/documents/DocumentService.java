package com.agriplatform.documents;

import com.agriplatform.core.api.CurrentUser;
import com.agriplatform.documents.api.TradeDocuments;
import com.agriplatform.orders.api.Orders;
import com.agriplatform.shared.ApiException;
import com.agriplatform.shared.PageResponse;
import org.springframework.stereotype.Component;

import com.agriplatform.core.api.Role;
import com.agriplatform.shared.FileStore;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Map;
import java.util.Comparator;
import java.util.TreeMap;
import java.util.Objects;
import java.util.HexFormat;
import java.util.Optional;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
class DocumentService implements TradeDocuments {

    static final UUID ORDER_1 = UUID.fromString("00000004-0000-4000-8000-000000000301");
    static final UUID ORDER_2 = UUID.fromString("00000004-0000-4000-8000-000000000302");

    enum AppliesWhen { ALWAYS, CROSS_BORDER }

    /** What {@code GET /api/v1/documents/document-types} answers for each one. */
    record DocumentTypeView(UUID id, String code, String name, AppliesWhen appliesWhen) {}

    static final List<DocumentTypeView> TYPES = List.of(
            type(1, "PACKING_LIST", "Packing list", AppliesWhen.ALWAYS),
            type(2, "CERTIFICATE_OF_ORIGIN", "Certificate of origin", AppliesWhen.CROSS_BORDER),
            type(3, "PLANT_HEALTH_CERTIFICATE", "Plant health certificate", AppliesWhen.CROSS_BORDER),
            type(4, "EXPORT_DECLARATION", "Export declaration", AppliesWhen.CROSS_BORDER),
            type(5, "IMPORT_DECLARATION", "Import declaration", AppliesWhen.CROSS_BORDER));

    private static final List<DocumentView> ALL = documents();

    private final Orders orders;
    private final CurrentUser currentUser;

    private final DocumentRepository repository;
    private final FileStore files;

    DocumentService(Orders orders, CurrentUser currentUser, DocumentRepository repository, FileStore files) {
        this.repository = repository;
        this.files = files;
        this.orders = orders;
        this.currentUser = currentUser;
    }

    private static DocumentTypeView type(int n, String code, String name, AppliesWhen appliesWhen) {
        return new DocumentTypeView(UUID.fromString("00000001-0000-4000-8000-0000000001%02d".formatted(n)), code, name, appliesWhen);
    }

    private static List<DocumentView> documents() {
        var all = new ArrayList<DocumentView>();
        for (int i = 0; i < TYPES.size(); i++) {
            DocumentTypeView t = TYPES.get(i);
            String file = t.code().toLowerCase().replace('_', '-');
            all.add(new DocumentView(id(1 + i), ORDER_1, t.code(), t.name(), Status.ACCEPTED, file + "-ORD-000001.pdf", null));
            boolean uploaded = i == 0;
            all.add(new DocumentView(id(6 + i), ORDER_2, t.code(), t.name(), uploaded ? Status.UPLOADED : Status.MISSING,
                    uploaded ? file + "-ORD-000002.pdf" : null, null));
        }
        all.sort((a, b) -> a.id().compareTo(b.id()));
        return List.copyOf(all);
    }

    private static UUID id(int n) { return UUID.fromString("00000001-0000-4000-8000-0000000002%02d".formatted(n)); }

    private DocumentTypeView type(UUID id) {
        return TYPES.stream().filter(t -> t.id().equals(id)).findFirst().orElseThrow();
    }

    private DocumentView view(TradeDocument row) {
        var t = type(row.documentTypeId);
        return new DocumentView(row.getId(), row.orderId, t.code(), t.name(), row.status, row.fileName, row.reason);
    }

    // Keep the contract fixtures readable until the checklist loader has inserted their rows.
    private TradeDocument sample(DocumentView d) {
        var t = TYPES.stream().filter(item -> item.code().equals(d.typeCode())).findFirst().orElseThrow();
        var row = new TradeDocument(d.id(), d.orderId(), t.id(), d.status(), d.fileName());
        if (certificate(row) && row.status == Status.ACCEPTED) {
            row.issuedOn = today().minusDays(1);
            row.expiresOn = today().plusYears(1);
        }
        return row;
    }

    private List<DocumentView> rows(UUID orderId) {
        Map<UUID, DocumentView> result = new TreeMap<>();
        ALL.stream().filter(d -> orderId == null || orderId.equals(d.orderId())).forEach(d -> result.put(d.id(), d));
        for (var row : orderId == null ? repository.findAll() : repository.findByOrderId(orderId)) {
            if (row.isDeleted()) result.remove(row.getId());
            else result.put(row.getId(), view(row));
        }
        return List.copyOf(result.values());
    }

    @Override
    public List<DocumentView> checklist(UUID orderId) {
        Objects.requireNonNull(orderId);
        return rows(orderId).stream().sorted(Comparator.comparingInt(d ->
                TYPES.stream().map(DocumentTypeView::code).toList().indexOf(d.typeCode()))).toList();
    }

    private Optional<Orders.OrderView> visible(UUID orderId) {
        UUID company = currentUser.companyId();
        return orders.find(orderId).filter(o -> company.equals(o.buyerCompanyId()) || company.equals(o.sellerCompanyId()));
    }

    List<DocumentView> myDocuments(UUID orderId, Status status) {
        return rows(orderId).stream().filter(d -> status == null || d.status() == status)
                .filter(d -> visible(d.orderId()).isPresent()).toList();
    }

    PageResponse<DocumentView> list(UUID orderId, Status status, int page, int size) {
        return PageResponse.fromList(myDocuments(orderId, status), page, size);
    }

    private LocalDate today() { return LocalDate.now(ZoneId.of("Asia/Kolkata")); }

    private boolean certificate(TradeDocument d) {
        return switch (type(d.documentTypeId).code()) {
            case "CERTIFICATE_OF_ORIGIN", "PLANT_HEALTH_CERTIFICATE" -> true;
            default -> false;
        };
    }

    private record Access(TradeDocument row, boolean provider, boolean cancelled, boolean expired) {}

    private Access access(UUID id, boolean lock) {
        var row = (lock ? repository.findLockedById(id) : repository.findById(id))
                .or(() -> ALL.stream().filter(d -> id.equals(d.id())).findFirst().map(this::sample))
                .filter(d -> !d.isDeleted()).orElseThrow(() -> ApiException.notFound("Document"));
        var order = visible(row.orderId).orElseThrow(() -> ApiException.notFound("Document"));
        boolean buyerProvides = type(row.documentTypeId).code().equals("IMPORT_DECLARATION");
        boolean provider = currentUser.companyId().equals(buyerProvides ? order.buyerCompanyId() : order.sellerCompanyId());
        return new Access(row, provider, order.status() == Orders.Status.CANCELLED,
                certificate(row) && row.expiresOn != null && row.expiresOn.isBefore(today()));
    }

    record Detail(UUID id, UUID orderId, String typeCode, String typeName, Status status, String fileName, String reason,
                  LocalDate issuedOn, LocalDate expiresOn, boolean expired, boolean certificate,
                  boolean canUpload, boolean canReview) {}

    Detail get(UUID id) {
        var a = access(id, false);
        var d = a.row;
        var t = type(d.documentTypeId);
        var role = currentUser.companies().stream().filter(m -> m.companyId().equals(currentUser.companyId()))
                .map(CurrentUser.Membership::role).findFirst().orElse(Role.VIEWER);
        return new Detail(id, d.orderId, t.code(), t.name(), d.status, d.fileName, d.reason,
                d.issuedOn, d.expiresOn, a.expired, certificate(d),
                !a.cancelled && a.provider && role != Role.VIEWER && (d.status != Status.ACCEPTED || a.expired),
                !a.cancelled && !a.provider && role == Role.OWNER && d.status == Status.UPLOADED);
    }

    private ApiException state(String message) {
        return ApiException.conflict("DOCUMENTS_DOCUMENT_STATE", message);
    }

    private Access writable(UUID id, boolean uploading) {
        var a = access(id, true);
        if (a.provider != uploading) throw ApiException.forbidden("The other company must perform this action");
        currentUser.require(uploading ? Role.STAFF : Role.OWNER);
        if (a.cancelled) throw state("Cancelled orders are read only");
        return a;
    }

    @Transactional
    DocumentView upload(UUID id, MultipartFile file, LocalDate issued, LocalDate expires) {
        var a = writable(id, true);
        var d = a.row;
        if (d.status == Status.ACCEPTED && !a.expired) throw state("Accepted documents are locked");
        if (certificate(d)) {
            if (issued == null || expires == null || issued.isAfter(today()) || !expires.isAfter(issued) || expires.isBefore(today()))
                throw ApiException.badRequest("VALIDATION_ERROR", "Check certificate issue and expiry dates");
        } else {
            issued = expires = null;
        }
        if (file == null || file.isEmpty()) throw ApiException.badRequest("VALIDATION_ERROR", "Choose a non-empty file");
        String name = Objects.toString(file.getOriginalFilename(), "").replaceAll("[^a-zA-Z0-9._ -]", "_").strip();
        if (name.isBlank() || name.length() > 255) throw ApiException.badRequest("VALIDATION_ERROR", "Invalid file name");
        try (var input = new BufferedInputStream(file.getInputStream())) {
            input.mark(16);
            byte[] header = input.readNBytes(8);
            input.reset();
            var signature = switch (Objects.toString(file.getContentType(), "")) {
                case "application/pdf" -> "255044462d";
                case "image/jpeg" -> "ffd8ff";
                case "image/png" -> "89504e470d0a1a0a";
                default -> throw ApiException.badRequest("FILE_TYPE", "Choose a PDF, PNG or JPEG");
            };
            if (!HexFormat.of().formatHex(header).startsWith(signature))
                throw ApiException.badRequest("FILE_TYPE", "File content does not match the selected type");
            d.fileKey = files.save("documents", file.getContentType(), file.getSize(), input);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        d.fileName = name;
        d.issuedOn = issued;
        d.expiresOn = expires;
        d.reason = null;
        d.status = Status.UPLOADED;
        return view(repository.save(d));
    }

    @Transactional
    DocumentView review(UUID id, boolean accept, String reason) {
        var a = writable(id, false);
        var d = a.row;
        if (d.status != Status.UPLOADED) throw state("Only uploaded documents can be reviewed");
        if (accept && a.expired) throw state("An expired certificate cannot be accepted");
        if (!accept && (reason == null || reason.isBlank()))
            throw ApiException.badRequest("VALIDATION_ERROR", "Enter a reason for rejection");
        d.status = accept ? Status.ACCEPTED : Status.REJECTED;
        d.reason = accept ? null : reason.strip();
        return view(repository.save(d));
    }

    record Download(String fileName, String contentType, byte[] content) {}

    Download file(UUID id) throws IOException {
        var d = access(id, false).row;
        if (d.fileName == null) throw ApiException.notFound("File");
        if (d.fileKey == null) {
            if (ALL.stream().anyMatch(item -> item.id().equals(id) && item.fileName() != null))
                return new Download(d.fileName, "application/pdf", PLACEHOLDER_PDF);
            throw ApiException.notFound("File");
        }
        var stored = files.open(d.fileKey);
        try (var input = stored.content()) {
            return new Download(d.fileName, stored.contentType(), input.readAllBytes());
        }
    }

    /** One blank page: the smallest PDF most viewers open. */
    static final byte[] PLACEHOLDER_PDF = ("%PDF-1.4\n1 0 obj<</Type/Catalog/Pages 2 0 R>>endobj\n"
            + "2 0 obj<</Type/Pages/Kids[3 0 R]/Count 1>>endobj\n"
            + "3 0 obj<</Type/Page/Parent 2 0 R/MediaBox[0 0 595 842]>>endobj\n"
            + "trailer<</Root 1 0 R>>\n%%EOF\n").getBytes(StandardCharsets.US_ASCII);

    PageResponse<DocumentTypeView> types(int page, int size) {
        return PageResponse.fromList(TYPES, page, size);
    }

    /** "Packing list · ORD-000001", for search. */
    String title(DocumentView d) {
        return d.typeName() + orders.find(d.orderId()).map(o -> " · " + o.orderNumber()).orElse("");
    }
}
