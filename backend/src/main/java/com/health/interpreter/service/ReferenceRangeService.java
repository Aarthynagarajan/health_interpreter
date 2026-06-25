package com.health.interpreter.service;

import com.health.interpreter.entity.ReferenceRange;
import com.health.interpreter.repository.ReferenceRangeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReferenceRangeService {

    @Autowired
    private ReferenceRangeRepository referenceRangeRepository;

    public ReferenceRange findRange(String testName, String gender, int age) {
        // Look up gender specific or general 'ALL' ranges matching testName and age range
        List<ReferenceRange> matches = referenceRangeRepository.findMatchingRanges(testName, gender, age);
        
        if (matches.isEmpty()) {
            // Fallback: look up by testName ignoring gender and age constraints
            List<ReferenceRange> fallbacks = referenceRangeRepository.findByTestNameIgnoreCase(testName);
            if (!fallbacks.isEmpty()) {
                return fallbacks.get(0);
            }
            return null; // No range found
        }
        
        // Prefer gender specific match
        return matches.stream()
                .filter(r -> r.getGender().equalsIgnoreCase(gender))
                .findFirst()
                .orElse(matches.get(0));
    }
}
