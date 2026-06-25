package com.health.interpreter.service;

import com.health.interpreter.entity.ReferenceRange;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SeverityEngineServiceTest {

    private SeverityEngineService severityEngineService;
    private ReferenceRange range;

    @BeforeEach
    public void setUp() {
        severityEngineService = new SeverityEngineService();
        range = new ReferenceRange();
        range.setTestName("Ferritin");
        range.setMinValue(20.0);
        range.setMaxValue(300.0);
    }

    @Test
    public void testNormalValue() {
        String result = severityEngineService.classifySeverity(150.0, range);
        assertEquals("NORMAL", result);
    }

    @Test
    public void testMildlyLow() {
        // 18 is 90% of min (20), which is between 85% and 100%
        String result = severityEngineService.classifySeverity(18.0, range);
        assertEquals("MILDLY_LOW", result);
    }

    @Test
    public void testModeratelyLow() {
        // 15 is 75% of min (20), which is between 70% and 85%
        String result = severityEngineService.classifySeverity(15.0, range);
        assertEquals("MODERATELY_LOW", result);
    }

    @Test
    public void testSeverelyLow() {
        // 10 is 50% of min (20), which is less than 70%
        String result = severityEngineService.classifySeverity(10.0, range);
        assertEquals("SEVERELY_LOW", result);
    }

    @Test
    public void testMildlyHigh() {
        // 330 is 1.1x of max (300), which is between 1.0 and 1.15
        String result = severityEngineService.classifySeverity(330.0, range);
        assertEquals("MILDLY_HIGH", result);
    }

    @Test
    public void testModeratelyHigh() {
        // 360 is 1.2x of max (300), which is between 10% and 25% deviation
        String result = severityEngineService.classifySeverity(360.0, range);
        assertEquals("MODERATELY_HIGH", result);
    }

    @Test
    public void testSeverelyHigh() {
        // 450 is 1.5x of max (300), which is more than 1.35
        String result = severityEngineService.classifySeverity(450.0, range);
        assertEquals("SEVERELY_HIGH", result);
    }
}
