package com.cdac.helpdesk.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cdac.helpdesk.dto.Dtos;
import com.cdac.helpdesk.entity.Category;
import com.cdac.helpdesk.entity.Priority;
import com.cdac.helpdesk.entity.SlaSetting;
import com.cdac.helpdesk.repository.CategoryRepository;
import com.cdac.helpdesk.repository.FaqRepository;
import com.cdac.helpdesk.repository.SlaRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class SettingsServiceTest {
    @Mock CategoryRepository cats;
    @Mock FaqRepository faqs;
    @Mock SlaRepository sla;
    @InjectMocks SettingsService service;

    @Test
    void slaHoursMustNotDecreaseFromCriticalToLow() {
        assertThatThrownBy(() -> service.saveSla(new Dtos.SlaRequest(24, 8, 48, 72)))
            .isInstanceOfSatisfying(ResponseStatusException.class,
                e -> assertThat(e.getStatusCode().value()).isEqualTo(400));
        verify(sla, never()).save(any(SlaSetting.class));
    }

    @Test
    void validSlaIsSaved() {
        when(sla.save(any(SlaSetting.class))).thenAnswer(i -> i.getArgument(0));
        SlaSetting saved = service.saveSla(new Dtos.SlaRequest(4, 12, 24, 36));
        assertThat(saved.getCritical()).isEqualTo(4);
        assertThat(saved.getLow()).isEqualTo(36);
    }

    @Test
    void slaMillisUsesConfiguredHours() {
        when(sla.findById("sla")).thenReturn(Optional.of(new SlaSetting("sla", 4, 12, 24, 36)));
        assertThat(service.slaMillis(Priority.CRITICAL)).isEqualTo(4 * 3_600_000L);
        assertThat(service.slaMillis(Priority.LOW)).isEqualTo(36 * 3_600_000L);
    }

    @Test
    void slaMillisUsesDefaultsWhenNothingIsConfigured() {
        when(sla.findById("sla")).thenReturn(Optional.empty());
        assertThat(service.slaMillis(Priority.HIGH)).isEqualTo(24 * 3_600_000L);
    }

    @Test
    void duplicateCategoryNameIsRejected() {
        when(cats.findByNameIgnoreCase("Billing")).thenReturn(Optional.of(new Category("c1", "Billing", "Billing", true)));
        assertThatThrownBy(() -> service.createCategory(new Dtos.CategoryRequest("Billing", "Billing", true)))
            .isInstanceOfSatisfying(ResponseStatusException.class,
                e -> assertThat(e.getStatusCode().value()).isEqualTo(409));
    }

    @Test
    void unknownCategoryGetsGeneralSupportDepartment() {
        when(cats.findByNameIgnoreCase("Nope")).thenReturn(Optional.empty());
        assertThat(service.departmentFor("Nope")).isEqualTo("General Support");
    }
}
