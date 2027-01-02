package com.agriplatform.documents;

import com.agriplatform.documents.api.TradeDocuments.Status;
import com.agriplatform.shared.BaseRecord;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "trade_documents")
class TradeDocument extends BaseRecord {
    UUID orderId;
    UUID documentTypeId;
    String fileName;
    @Column(length = 120)
    String fileKey;
    @Enumerated(EnumType.STRING)
    Status status;
    String reason;
    LocalDate issuedOn;
    LocalDate expiresOn;

    protected TradeDocument() {}

    TradeDocument(UUID id, UUID orderId, UUID type, Status status, String fileName) {
        super(id);
        this.orderId = orderId;
        this.documentTypeId = type;
        this.status = status;
        this.fileName = fileName;
    }
}
