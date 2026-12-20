package com.cdac.helpdesk.entity;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("users")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class User {
    @Id private String id;
    private String fullName;
    @Indexed(unique = true) private String email;
    private String phone;
    private String passwordHash;
    private Role role;
    private boolean active;
    private Instant createdAt;
}
