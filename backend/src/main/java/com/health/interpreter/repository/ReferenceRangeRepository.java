package com.health.interpreter.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.health.interpreter.entity.ReferenceRange;
@Repository
public interface ReferenceRangeRepository extends JpaRepository<ReferenceRange, Long> {
    
    @Query("SELECT r FROM ReferenceRange r WHERE LOWER(r.testName) = LOWER(:testName) " +
           "AND (r.gender = :gender OR r.gender = 'ALL') " +
           "AND :age >= r.minAge AND :age <= r.maxAge")
    List<ReferenceRange> findMatchingRanges(String testName, String gender, int age);

    List<ReferenceRange> findByTestNameIgnoreCase(String testName);
}
