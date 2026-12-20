package com.cdac.helpdesk.entity;

import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** Times are epoch milliseconds, which is what the React app expects. */
@Document("complaints")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Complaint {
    @Id private String id;
    @Indexed(unique = true) private String ticketId;
    @Indexed private String customerEmail;
    private String customerName;
    private String subject;
    private String description;
    private String referenceNo;
    private Status status;
    private Priority priority;
    private String category;
    private String department;
    private String sentiment;
    private double confidence;
    private String summary;
    private String assignedTo;
    private long createdAt;
    private long slaDueAt;
    private long resolvedAt;
    private boolean aiReview;
    private boolean aiFailed;
    private boolean priorityOverridden;
    @Builder.Default private List<TimelineEntry> timeline = new ArrayList<>();
    @Builder.Default private List<Reply> replies = new ArrayList<>();
}
