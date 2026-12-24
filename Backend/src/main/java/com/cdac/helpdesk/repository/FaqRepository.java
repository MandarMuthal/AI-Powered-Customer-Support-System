package com.cdac.helpdesk.repository;

import com.cdac.helpdesk.entity.Faq;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface FaqRepository extends MongoRepository<Faq, String> {
    List<Faq> findByActiveTrue();
}
