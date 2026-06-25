package com.health.interpreter.repository;

import com.health.interpreter.entity.DoctorQuestion;
import com.health.interpreter.entity.Report;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DoctorQuestionRepository extends JpaRepository<DoctorQuestion, Long> {
    List<DoctorQuestion> findByReport(Report report);
    List<DoctorQuestion> findByReportId(Long reportId);
}
