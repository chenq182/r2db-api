package com.riskbird.r2db_api.service;

import com.riskbird.r2db_api.entity.RequestCounter;
import io.opentelemetry.instrumentation.annotations.SpanAttribute;
import io.opentelemetry.instrumentation.annotations.WithSpan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.data.relational.core.query.Query;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class DemoService {
    @Autowired
    private R2dbcEntityTemplate entityTemplate;

    @WithSpan
    public Mono<String> demo(@SpanAttribute("param1") String input){
        Query query = Query.query(Criteria.where("ID").is(input.toUpperCase()));
        return entityTemplate.selectOne(query, RequestCounter.class)
                .flatMap(foundEntity -> {
                    foundEntity.setCount(foundEntity.getCount()+1);
                    return entityTemplate.update(foundEntity);
                })
                .switchIfEmpty(entityTemplate.insert(new RequestCounter(input.toUpperCase(), 1L))).map(RequestCounter::toString);
    }
}
