package com.cdac.helpdesk.service;

import com.cdac.helpdesk.dto.Dtos;
import com.cdac.helpdesk.entity.Category;
import com.cdac.helpdesk.entity.Faq;
import com.cdac.helpdesk.entity.Priority;
import com.cdac.helpdesk.entity.SlaSetting;
import com.cdac.helpdesk.repository.CategoryRepository;
import com.cdac.helpdesk.repository.FaqRepository;
import com.cdac.helpdesk.repository.SlaRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/** Admin-managed settings: categories, FAQs and SLA hours. */
@Service
@RequiredArgsConstructor
public class SettingsService {
    private final CategoryRepository cats;
    private final FaqRepository faqs;
    private final SlaRepository sla;

    // ---------- used by the rest of the app ----------
    public List<String> activeCategoryNames() {
        return cats.findByActiveTrue().stream().map(Category::getName).toList();
    }

    public String departmentFor(String categoryName) {
        return cats.findByNameIgnoreCase(categoryName).map(Category::getDepartment).orElse("General Support");
    }

    public List<Faq> activeFaqs() { return faqs.findByActiveTrue(); }

    public long slaMillis(Priority p) {
        SlaSetting s = sla();
        long hours = switch (p) {
            case CRITICAL -> s.getCritical();
            case HIGH -> s.getHigh();
            case MEDIUM -> s.getMedium();
            case LOW -> s.getLow();
        };
        return hours * 3_600_000L;
    }

    // ---------- categories ----------
    public List<Category> categories() { return cats.findAll(); }

    public Category createCategory(Dtos.CategoryRequest r) {
        checkName(null, r.name());
        return cats.save(new Category(null, r.name().trim(), r.department().trim(), r.active()));
    }

    public Category updateCategory(String id, Dtos.CategoryRequest r) {
        Category c = cats.findById(id).orElseThrow(this::notFound);
        checkName(id, r.name());
        c.setName(r.name().trim());
        c.setDepartment(r.department().trim());
        c.setActive(r.active());
        return cats.save(c);
    }

    public void deleteCategory(String id) {
        if (!cats.existsById(id)) throw notFound();
        cats.deleteById(id);
    }

    private void checkName(String id, String name) {
        cats.findByNameIgnoreCase(name.trim()).filter(x -> !x.getId().equals(id)).ifPresent(x -> {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Category already exists");
        });
    }

    // ---------- FAQs ----------
    public List<Faq> faqs() { return faqs.findAll(); }

    public Faq createFaq(Dtos.FaqRequest r) {
        return faqs.save(new Faq(null, r.question().trim(), r.keywords().trim(), r.answer().trim(), r.active()));
    }

    public Faq updateFaq(String id, Dtos.FaqRequest r) {
        Faq f = faqs.findById(id).orElseThrow(this::notFound);
        f.setQuestion(r.question().trim());
        f.setKeywords(r.keywords().trim());
        f.setAnswer(r.answer().trim());
        f.setActive(r.active());
        return faqs.save(f);
    }

    public void deleteFaq(String id) {
        if (!faqs.existsById(id)) throw notFound();
        faqs.deleteById(id);
    }

    // ---------- SLA ----------
    public SlaSetting sla() {
        return sla.findById("sla").orElseGet(() -> new SlaSetting("sla", 8, 24, 48, 72));
    }

    public SlaSetting saveSla(Dtos.SlaRequest r) {
        if (!(r.critical() <= r.high() && r.high() <= r.medium() && r.medium() <= r.low()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Hours must not decrease from Critical to Low");
        return sla.save(new SlaSetting("sla", r.critical(), r.high(), r.medium(), r.low()));
    }

    private ResponseStatusException notFound() { return new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found"); }
}
