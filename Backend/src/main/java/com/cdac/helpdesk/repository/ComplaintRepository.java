package com.cdac.helpdesk.repository;

import com.cdac.helpdesk.entity.Complaint;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ComplaintRepository extends MongoRepository<Complaint, String> {
    List<Complaint> findByCustomerEmailOrderByCreatedAtDesc(String email);
    Optional<Complaint> findByTicketId(String ticketId);
    long countByCustomerEmailAndCreatedAtGreaterThan(String email, long since);
}
