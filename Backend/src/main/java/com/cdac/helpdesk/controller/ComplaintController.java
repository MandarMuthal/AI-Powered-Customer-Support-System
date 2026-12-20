package com.cdac.helpdesk.controller;

import com.cdac.helpdesk.dto.Dtos;
import com.cdac.helpdesk.entity.Complaint;
import com.cdac.helpdesk.service.ComplaintService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/complaints")
@RequiredArgsConstructor
public class ComplaintController {
    private final ComplaintService svc;

    private static boolean isAdmin(Authentication a) {
        return a.getAuthorities().stream().anyMatch(x -> x.getAuthority().equals("ROLE_ADMIN"));
    }

    // ----- customer -----
    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Complaint> submit(@Valid @RequestBody Dtos.ComplaintRequest r, Authentication a) {
        return ResponseEntity.status(201).body(svc.submit(a.getName(), r));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<Complaint> mine(Authentication a) { return svc.mine(a.getName()); }

    // ----- both roles (customers only see their own) -----
    @GetMapping("/track/{ticketId}")
    public Complaint track(@PathVariable String ticketId, Authentication a) {
        return svc.track(ticketId, a.getName(), isAdmin(a));
    }

    @GetMapping("/{id}")
    public Complaint get(@PathVariable String id, Authentication a) {
        return svc.get(id, a.getName(), isAdmin(a));
    }

    // ----- admin -----
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Complaint> all() { return svc.all(); }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Complaint status(@PathVariable String id, @Valid @RequestBody Dtos.StatusRequest r, Authentication a) {
        return svc.setStatus(id, r.status(), r.remark(), a.getName());
    }

    @PutMapping("/{id}/priority")
    @PreAuthorize("hasRole('ADMIN')")
    public Complaint priority(@PathVariable String id, @Valid @RequestBody Dtos.PriorityRequest r, Authentication a) {
        return svc.setPriority(id, r.priority(), r.reason(), a.getName());
    }

    @PostMapping("/{id}/comments")
    @PreAuthorize("hasRole('ADMIN')")
    public Complaint comment(@PathVariable String id, @Valid @RequestBody Dtos.CommentRequest r, Authentication a) {
        return svc.reply(id, r.message(), r.internal(), a.getName());
    }

    @PostMapping("/{id}/escalate")
    @PreAuthorize("hasRole('ADMIN')")
    public Complaint escalate(@PathVariable String id, @RequestBody Dtos.ReasonRequest r, Authentication a) {
        return svc.escalate(id, r.reason(), a.getName());
    }

    @PostMapping("/{id}/resolve")
    @PreAuthorize("hasRole('ADMIN')")
    public Complaint resolve(@PathVariable String id, @RequestBody Dtos.NoteRequest r, Authentication a) {
        return svc.resolve(id, r.note(), a.getName());
    }

    @PostMapping("/{id}/ai-suggestion")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, String> suggestion(@PathVariable String id) {
        return Map.of("text", svc.suggestion(id));
    }
}
