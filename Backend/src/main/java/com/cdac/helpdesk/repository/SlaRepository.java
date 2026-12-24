package com.cdac.helpdesk.repository;

import com.cdac.helpdesk.entity.SlaSetting;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SlaRepository extends MongoRepository<SlaSetting, String> {}
