package com.minehaul.ussd.repository;

import com.minehaul.ussd.model.UssdSession;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UssdSessionRepository extends MongoRepository<UssdSession, String> {
    Optional<UssdSession> findByPhoneNumberAndActiveTrue(String phoneNumber);
    Optional<UssdSession> findBySessionId(String sessionId);
}

