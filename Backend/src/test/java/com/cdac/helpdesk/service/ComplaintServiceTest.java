package com.cdac.helpdesk.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cdac.helpdesk.dto.Dtos;
import com.cdac.helpdesk.entity.Complaint;
import com.cdac.helpdesk.entity.Priority;
import com.cdac.helpdesk.entity.Reply;
import com.cdac.helpdesk.entity.Role;
import com.cdac.helpdesk.entity.Status;
import com.cdac.helpdesk.entity.User;
import com.cdac.helpdesk.repository.ComplaintRepository;
import com.cdac.helpdesk.repository.UserRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class ComplaintServiceTest {
    @Mock ComplaintRepository repo;
    @Mock UserRepository users;
    @Mock CounterService counters;
    @Mock AiAnalysisService analysis;
    @Mock AiService ai;
    @Mock SettingsService settings;
    @InjectMocks ComplaintService service;

    private Complaint complaintOf(String ownerEmail) {
        return Complaint.builder().id("1").ticketId("TKT-2026-000001").customerEmail(ownerEmail)
            .status(Status.IN_PROGRESS).priority(Priority.MEDIUM).assignedTo("Admin")
            .replies(new ArrayList<>(List.of(
                new Reply("Admin", "We are looking into it", 1L, false),
                new Reply("Admin", "internal: possible duplicate", 2L, true))))
            .build();
    }

    @Test
    void customerCannotOpenAnotherCustomersTicket() {
        when(repo.findById("1")).thenReturn(Optional.of(complaintOf("owner@example.com")));
        assertThatThrownBy(() -> service.get("1", "someone.else@example.com", false))
            .isInstanceOfSatisfying(ResponseStatusException.class,
                e -> assertThat(e.getStatusCode().value()).isEqualTo(404));
    }

    @Test
    void ownerDoesNotSeeInternalNotes() {
        when(repo.findById("1")).thenReturn(Optional.of(complaintOf("owner@example.com")));
        Complaint c = service.get("1", "owner@example.com", false);
        assertThat(c.getReplies()).hasSize(1);
        assertThat(c.getReplies()).noneMatch(Reply::isInternal);
    }

    @Test
    void adminSeesEveryTicketWithInternalNotes() {
        when(repo.findById("1")).thenReturn(Optional.of(complaintOf("owner@example.com")));
        Complaint c = service.get("1", "admin@example.com", true);
        assertThat(c.getReplies()).hasSize(2);
    }

    @Test
    void submitCreatesTicketIdAndStartsAiAnalysis() {
        String email = "riya@example.com";
        User user = User.builder().email(email).fullName("Riya Sharma").role(Role.CUSTOMER).build();
        when(repo.countByCustomerEmailAndCreatedAtGreaterThan(eq(email), anyLong())).thenReturn(0L);
        when(users.findByEmail(email)).thenReturn(Optional.of(user));
        when(counters.next(anyString())).thenReturn(7L);
        when(settings.slaMillis(any(Priority.class))).thenReturn(172_800_000L);
        when(repo.save(any(Complaint.class))).thenAnswer(i -> i.getArgument(0));

        Complaint c = service.submit(email,
            new Dtos.ComplaintRequest("Charged twice", "I was charged twice for order 4471, please refund.", null));

        assertThat(c.getTicketId()).matches("TKT-\\d{4}-000007");
        assertThat(c.getStatus()).isEqualTo(Status.SUBMITTED);
        assertThat(c.getTimeline()).hasSize(1);
        verify(analysis).analyze(any());
    }

    @Test
    void tooManyComplaintsInOneHourIsRejected() {
        when(repo.countByCustomerEmailAndCreatedAtGreaterThan(eq("riya@example.com"), anyLong())).thenReturn(10L);
        assertThatThrownBy(() -> service.submit("riya@example.com",
            new Dtos.ComplaintRequest("Another one", "This is yet another complaint text here.", null)))
            .isInstanceOfSatisfying(ResponseStatusException.class,
                e -> assertThat(e.getStatusCode().value()).isEqualTo(429));
    }

    @Test
    void changingPriorityNeedsAReason() {
        assertThatThrownBy(() -> service.setPriority("1", "HIGH", "  ", "admin@example.com"))
            .isInstanceOfSatisfying(ResponseStatusException.class,
                e -> assertThat(e.getStatusCode().value()).isEqualTo(400));
    }

    @Test
    void resolvingSetsStatusTimeAndTimelineNote() {
        when(repo.findById("1")).thenReturn(Optional.of(complaintOf("owner@example.com")));
        when(repo.save(any(Complaint.class))).thenAnswer(i -> i.getArgument(0));

        Complaint c = service.resolve("1", "Refund issued", "admin@example.com");

        assertThat(c.getStatus()).isEqualTo(Status.RESOLVED);
        assertThat(c.getResolvedAt()).isPositive();
        assertThat(c.getTimeline().get(c.getTimeline().size() - 1).getNote()).isEqualTo("Refund issued");
    }
}
