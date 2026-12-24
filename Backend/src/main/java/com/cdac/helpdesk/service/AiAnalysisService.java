package com.cdac.helpdesk.service;

import com.cdac.helpdesk.entity.Complaint;
import com.cdac.helpdesk.repository.ComplaintRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/** Runs AI classification in the background, so the customer gets a Ticket ID immediately. */
@Service
@RequiredArgsConstructor
public class AiAnalysisService {
    private final ComplaintRepository repo;
    private final AiService ai;
    private final SettingsService settings;

    @Async
    public void analyze(String complaintId) {
        Complaint c = repo.findById(complaintId).orElse(null);
        if (c == null) return;
        try {
            AiService.Analysis a = ai.analyze(c.getSubject(), c.getDescription(), settings.activeCategoryNames());
            c.setCategory(a.category());
            c.setDepartment(settings.departmentFor(a.category()));
            c.setSentiment(a.sentiment());
            c.setConfidence(a.confidence());
            c.setSummary(a.summary());
            c.setAiFailed(a.failed());
            c.setAiReview(a.failed() || a.confidence() < 0.6);
            if (!c.isPriorityOverridden()) {
                c.setPriority(a.priority());
                c.setSlaDueAt(c.getCreatedAt() + settings.slaMillis(a.priority()));
            }
        } catch (Exception e) {
            c.setSummary("AI analysis unavailable");
            c.setAiFailed(true);
            c.setAiReview(true);
        }
        repo.save(c);
    }
}
