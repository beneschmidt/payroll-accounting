package com.schmidt.benedikt.payroll_accounting.domain.usr;

import com.schmidt.benedikt.payroll_accounting.domain.client.Client;
import jakarta.persistence.*;

/**
 * entity for application users that are able to log into the system, therefore usrname and password are always required.
 * It does not store employees that can be joined in time entries, this should be done in a separate table.
 * Alternatively this table could be extended by necessary information like a role or just a flag if the user is
 * able to login to separate users that can call functionality from users that can only be referenced.
 */
@Entity
@Table(name = "usrs",
        uniqueConstraints = @UniqueConstraint(columnNames = {"client_name", "usrname"}))
public class Usr {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name="client_name", nullable = false)
    private Client client;
    @Column(nullable = false)
    private String usrname;
    @Column(nullable = false)
    private String password; // hashed

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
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
