package com.cdac.helpdesk.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class TimelineEntry {
    private Status status;
    private long at;
    private String note;
}
