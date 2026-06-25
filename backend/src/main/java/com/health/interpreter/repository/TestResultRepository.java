package com.health.interpreter.repository;

import com.health.interpreter.entity.Report;
import com.health.interpreter.entity.TestResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestResultRepository extends JpaRepository<TestResult, Long> {
    List<TestResult> findByReport(Report report);
    List<TestResult> findByReportId(Long reportId);
}
