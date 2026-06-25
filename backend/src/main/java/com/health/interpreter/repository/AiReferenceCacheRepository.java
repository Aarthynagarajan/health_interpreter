package com.health.interpreter.repository;

import com.health.interpreter.entity.AiReferenceCache;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AiReferenceCacheRepository extends JpaRepository<AiReferenceCache, Long> {
    Optional<AiReferenceCache> findByTestNameIgnoreCase(String testName);
}
