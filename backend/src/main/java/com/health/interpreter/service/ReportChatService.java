package com.health.interpreter.service;

import com.health.interpreter.entity.*;
import com.health.interpreter.exception.BadRequestException;
import com.health.interpreter.exception.ResourceNotFoundException;
import com.health.interpreter.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ReportChatService {

    @Autowired
    private ChatSessionRepository chatSessionRepository;

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private ReportRepository reportRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TestResultRepository testResultRepository;

    @Autowired
    private HealthPatternRepository healthPatternRepository;

    @Autowired
    private DoctorQuestionRepository doctorQuestionRepository;

    @Autowired
    private GeminiAiService geminiAiService;

    @Transactional
    public ChatSession getOrCreateSession(Report report, User user) {
        return chatSessionRepository.findByUserAndReport(user, report)
                .orElseGet(() -> chatSessionRepository.save(new ChatSession(user, report)));
    }

    @Transactional(readOnly = true)
    public List<ChatMessage> getChatHistory(Long reportId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found: " + reportId));
        if (!report.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Unauthorized access to this report's chat");
        }

        ChatSession session = getOrCreateSession(report, user);
        return chatMessageRepository.findBySessionOrderByCreatedAtAsc(session);
    }

    @Transactional
    public String askQuestion(Long reportId, String username, String question) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found: " + reportId));
        if (!report.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Unauthorized access to this report's chat");
        }

        ChatSession session = getOrCreateSession(report, user);

        // 1. Save user message
        chatMessageRepository.save(new ChatMessage(session, "USER", question));

        // Check if question is unrelated
        String lowerQuestion = question.toLowerCase().trim();
        if (!isRelatedQuestion(lowerQuestion, report)) {
            String answer = "I can only answer questions related to the uploaded laboratory report.";
            chatMessageRepository.save(new ChatMessage(session, "ASSISTANT", answer));
            return answer;
        }

        // 2. Fetch history for context
        List<ChatMessage> history = chatMessageRepository.findBySessionOrderByCreatedAtAsc(session);

        String answer;
        if (geminiAiService.isMockConfigured()) {
            // Mock Mode conversational assistant
            answer = getMockAnswer(lowerQuestion, report, history);
        } else {
            // Gemini Mode
            String reportContext = generateReportContext(report);
            
            // Build conversation history prompt string
            StringBuilder historyStr = new StringBuilder();
            // skip the last message which is the current question
            for (int i = 0; i < history.size() - 1; i++) {
                ChatMessage msg = history.get(i);
                historyStr.append(msg.getRole()).append(": ").append(msg.getMessage()).append("\n");
            }

            String prompt = "You are a laboratory report assistant.\n" +
                    "SYSTEM PROMPT:\n" +
                    "- Explain laboratory results in simple language.\n" +
                    "- Use only information available in the analyzed report.\n" +
                    "- Never diagnose diseases.\n" +
                    "- Never prescribe medication.\n" +
                    "- Never recommend treatment.\n" +
                    "- Encourage discussion with healthcare professionals.\n" +
                    "- Answer only report-related questions.\n\n" +
                    "If the user asks unrelated questions (e.g. 'Who is Virat Kohli?', 'Write Java code', 'What is React?', etc.), respond EXACTLY with:\n" +
                    "\"I can only answer questions related to the uploaded laboratory report.\"\n\n" +
                    "REPORT CONTEXT:\n" +
                    reportContext + "\n\n" +
                    "CONVERSATION HISTORY:\n" +
                    historyStr.toString() + "\n" +
                    "USER QUESTION: " + question + "\n" +
                    "ASSISTANT: ";

            try {
                answer = geminiAiService.callGemini(prompt);
                answer = sanitizeChatAnswer(answer);
            } catch (Exception e) {
                answer = "This information is educational only. Please consult a healthcare professional for medical advice.";
            }
        }

        // 3. Save assistant message
        chatMessageRepository.save(new ChatMessage(session, "ASSISTANT", answer));
        return answer;
    }

    private boolean isRelatedQuestion(String lowerQuestion, Report report) {
        if (lowerQuestion.contains("result") || 
            lowerQuestion.contains("value") || 
            lowerQuestion.contains("report") || 
            lowerQuestion.contains("anomaly") || 
            lowerQuestion.contains("anomalies") || 
            lowerQuestion.contains("abnormal") || 
            lowerQuestion.contains("concern") || 
            lowerQuestion.contains("worst") || 
            lowerQuestion.contains("pattern") || 
            lowerQuestion.contains("doctor") || 
            lowerQuestion.contains("physician") || 
            lowerQuestion.contains("discuss") || 
            lowerQuestion.contains("health") || 
            lowerQuestion.contains("medical") || 
            lowerQuestion.contains("ask") ||
            lowerQuestion.contains("explain") ||
            lowerQuestion.contains("summary") ||
            lowerQuestion.contains("summarize") ||
            lowerQuestion.contains("suggest") ||
            lowerQuestion.contains("improve") ||
            lowerQuestion.contains("food") ||
            lowerQuestion.contains("diet") ||
            lowerQuestion.contains("eat")) {
            return true;
        }

        List<TestResult> results = testResultRepository.findByReport(report);
        for (TestResult r : results) {
            if (lowerQuestion.contains(r.getTestName().toLowerCase())) {
                return true;
            }
        }

        return false;
    }

    private String findLastMentionedBiomarker(List<ChatMessage> history, List<TestResult> results) {
        if (history == null) return null;
        for (int i = history.size() - 1; i >= 0; i--) {
            String msg = history.get(i).getMessage().toLowerCase();
            for (TestResult r : results) {
                if (msg.contains(r.getTestName().toLowerCase())) {
                    return r.getTestName();
                }
            }
        }
        return null;
    }

    private String generateReportContext(Report report) {
        List<TestResult> results = testResultRepository.findByReport(report);
        List<HealthPattern> patterns = healthPatternRepository.findByReport(report);
        List<DoctorQuestion> questions = doctorQuestionRepository.findByReport(report);

        StringBuilder context = new StringBuilder();
        context.append("Report Summary:\n");
        for (TestResult r : results) {
            String range = r.getReferenceRangeStr();
            if (range == null && r.getReferenceRange() != null) {
                range = r.getReferenceRange().getMinValue() + " - " + r.getReferenceRange().getMaxValue();
            }
            context.append(String.format("- %s: %s %s (%s, range: %s)\n",
                    r.getTestName(), r.getValue(), r.getUnit(), r.getSeverity(), range));
        }

        context.append("\nDetected Patterns:\n");
        for (HealthPattern p : patterns) {
            context.append(String.format("- %s (%s): %s\n", p.getPatternName(), p.getSeverity(), p.getDescription()));
        }

        context.append("\nSuggested Questions for Doctor:\n");
        for (DoctorQuestion q : questions) {
            context.append(String.format("- Question: %s (Reason: %s)\n", q.getQuestionText(), q.getExplanation()));
        }

        return context.toString();
    }

    private String getMockAnswer(String lowerQuestion, Report report, List<ChatMessage> history) {
        List<TestResult> results = testResultRepository.findByReport(report);
        List<HealthPattern> patterns = healthPatternRepository.findByReport(report);
        List<DoctorQuestion> questions = doctorQuestionRepository.findByReport(report);

        List<TestResult> abnormals = results.stream()
                .filter(r -> !r.getSeverity().equals("NORMAL"))
                .collect(Collectors.toList());

        boolean hasAnomalies = !abnormals.isEmpty() || !patterns.isEmpty();

        // 1. Abnormal / concerning / worst questions
        if (lowerQuestion.contains("abnormal") || lowerQuestion.contains("concerning") || lowerQuestion.contains("worst")) {
            if (!abnormals.isEmpty()) {
                StringBuilder sb = new StringBuilder("The following biomarkers deviate from the reference range:\n");
                for (TestResult r : abnormals) {
                    sb.append(String.format("- %s: %s %s (%s, reference range: %s)\n", 
                            r.getTestName(), r.getValue(), r.getUnit(), r.getSeverity().replace("_", " ").toLowerCase(), r.getReferenceRangeStr()));
                }
                sb.append("\nThese values may warrant discussion with a doctor. This information is educational only. Please consult a healthcare professional for medical advice.");
                return sb.toString();
            } else if (!patterns.isEmpty()) {
                StringBuilder sb = new StringBuilder("While no individual biomarkers are classified as out-of-range, the following metabolic or health patterns were detected:\n");
                for (HealthPattern p : patterns) {
                    sb.append(String.format("- %s (%s): %s\n", p.getPatternName(), p.getSeverity(), p.getDescription()));
                }
                sb.append("\nThis information is educational only. Please consult a healthcare professional for medical advice.");
                return sb.toString();
            } else {
                return "All your analyzed test results are within normal ranges. There are no concerning findings in this report. This information is educational only. Please consult a healthcare professional for medical advice.";
            }
        }

        // 2. Summary / report / explain questions
        if (lowerQuestion.contains("summary") || lowerQuestion.contains("summarize") || lowerQuestion.contains("report")) {
            StringBuilder sb = new StringBuilder("Here is a summary of your health report analysis:\n\n");
            sb.append(String.format("1. Biomarkers Analyzed: We analyzed %d biomarkers. ", results.size()));
            if (abnormals.isEmpty()) {
                sb.append("All results are within the normal reference ranges.\n\n");
            } else {
                sb.append(String.format("We detected %d abnormal values: %s.\n\n", 
                        abnormals.size(), 
                        abnormals.stream().map(TestResult::getTestName).collect(Collectors.joining(", "))));
            }
            
            if (!patterns.isEmpty()) {
                sb.append("2. Detected Patterns:\n");
                for (HealthPattern p : patterns) {
                    sb.append(String.format("- %s: %s\n", p.getPatternName(), p.getDescription()));
                }
                sb.append("\n");
            }
            
            if (!questions.isEmpty()) {
                sb.append("3. Recommended Questions for your Doctor:\n");
                for (DoctorQuestion q : questions) {
                    sb.append(String.format("- %s\n", q.getQuestionText()));
                }
                sb.append("\n");
            }
            
            sb.append("This summary is for educational purposes only. Please consult a healthcare professional for medical advice.");
            return sb.toString();
        }

        // 3. Patterns question
        if (lowerQuestion.contains("pattern") || lowerQuestion.contains("patterns")) {
            if (patterns.isEmpty()) {
                return "No specific metabolic or health patterns were detected from this report. This information is educational only. Please consult a healthcare professional for medical advice.";
            } else {
                StringBuilder sb = new StringBuilder("The following health patterns were detected:\n");
                for (HealthPattern p : patterns) {
                    sb.append(String.format("- %s (%s): %s\n", p.getPatternName(), p.getSeverity(), p.getDescription()));
                }
                sb.append("\nThis information is educational only. Please consult a healthcare professional for medical advice.");
                return sb.toString();
            }
        }

        // 4. Doctor questions
        if (lowerQuestion.contains("question") || lowerQuestion.contains("doctor") || lowerQuestion.contains("discuss")) {
            if (questions.isEmpty()) {
                return "There are no suggested doctor questions for this report. This information is educational only. Please consult a healthcare professional for medical advice.";
            } else {
                StringBuilder sb = new StringBuilder("Here are suggested questions to discuss with your doctor:\n");
                for (DoctorQuestion q : questions) {
                    sb.append(String.format("- %s (Reason: %s)\n", q.getQuestionText(), q.getExplanation()));
                }
                sb.append("\nThis information is educational only. Please consult a healthcare professional for medical advice.");
                return sb.toString();
            }
        }

        // 5. Look for target biomarker either in the current question or from history
        String targetBiomarker = null;
        for (TestResult r : results) {
            if (lowerQuestion.contains(r.getTestName().toLowerCase())) {
                targetBiomarker = r.getTestName();
                break;
            }
        }
        if (targetBiomarker == null && history != null && history.size() > 1) {
            targetBiomarker = findLastMentionedBiomarker(history.subList(0, history.size() - 1), results);
        }

        if (targetBiomarker != null) {
            final String finalTarget = targetBiomarker;
            Optional<TestResult> optTr = results.stream().filter(r -> r.getTestName().equalsIgnoreCase(finalTarget)).findFirst();
            if (optTr.isPresent()) {
                TestResult r = optTr.get();
                // Check if asking about foods/improvement
                if (lowerQuestion.contains("food") || lowerQuestion.contains("diet") || lowerQuestion.contains("improve") || lowerQuestion.contains("increase") || lowerQuestion.contains("decrease") || lowerQuestion.contains("supplement")) {
                    if (r.getTestName().equalsIgnoreCase("Vitamin D")) {
                        return "To improve Vitamin D levels, eat fatty fish (salmon, tuna), egg yolks, fortified milk, or cereals. Safe sun exposure (10-15 mins daily) and supplements are also helpful. Consult your doctor first.";
                    } else if (r.getTestName().equalsIgnoreCase("Ferritin") || r.getTestName().equalsIgnoreCase("iron")) {
                        return "To improve Ferritin levels, consume iron-rich foods like red meat, poultry, seafood, beans, spinach, and fortified cereals. Pair them with Vitamin C to increase absorption. Consult your doctor.";
                    } else {
                        return "For " + r.getTestName() + ", lifestyle modifications and a balanced diet can help regulate levels. Please discuss specific dietary plans with your physician.";
                    }
                }
                // Check if asking why
                if (lowerQuestion.contains("why") || lowerQuestion.contains("cause") || lowerQuestion.contains("reason")) {
                    return String.format("For %s, your level is %s %s. The reference range is %s, indicating a %s level. Explanation: %s. This information is educational only. Please consult a healthcare professional for medical advice.",
                            r.getTestName(), r.getValue(), r.getUnit(), r.getReferenceRangeStr(), r.getSeverity().replace("_", " ").toLowerCase(), r.getExplanation());
                }
                // General info about the biomarker
                String range = r.getReferenceRangeStr();
                if (range == null && r.getReferenceRange() != null) {
                    range = r.getReferenceRange().getMinValue() + " - " + r.getReferenceRange().getMaxValue();
                }
                return String.format("For %s, your level is %s %s. The reference range is %s, indicating a %s level. %s. This information is educational only. Please consult a healthcare professional for medical advice.",
                        r.getTestName(), r.getValue(), r.getUnit(), range, r.getSeverity().replace("_", " ").toLowerCase(), r.getExplanation());
            }
        }

        // Fallback response
        if (hasAnomalies) {
            StringBuilder sb = new StringBuilder("Your report shows some biomarkers that deviate from normal ranges (such as ");
            sb.append(abnormals.stream().map(TestResult::getTestName).limit(3).collect(Collectors.joining(", ")));
            sb.append("). It is highly recommended that you consult a healthcare professional to review these values. This information is educational only. Please consult a healthcare professional for medical advice.");
            return sb.toString();
        }

        return "This report contains common diagnostic measurements like Hemoglobin, TSH, Glucose, or Ferritin. If you have specific questions about these markers, I can explain their biological role. This information is educational only. Please consult a healthcare professional for medical advice.";
    }

    private String sanitizeChatAnswer(String text) {
        if (text == null) return "";
        String lower = text.toLowerCase();
        
        // Safety requirements (Issue 13 / Issue 7)
        if (lower.contains("you have cancer") ||
            lower.contains("you have thyroid disease") ||
            lower.contains("you should take medication") ||
            lower.contains("diagnose") ||
            lower.contains("prescription") ||
            lower.contains("prescribe")) {
            return "This information is educational only. Please consult a healthcare professional for medical advice.";
        }
        return text;
    }
}
