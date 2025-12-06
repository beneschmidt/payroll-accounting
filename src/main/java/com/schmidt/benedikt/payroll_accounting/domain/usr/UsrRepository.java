package com.schmidt.benedikt.payroll_accounting.domain.usr;

import com.schmidt.benedikt.payroll_accounting.domain.client.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsrRepository extends JpaRepository<Usr, Long> {
    Optional<Usr> findByClientAndUsrname(Client client, String username);
}
