package ru.calculator.deal.exception;

import java.util.UUID;

public class StatementNotFoundException extends RuntimeException {

    public StatementNotFoundException(UUID statementId) {
        super("Заявка с id " + statementId + " не найдена");
    }
}