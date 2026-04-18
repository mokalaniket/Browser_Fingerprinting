package com.browserfingerprint.portal.repository;

import com.browserfingerprint.portal.model.GuestEventDocument;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface GuestEventRepository extends MongoRepository<GuestEventDocument, String> {
    List<GuestEventDocument> findByOrderByOccurredAtDesc(Pageable pageable);
}
