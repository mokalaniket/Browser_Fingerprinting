package com.example.guestfingerprint.repository;

import com.example.guestfingerprint.model.GuestSession;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

public interface GuestSessionRepository extends MongoRepository<GuestSession, String> {
    Optional<GuestSession> findByFingerprintId(String fingerprintId);
}
