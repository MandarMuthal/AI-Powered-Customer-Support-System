package com.cdac.helpdesk.service;

import com.cdac.helpdesk.entity.Complaint;
import com.cdac.helpdesk.entity.Status;
import com.cdac.helpdesk.entity.TimelineEntry;
import com.cdac.helpdesk.repository.ComplaintRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Every 5 minutes, escalates complaints that have passed their SLA time. */
@Component
@RequiredArgsConstructor
public class SlaScheduler {
    private final ComplaintRepository repo;

    @Scheduled(fixedDelay = 300_000)
    public void escalateBreached() {
        long now = System.currentTimeMillis();
        for (Complaint c : repo.findAll()) {
            boolean active = List.of(Status.SUBMITTED, Status.ASSIGNED, Status.IN_PROGRESS).contains(c.getStatus());
            if (active && c.getSlaDueAt() < now) {
                c.setStatus(Status.ESCALATED);
                c.getTimeline().add(new TimelineEntry(Status.ESCALATED, now, "SLA breached - escalated automatically"));
                repo.save(c);
            }
        }
    }
}
