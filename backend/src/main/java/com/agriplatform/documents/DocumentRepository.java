package com.agriplatform.documents;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface DocumentRepository extends JpaRepository<TradeDocument, UUID> {
    List<TradeDocument> findByOrderId(UUID orderId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<TradeDocument> findLockedById(UUID id);
}
