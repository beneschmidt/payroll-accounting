package com.schmidt.benedikt.payroll_accounting.config.mongo;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.schmidt.benedikt.payroll_accounting.config.mongo.converters.LocalDateTimeToStringConverter;
import com.schmidt.benedikt.payroll_accounting.config.mongo.converters.LocalDateToStringConverter;
import com.schmidt.benedikt.payroll_accounting.config.mongo.converters.StringToLocalDateConverter;
import com.schmidt.benedikt.payroll_accounting.config.mongo.converters.StringToLocalDateTimeConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.SimpleMongoClientDatabaseFactory;
import org.springframework.data.mongodb.core.convert.DefaultDbRefResolver;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;

import java.util.List;

@Configuration
public class MongoConfig {

    @Bean
    public MongoCustomConversions mongoCustomConversions() {
        return new MongoCustomConversions(List.of(
                new LocalDateToStringConverter(),
                new StringToLocalDateConverter(),
                new LocalDateTimeToStringConverter(),
                new StringToLocalDateTimeConverter()
        ));
    }

    @Bean
    public MongoMappingContext mongoMappingContext(MongoCustomConversions conversions) {
        MongoMappingContext context = new MongoMappingContext();
        context.setSimpleTypeHolder(conversions.getSimpleTypeHolder());
        return context;
    }

    @Bean
    public MappingMongoConverter mappingMongoConverter(MongoDatabaseFactory factory,
                                                       MongoCustomConversions conversions,
                                                       MongoMappingContext context) {
        context.setAutoIndexCreation(true);
        MappingMongoConverter converter = new MappingMongoConverter(new DefaultDbRefResolver(factory), context);

        converter.setCustomConversions(conversions);
        converter.afterPropertiesSet();
        return converter;
    }

    @Bean
    public MongoTemplate mongoTemplate(MongoClient client, MappingMongoConverter converter) {
        MongoDatabaseFactory factory = new SimpleMongoClientDatabaseFactory(client, "payroll");
        return new MongoTemplate(factory, converter);
    }

    @Bean
    public MongoClient mongoClient() {
        return MongoClients.create("mongodb://127.0.0.1:27017");
    }
}

