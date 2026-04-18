package com.browserfingerprint.portal.repository;

import com.browserfingerprint.portal.model.GuestSessionDocument;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface GuestSessionRepository extends MongoRepository<GuestSessionDocument, String> {
    List<GuestSessionDocument> findByFingerprintId(String fingerprintId);
    List<GuestSessionDocument> findByOrderByLastSeenDesc(Pageable pageable);
}
