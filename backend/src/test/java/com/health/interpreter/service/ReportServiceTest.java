package com.health.interpreter.service;

import com.health.interpreter.dto.DashboardSummaryResponse;
import com.health.interpreter.entity.Report;
import com.health.interpreter.entity.User;
import com.health.interpreter.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

public class ReportServiceTest {

    @InjectMocks
    private ReportService reportService;

    @Mock
    private ReportRepository reportRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TestResultRepository testResultRepository;

    @Mock
    private HealthPatternRepository healthPatternRepository;

    @Mock
    private DoctorQuestionRepository doctorQuestionRepository;

    private User testUser;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@health.com");
    }

    @Test
    public void testGetDashboardSummaryEmpty() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(reportRepository.findByUser(testUser)).thenReturn(new ArrayList<>());

        DashboardSummaryResponse summary = reportService.getDashboardSummary("testuser");
        
        assertEquals(0, summary.totalReports());
        assertEquals(100, summary.averageHealthScore());
    }

    @Test
    public void testGetDashboardSummaryWithReports() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        List<Report> reports = new ArrayList<>();
        Report r1 = new Report();
        r1.setHealthScore(90);
        reports.add(r1);

        Report r2 = new Report();
        r2.setHealthScore(80);
        reports.add(r2);

        when(reportRepository.findByUser(testUser)).thenReturn(reports);
        when(testResultRepository.findByReport(r1)).thenReturn(new ArrayList<>());
        when(testResultRepository.findByReport(r2)).thenReturn(new ArrayList<>());
        when(healthPatternRepository.findByReport(r1)).thenReturn(new ArrayList<>());
        when(healthPatternRepository.findByReport(r2)).thenReturn(new ArrayList<>());
        when(doctorQuestionRepository.findByReport(r1)).thenReturn(new ArrayList<>());
        when(doctorQuestionRepository.findByReport(r2)).thenReturn(new ArrayList<>());

        DashboardSummaryResponse summary = reportService.getDashboardSummary("testuser");

        assertEquals(2, summary.totalReports());
        assertEquals(85, summary.averageHealthScore()); // (90 + 80) / 2 = 85
    }
}
