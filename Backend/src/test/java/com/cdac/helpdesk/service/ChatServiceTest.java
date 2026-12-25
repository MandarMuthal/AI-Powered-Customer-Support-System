package com.cdac.helpdesk.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cdac.helpdesk.entity.Complaint;
import com.cdac.helpdesk.entity.Faq;
import com.cdac.helpdesk.entity.Status;
import com.cdac.helpdesk.repository.ComplaintRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {
    @Mock ComplaintRepository repo;
    @Mock AiService ai;
    @Mock SettingsService settings;
    @InjectMocks ChatService chat;

    private Complaint ticket() {
        return Complaint.builder().ticketId("TKT-2026-000001").customerEmail("a@example.com").status(Status.RESOLVED).build();
    }

    @Test
    void customerCanAskAboutTheirOwnTicket() {
        when(repo.findByTicketId("TKT-2026-000001")).thenReturn(Optional.of(ticket()));
        assertThat(chat.answer("a@example.com", "what is the status of tkt-2026-000001 ?")).contains("RESOLVED");
    }

    @Test
    void anotherCustomersTicketIsNotRevealed() {
        when(repo.findByTicketId("TKT-2026-000001")).thenReturn(Optional.of(ticket()));
        assertThat(chat.answer("b@example.com", "TKT-2026-000001")).contains("could not find");
    }

    @Test
    void faqKeywordGivesTheStoredAnswerWithoutCallingAi() {
        when(settings.activeFaqs()).thenReturn(List.of(new Faq("1", "Refunds?", "refund,money back", "Refunds take 5 days.", true)));
        assertThat(chat.answer("a@example.com", "How do I get my refund?")).isEqualTo("Refunds take 5 days.");
        verify(ai, never()).chat(any());
    }

    @Test
    void unrelatedQuestionGetsTheComplaintsOnlyMessage() {
        when(settings.activeFaqs()).thenReturn(List.of());
        when(ai.chat("hello there")).thenReturn(null);
        assertThat(chat.answer("a@example.com", "hello there")).contains("only help with complaint-related");
    }
}
