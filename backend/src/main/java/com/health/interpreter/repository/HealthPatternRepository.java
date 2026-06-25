package com.health.interpreter.repository;

import com.health.interpreter.entity.HealthPattern;
import com.health.interpreter.entity.Report;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HealthPatternRepository extends JpaRepository<HealthPattern, Long> {
    List<HealthPattern> findByReport(Report report);
    List<HealthPattern> findByReportId(Long reportId);
}
