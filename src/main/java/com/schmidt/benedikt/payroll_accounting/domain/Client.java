package com.schmidt.benedikt.payroll_accounting.domain;

import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "clients")
public class Client {

    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
