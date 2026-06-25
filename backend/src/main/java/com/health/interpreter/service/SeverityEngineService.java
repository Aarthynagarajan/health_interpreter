package com.health.interpreter.service;

import com.health.interpreter.entity.ReferenceRange;
import org.springframework.stereotype.Service;

@Service
public class SeverityEngineService {

    public String classifySeverity(Double value, ReferenceRange range) {
        if (range == null || value == null) {
            return "NORMAL"; // Fallback if no reference range is configured
        }
        return classifySeverity(value, range.getMinValue(), range.getMaxValue());
    }

    public String classifySeverity(Double value, Double min, Double max) {
        if (value == null) {
            return "NORMAL";
        }
        if (min == null && max == null) {
            return "NORMAL";
        }

        // Only maximum is defined (e.g. Glucose < 100)
        if (min == null) {
            if (value <= max) {
                return "NORMAL";
            } else {
                double deviation = (value - max) / max;
                if (deviation <= 0.10) return "MILDLY_HIGH";
                if (deviation <= 0.25) return "MODERATELY_HIGH";
                return "SEVERELY_HIGH";
            }
        }

        // Only minimum is defined (e.g. eGFR > 90)
        if (max == null) {
            if (value >= min) {
                return "NORMAL";
            } else {
                double deviation = (min - value) / min;
                if (deviation <= 0.10) return "MILDLY_LOW";
                if (deviation <= 0.25) return "MODERATELY_LOW";
                return "SEVERELY_LOW";
            }
        }

        // Both min and max are defined
        if (value >= min && value <= max) {
            return "NORMAL";
        }

        if (value < min) {
            double deviation = (min - value) / min;
            if (deviation <= 0.10) return "MILDLY_LOW";
            if (deviation <= 0.25) return "MODERATELY_LOW";
            return "SEVERELY_LOW";
        } else {
            double deviation = (value - max) / max;
            if (deviation <= 0.10) return "MILDLY_HIGH";
            if (deviation <= 0.25) return "MODERATELY_HIGH";
            return "SEVERELY_HIGH";
        }
    }
}
