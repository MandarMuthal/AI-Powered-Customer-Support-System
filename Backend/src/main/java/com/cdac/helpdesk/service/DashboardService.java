package com.cdac.helpdesk.service;

import com.cdac.helpdesk.entity.Complaint;
import com.cdac.helpdesk.entity.Status;
import com.cdac.helpdesk.repository.ComplaintRepository;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DashboardService {
    private final ComplaintRepository repo;
    private static final ZoneId ZONE = ZoneId.systemDefault();

    private static boolean open(Complaint c) { return c.getStatus() != Status.RESOLVED && c.getStatus() != Status.CLOSED; }
    private static long startOf(LocalDate d) { return d.atStartOfDay(ZONE).toInstant().toEpochMilli(); }

    public Map<String, Object> dashboard() {
        List<Complaint> all = repo.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        long today = startOf(LocalDate.now());
        List<Complaint> resolved = all.stream().filter(c -> c.getResolvedAt() > 0).toList();
        double avgHours = resolved.stream().mapToDouble(c -> (c.getResolvedAt() - c.getCreatedAt()) / 3_600_000.0).average().orElse(-1);

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("total", all.size());
        m.put("open", all.stream().filter(DashboardService::open).count());
        m.put("resolvedToday", resolved.stream().filter(c -> c.getResolvedAt() >= today).count());
        m.put("escalated", all.stream().filter(c -> c.getStatus() == Status.ESCALATED).count());
        m.put("unassigned", all.stream().filter(c -> open(c) && c.getAssignedTo() == null).count());
        m.put("avgResolution", avgHours < 0 ? "-" : Math.round(avgHours) + "h");
        m.put("list", all);
        return m;
    }

    public Map<String, Object> analytics() {
        List<Complaint> all = repo.findAll();

        List<Map<String, Object>> volume = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate d = LocalDate.now().minusDays(i);
            long from = startOf(d), to = startOf(d.plusDays(1));
            long n = all.stream().filter(c -> c.getCreatedAt() >= from && c.getCreatedAt() < to).count();
            volume.add(Map.of("d", d.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH), "n", n));
        }

        Map<String, Long> cats = new LinkedHashMap<>();
        for (Complaint c : all) {
            String key = c.getCategory() == null ? "Unclassified" : c.getCategory().split(" ")[0];
            cats.merge(key, 1L, Long::sum);
        }
        List<Map<String, Object>> category = new ArrayList<>();
        cats.forEach((k, v) -> category.add(Map.of("n", k, "v", v)));

        List<Map<String, Object>> sentiment = new ArrayList<>();
        for (String s : List.of("NEGATIVE", "NEUTRAL", "POSITIVE")) {
            long n = all.stream().filter(c -> s.equals(c.getSentiment())).count();
            sentiment.add(Map.of("n", s.charAt(0) + s.substring(1).toLowerCase(), "v", n));
        }

        List<Complaint> resolved = all.stream().filter(c -> c.getResolvedAt() > 0).toList();
        long onTime = resolved.stream().filter(c -> c.getResolvedAt() <= c.getSlaDueAt()).count();

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("volume", volume);
        m.put("category", category);
        m.put("sentiment", sentiment);
        m.put("sla", resolved.isEmpty() ? 100 : Math.round(100.0 * onTime / resolved.size()));
        m.put("escalations", all.stream().filter(c -> c.getTimeline().stream().anyMatch(t -> t.getStatus() == Status.ESCALATED)).count());
        m.put("aiFailed", all.stream().filter(Complaint::isAiFailed).count());
        m.put("aiOverridden", all.stream().filter(Complaint::isPriorityOverridden).count());
        return m;
    }
}
