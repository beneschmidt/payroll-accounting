package com.schmidt.benedikt.payroll_accounting.repository;

import com.schmidt.benedikt.payroll_accounting.domain.WorkingHours;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class WorkingHoursSearchRepositoryImpl implements WorkingHoursSearchRepository {

    private final MongoTemplate mongoTemplate;

    public WorkingHoursSearchRepositoryImpl(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public List<WorkingHours> search(String client, Integer employee, LocalDate day) {

        Query query = new Query();
        Criteria criteria = new Criteria();

        List<Criteria> filters = new ArrayList<>();

        if (client != null) {
            filters.add(Criteria.where("client").is(client));
        }

        if (employee != null) {
            filters.add(Criteria.where("employee").is(employee));
        }

        if (day != null) {
            Instant start = day.atStartOfDay(ZoneOffset.UTC).toInstant();
            Instant end = day.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
            filters.add(Criteria.where("day").gte(Date.from(start)).lt(Date.from(end)));
        }

        if (!filters.isEmpty()) {
            criteria = new Criteria().andOperator(filters.toArray(new Criteria[0]));
            query.addCriteria(criteria);
        }

        return mongoTemplate.find(query, WorkingHours.class);
    }
}
