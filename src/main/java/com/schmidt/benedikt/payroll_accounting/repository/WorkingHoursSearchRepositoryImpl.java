package com.schmidt.benedikt.payroll_accounting.repository;

import com.schmidt.benedikt.payroll_accounting.domain.WorkingHours;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class WorkingHoursSearchRepositoryImpl implements WorkingHoursSearchRepository {

    private final MongoTemplate mongoTemplate;

    public WorkingHoursSearchRepositoryImpl(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public List<WorkingHours> search(String client, Integer employee, LocalDate startDay, LocalDate endDay) {

        Query query = new Query();
        Criteria criteria = new Criteria();

        List<Criteria> filters = new ArrayList<>();

        if (client != null) {
            filters.add(Criteria.where("client").is(client));
        }

        if (employee != null) {
            filters.add(Criteria.where("employee").is(employee));
        }

        if (startDay != null || endDay != null) {
            String start = (startDay != null) ? startDay.toString() : "0000-01-01";
            String end   = (endDay   != null) ? endDay.toString()   : "9999-12-31";

            filters.add(
                    Criteria.where("day").gte(start).lte(end)
            );
        }

        if (!filters.isEmpty()) {
            criteria = new Criteria().andOperator(filters.toArray(new Criteria[0]));
            query.addCriteria(criteria);
        }

        return mongoTemplate.find(query, WorkingHours.class);
    }
}
