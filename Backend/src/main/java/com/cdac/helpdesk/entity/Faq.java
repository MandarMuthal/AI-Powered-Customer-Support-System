package com.cdac.helpdesk.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** A chatbot answer. "keywords" is a comma-separated list; any match triggers the answer. */
@Document("faqs")
@Data @NoArgsConstructor @AllArgsConstructor
public class Faq {
    @Id private String id;
    private String question;
    private String keywords;
    private String answer;
    private boolean active;
}
