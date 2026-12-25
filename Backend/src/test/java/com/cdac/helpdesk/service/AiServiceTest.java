package com.cdac.helpdesk.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.cdac.helpdesk.entity.Complaint;
import com.cdac.helpdesk.entity.Priority;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/** These tests run without an API key, so they check the rule-based fallback. */
class AiServiceTest {
    private static final List<String> CATEGORIES =
        List.of("Billing and Payments", "Technical Issue", "Account and Access", "Other");

    private AiService noKeyService() {
        AiService s = new AiService();
        ReflectionTestUtils.setField(s, "apiKey", "");
        ReflectionTestUtils.setField(s, "model", "test-model");
        return s;
    }

    @Test
    void billingComplaintIsClassifiedAsBillingWithHighPriority() {
        AiService.Analysis a = noKeyService().analyze("Charged twice",
            "I was charged twice for my order, please refund the extra amount.", CATEGORIES);
        assertThat(a.category()).isEqualTo("Billing and Payments");
        assertThat(a.priority()).isEqualTo(Priority.HIGH);
        assertThat(a.failed()).isFalse();
    }

    @Test
    void fraudIsCriticalAndNegative() {
        AiService.Analysis a = noKeyService().analyze("Unauthorised transaction",
            "There is a transaction I did not make. This is fraud.", CATEGORIES);
        assertThat(a.category()).isEqualTo("Account and Access");
        assertThat(a.priority()).isEqualTo(Priority.CRITICAL);
        assertThat(a.sentiment()).isEqualTo("NEGATIVE");
    }

    @Test
    void categoryThatAdminRemovedFallsBackToOther() {
        AiService.Analysis a = noKeyService().analyze("Refund please",
            "I want a refund for my payment.", List.of("Other"));
        assertThat(a.category()).isEqualTo("Other");
    }

    @Test
    void emailsAndPhoneNumbersAreMaskedBeforeSendingToAi() {
        String masked = AiService.mask("Mail me at john@example.com or call +91 98765 43210 today");
        assertThat(masked).doesNotContain("john@example.com").doesNotContain("98765");
        assertThat(masked).contains("[EMAIL]");
    }

    @Test
    void chatReturnsNullWhenNoKeyIsConfigured() {
        assertThat(noKeyService().chat("Can I get compensation?")).isNull();
    }

    @Test
    void suggestedReplyFallbackAddressesTheCustomerByName() {
        Complaint c = Complaint.builder().customerName("Riya").subject("Late parcel")
            .description("My parcel is late.").department("Customer Care").build();
        assertThat(noKeyService().suggestReply(c)).contains("Dear Riya").contains("Late parcel");
    }
}
