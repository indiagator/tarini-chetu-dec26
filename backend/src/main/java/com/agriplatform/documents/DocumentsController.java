package com.agriplatform.documents;

import com.agriplatform.documents.DocumentService.DocumentTypeView;
import com.agriplatform.documents.api.TradeDocuments.DocumentView;
import com.agriplatform.documents.api.TradeDocuments.Status;
import com.agriplatform.shared.PageResponse;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;
import java.io.IOException;
import java.time.LocalDate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/documents")
class DocumentsController {

    private final DocumentService documents;

    DocumentsController(DocumentService documents) { this.documents = documents; }

    @GetMapping("/document-types")
    PageResponse<DocumentTypeView> types(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return documents.types(page, size);
    }

    @GetMapping("/trade-documents")
    PageResponse<DocumentView> list(@RequestParam(required = false) UUID orderId, @RequestParam(required = false) Status status,
                                    @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return documents.list(orderId, status, page, size);
    }

    @GetMapping("/trade-documents/{id}")
    DocumentService.Detail get(@PathVariable UUID id) {
        return documents.get(id);
    }

    @PostMapping("/trade-documents/{id}/file")
    DocumentView upload(@PathVariable UUID id, @RequestParam(required = false) MultipartFile file,
                        @RequestParam(required = false) LocalDate issuedOn,
                        @RequestParam(required = false) LocalDate expiresOn) {
        return documents.upload(id, file, issuedOn, expiresOn);
    }

    @PostMapping("/trade-documents/{id}/accept")
    DocumentView accept(@PathVariable UUID id) {
        return documents.review(id, true, null);
    }

    record Rejection(String reason) {}

    @PostMapping("/trade-documents/{id}/reject")
    DocumentView reject(@PathVariable UUID id, @RequestBody(required = false) Rejection body) {
        return documents.review(id, false, body == null ? null : body.reason());
    }

    @GetMapping("/trade-documents/{id}/file")
    ResponseEntity<byte[]> file(@PathVariable UUID id) throws IOException {
        var file = documents.file(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(file.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline().filename(file.fileName()).build().toString())
                .body(file.content());
    }
}
