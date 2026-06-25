package com.health.interpreter.repository;

import com.health.interpreter.entity.AnalysisHistory;
import com.health.interpreter.entity.Report;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnalysisHistoryRepository extends JpaRepository<AnalysisHistory, Long> {
    List<AnalysisHistory> findByReportOrderByCreatedAtAsc(Report report);
    List<AnalysisHistory> findByReportId(Long reportId);
}
