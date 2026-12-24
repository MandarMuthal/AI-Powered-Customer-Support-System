package com.cdac.helpdesk.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** Resolution target in hours per priority. There is always exactly one document, with id "sla". */
@Document("sla_settings")
@Data @NoArgsConstructor @AllArgsConstructor
public class SlaSetting {
    @Id private String id = "sla";
    private int critical;
    private int high;
    private int medium;
    private int low;
}
