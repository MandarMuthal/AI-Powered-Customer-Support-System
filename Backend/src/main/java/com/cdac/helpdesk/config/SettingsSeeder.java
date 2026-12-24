package com.cdac.helpdesk.config;

import com.cdac.helpdesk.entity.Category;
import com.cdac.helpdesk.entity.Faq;
import com.cdac.helpdesk.entity.SlaSetting;
import com.cdac.helpdesk.repository.CategoryRepository;
import com.cdac.helpdesk.repository.FaqRepository;
import com.cdac.helpdesk.repository.SlaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Fills the settings with sensible defaults the first time the app runs. */
@Component
@RequiredArgsConstructor
public class SettingsSeeder implements CommandLineRunner {
    private final CategoryRepository cats;
    private final FaqRepository faqs;
    private final SlaRepository sla;

    @Override
    public void run(String... args) {
        if (cats.count() == 0) {
            cats.save(new Category(null, "Billing and Payments", "Billing", true));
            cats.save(new Category(null, "Technical Issue", "Technical Support", true));
            cats.save(new Category(null, "Delivery and Logistics", "Customer Care", true));
            cats.save(new Category(null, "Account and Access", "General Support", true));
            cats.save(new Category(null, "Product Quality", "Customer Care", true));
            cats.save(new Category(null, "Other", "General Support", true));
        }
        if (faqs.count() == 0) {
            faqs.save(new Faq(null, "How do I raise a complaint?", "submit,raise,file",
                "Go to \"Raise Complaint\", enter a subject and description, and you will get a Ticket ID right away.", true));
            faqs.save(new Faq(null, "How do I track my complaint?", "track,status",
                "Open \"My Complaints\" and select a ticket, or send me your Ticket ID (for example TKT-2026-000123).", true));
            faqs.save(new Faq(null, "How long does resolution take?", "how long,time,sla",
                "Typical resolution targets: Critical 8h, High 24h, Medium 48h, Low 72h.", true));
        }
        if (!sla.existsById("sla")) sla.save(new SlaSetting("sla", 8, 24, 48, 72));
    }
}
