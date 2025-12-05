package com.schmidt.benedikt.payroll_accounting.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "usrs",
        uniqueConstraints = @UniqueConstraint(columnNames = {"client", "usrname"}))
public class Usr {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String client;
    private String usrname;
    private String password; // hashed

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getClient() {
        return client;
    }

    public void setClient(String client) {
        this.client = client;
    }

    public String getUsrname() {
        return usrname;
    }

    public void setUsrname(String usrname) {
        this.usrname = usrname;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return "Usr{" +
                "id=" + id +
                ", client='" + client + '\'' +
                ", usrname='" + usrname + '\'' +
                '}';
    }
}
