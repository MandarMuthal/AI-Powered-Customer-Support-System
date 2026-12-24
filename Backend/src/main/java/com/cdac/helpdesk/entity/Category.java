package com.cdac.helpdesk.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** A complaint category and the department that handles it. */
@Document("categories")
@Data @NoArgsConstructor @AllArgsConstructor
public class Category {
    @Id private String id;
    @Indexed(unique = true) private String name;
    private String department;
    private boolean active;
}
