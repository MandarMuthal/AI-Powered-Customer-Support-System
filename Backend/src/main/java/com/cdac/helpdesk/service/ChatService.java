package com.cdac.helpdesk.service;

import com.cdac.helpdesk.repository.ComplaintRepository;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatService {
    private static final Pattern TICKET = Pattern.compile("TKT-\\d{4}-\\d{6}", Pattern.CASE_INSENSITIVE);
    private final ComplaintRepository repo;
    private final AiService ai;

    public String answer(String email, String message) {
        Matcher m = TICKET.matcher(message);
        if (m.find()) {
            String id = m.group().toUpperCase();
            // only the customer's own tickets can be looked up
            return repo.findByTicketId(id).filter(c -> c.getCustomerEmail().equals(email))
                .map(c -> "Ticket " + c.getTicketId() + " is currently " + c.getStatus().name().replace('_', ' ') + ".")
                .orElse("I could not find that ticket on your account.");
        }
        String q = message.toLowerCase();
        if (q.contains("submit") || q.contains("raise") || q.contains("file"))
            return "Go to \"Raise Complaint\", enter a subject and description, and you will get a Ticket ID right away.";
        if (q.contains("track") || q.contains("status"))
            return "Open \"My Complaints\" and select a ticket, or send me your Ticket ID (for example TKT-2026-000123).";
        if (q.contains("how long") || q.contains("time") || q.contains("sla"))
            return "Typical resolution targets: Critical 8h, High 24h, Medium 48h, Low 72h.";
        String aiAnswer = ai.chat(message);
        return aiAnswer != null ? aiAnswer
            : "I can only help with complaint-related questions. Would you like to raise a complaint?";
    }
}
