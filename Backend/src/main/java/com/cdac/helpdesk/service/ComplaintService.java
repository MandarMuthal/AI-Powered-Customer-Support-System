package com.cdac.helpdesk.service;

import com.cdac.helpdesk.dto.Dtos;
import com.cdac.helpdesk.entity.Complaint;
import com.cdac.helpdesk.entity.Priority;
import com.cdac.helpdesk.entity.Reply;
import com.cdac.helpdesk.entity.Status;
import com.cdac.helpdesk.entity.TimelineEntry;
import com.cdac.helpdesk.entity.User;
import com.cdac.helpdesk.repository.ComplaintRepository;
import com.cdac.helpdesk.repository.UserRepository;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ComplaintService {
    private final ComplaintRepository repo;
    private final UserRepository users;
    private final CounterService counters;
    private final AiAnalysisService analysis;
    private final AiService ai;

    /** Resolution targets: Critical 8h, High 24h, Medium 48h, Low 72h. */
    public static long slaMillis(Priority p) {
        long hours = switch (p) { case CRITICAL -> 8; case HIGH -> 24; case MEDIUM -> 48; case LOW -> 72; };
        return hours * 3_600_000L;
    }

    // ---------------- customer ----------------
    public Complaint submit(String email, Dtos.ComplaintRequest r) {
        long now = System.currentTimeMillis();
        if (repo.countByCustomerEmailAndCreatedAtGreaterThan(email, now - 3_600_000L) >= 10)
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Too many complaints this hour. Please try later.");
        User u = users.findByEmail(email)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unknown user"));
        int year = LocalDate.now().getYear();
        String ticket = String.format("TKT-%d-%06d", year, counters.next("ticket-" + year));
        Complaint c = Complaint.builder().ticketId(ticket).customerEmail(email).customerName(u.getFullName())
            .subject(r.subject().trim()).description(r.description().trim()).referenceNo(r.referenceNo())
            .status(Status.SUBMITTED).priority(Priority.MEDIUM).category("Unclassified").department("General Support")
            .sentiment("NEUTRAL").confidence(0).summary("AI analysis in progress...")
            .createdAt(now).slaDueAt(now + slaMillis(Priority.MEDIUM)).build();
        c.getTimeline().add(new TimelineEntry(Status.SUBMITTED, now, "Complaint received"));
        c = repo.save(c);
        analysis.analyze(c.getId()); // runs in the background
        return c;
    }

    public List<Complaint> mine(String email) {
        List<Complaint> list = repo.findByCustomerEmailOrderByCreatedAtDesc(email);
        list.forEach(c -> view(c, false));
        return list;
    }

    public Complaint get(String id, String email, boolean admin) {
        Complaint c = repo.findById(id).orElseThrow(this::notFound);
        if (!admin && !c.getCustomerEmail().equals(email)) throw notFound(); // never reveal other people's tickets
        return view(c, admin);
    }

    public Complaint track(String ticketId, String email, boolean admin) {
        Complaint c = repo.findByTicketId(ticketId.trim().toUpperCase()).orElseThrow(this::notFound);
        if (!admin && !c.getCustomerEmail().equals(email)) throw notFound();
        return view(c, admin);
    }

    // ---------------- admin ----------------
    public List<Complaint> all() {
        return repo.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    public Complaint setStatus(String id, String status, String remark, String adminEmail) {
        Complaint c = load(id);
        Status s;
        try { s = Status.valueOf(status.trim().toUpperCase()); }
        catch (IllegalArgumentException e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status"); }
        if (c.getStatus() == Status.CLOSED) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Complaint is closed");
        claim(c, adminEmail);
        c.setStatus(s);
        if (s == Status.RESOLVED) c.setResolvedAt(System.currentTimeMillis());
        note(c, s, blank(remark) ? "Status changed to " + s.name().replace('_', ' ') : remark.trim());
        return repo.save(c);
    }

    public Complaint setPriority(String id, String priority, String reason, String adminEmail) {
        if (blank(reason)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A reason is required");
        Complaint c = load(id);
        Priority p;
        try { p = Priority.valueOf(priority.trim().toUpperCase()); }
        catch (IllegalArgumentException e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid priority"); }
        claim(c, adminEmail);
        c.setPriority(p);
        c.setPriorityOverridden(true);
        c.setSlaDueAt(c.getCreatedAt() + slaMillis(p));
        note(c, c.getStatus(), "Priority changed to " + p + ": " + reason.trim());
        return repo.save(c);
    }

    public Complaint reply(String id, String message, boolean internal, String adminEmail) {
        Complaint c = load(id);
        claim(c, adminEmail);
        c.getReplies().add(new Reply(adminName(adminEmail), message.trim(), System.currentTimeMillis(), internal));
        return repo.save(c);
    }

    public Complaint escalate(String id, String reason, String adminEmail) {
        if (blank(reason)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A reason is required");
        Complaint c = load(id);
        claim(c, adminEmail);
        c.setStatus(Status.ESCALATED);
        note(c, Status.ESCALATED, "Escalated: " + reason.trim());
        return repo.save(c);
    }

    public Complaint resolve(String id, String noteText, String adminEmail) {
        if (blank(noteText)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A resolution note is required");
        Complaint c = load(id);
        claim(c, adminEmail);
        c.setStatus(Status.RESOLVED);
        c.setResolvedAt(System.currentTimeMillis());
        note(c, Status.RESOLVED, noteText.trim());
        return repo.save(c);
    }

    public String suggestion(String id) {
        return ai.suggestReply(load(id)); // a draft only; the admin edits and sends it
    }

    // ---------------- helpers ----------------
    private Complaint load(String id) { return repo.findById(id).orElseThrow(this::notFound); }
    private ResponseStatusException notFound() { return new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket not found"); }
    private static boolean blank(String s) { return s == null || s.isBlank(); }

    private String adminName(String email) {
        return users.findByEmail(email).map(User::getFullName).orElse(email);
    }

    /** The first admin who acts on a complaint becomes its handler. */
    private void claim(Complaint c, String adminEmail) {
        if (c.getAssignedTo() == null) {
            String name = adminName(adminEmail);
            c.setAssignedTo(name);
            if (c.getStatus() == Status.SUBMITTED) {
                c.setStatus(Status.ASSIGNED);
                note(c, Status.ASSIGNED, "Assigned to " + name);
            }
        }
    }

    private void note(Complaint c, Status s, String text) {
        c.getTimeline().add(new TimelineEntry(s, System.currentTimeMillis(), text));
    }

    /** Customers must not see internal notes. The entity is never saved after this. */
    private Complaint view(Complaint c, boolean admin) {
        if (!admin) c.setReplies(c.getReplies().stream().filter(r -> !r.isInternal()).toList());
        return c;
    }
}
