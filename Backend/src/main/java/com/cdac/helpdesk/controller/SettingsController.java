package com.cdac.helpdesk.controller;

import com.cdac.helpdesk.dto.Dtos;
import com.cdac.helpdesk.entity.Category;
import com.cdac.helpdesk.entity.Faq;
import com.cdac.helpdesk.entity.SlaSetting;
import com.cdac.helpdesk.service.SettingsService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** All /admin/** URLs are restricted to the ADMIN role in SecurityConfig. */
@RestController
@RequestMapping("/admin/settings")
@RequiredArgsConstructor
public class SettingsController {
    private final SettingsService svc;

    @GetMapping("/categories") public List<Category> categories() { return svc.categories(); }
    @PostMapping("/categories") public ResponseEntity<Category> addCategory(@Valid @RequestBody Dtos.CategoryRequest r) { return ResponseEntity.status(201).body(svc.createCategory(r)); }
    @PutMapping("/categories/{id}") public Category editCategory(@PathVariable String id, @Valid @RequestBody Dtos.CategoryRequest r) { return svc.updateCategory(id, r); }
    @DeleteMapping("/categories/{id}") public ResponseEntity<Void> removeCategory(@PathVariable String id) { svc.deleteCategory(id); return ResponseEntity.noContent().build(); }

    @GetMapping("/faqs") public List<Faq> faqs() { return svc.faqs(); }
    @PostMapping("/faqs") public ResponseEntity<Faq> addFaq(@Valid @RequestBody Dtos.FaqRequest r) { return ResponseEntity.status(201).body(svc.createFaq(r)); }
    @PutMapping("/faqs/{id}") public Faq editFaq(@PathVariable String id, @Valid @RequestBody Dtos.FaqRequest r) { return svc.updateFaq(id, r); }
    @DeleteMapping("/faqs/{id}") public ResponseEntity<Void> removeFaq(@PathVariable String id) { svc.deleteFaq(id); return ResponseEntity.noContent().build(); }

    @GetMapping("/sla") public SlaSetting sla() { return svc.sla(); }
    @PutMapping("/sla") public SlaSetting saveSla(@Valid @RequestBody Dtos.SlaRequest r) { return svc.saveSla(r); }
}
