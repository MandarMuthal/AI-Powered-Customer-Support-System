package com.cdac.helpdesk.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class Reply {
    private String by;
    private String text;
    private long at;
    private boolean internal;
}
