package com.cdac.helpdesk.service;

import com.cdac.helpdesk.entity.Counter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CounterService {
    private final MongoTemplate mongo;

    /** Atomically increments and returns the next number for the given key. */
    public long next(String key) {
        Counter c = mongo.findAndModify(
            Query.query(Criteria.where("_id").is(key)),
            new Update().inc("seq", 1),
            FindAndModifyOptions.options().upsert(true).returnNew(true),
            Counter.class);
        return c.getSeq();
    }
}
