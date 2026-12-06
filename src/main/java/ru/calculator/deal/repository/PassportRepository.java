package ru.calculator.deal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.calculator.deal.entity.Passport;

import java.util.UUID;

public interface PassportRepository
        extends JpaRepository<Passport, UUID> {
}