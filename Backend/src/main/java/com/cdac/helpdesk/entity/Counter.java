package com.cdac.helpdesk.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** One document per counter, used to make Ticket IDs like TKT-2026-000123. */
@Document("counters")
@Data @NoArgsConstructor
public class Counter {
    @Id private String id;
    private long seq;
}
