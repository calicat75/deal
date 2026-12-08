package ru.calculator.deal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.calculator.deal.entity.Client;

import java.util.UUID;

public interface ClientRepository
        extends JpaRepository<Client, UUID> {
}