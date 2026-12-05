package ru.calculator.deal.dto.response;

import ru.calculator.deal.entity.enums.ApplicationStatus;
import ru.calculator.deal.entity.enums.ChangeType;

import java.time.LocalDateTime;

public class StatementStatusHistoryDto {

    private ApplicationStatus status;

    private LocalDateTime time;

    private ChangeType changeType;

    public StatementStatusHistoryDto() {
    }

    public StatementStatusHistoryDto(
            ApplicationStatus status,
            LocalDateTime time,
            ChangeType changeType
    ) {
        this.status = status;
        this.time = time;
        this.changeType = changeType;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public void setTime(LocalDateTime time) {
        this.time = time;
    }

    public ChangeType getChangeType() {
        return changeType;
    }

    public void setChangeType(ChangeType changeType) {
        this.changeType = changeType;
    }
}