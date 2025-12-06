package com.schmidt.benedikt.payroll_accounting.repository;

import com.schmidt.benedikt.payroll_accounting.domain.Client;
import com.schmidt.benedikt.payroll_accounting.domain.Usr;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsrRepository extends JpaRepository<Usr, Long> {
    Optional<Usr> findByClientAndUsrname(Client client, String username);
}
