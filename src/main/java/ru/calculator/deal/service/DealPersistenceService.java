package ru.calculator.deal.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.calculator.deal.dto.request.LoanStatementRequestDto;
import ru.calculator.deal.dto.request.ScoringDataDto;
import ru.calculator.deal.dto.response.LoanOfferDto;
import ru.calculator.deal.dto.response.StatementStatusHistoryDto;
import ru.calculator.deal.entity.Client;
import ru.calculator.deal.entity.Credit;
import ru.calculator.deal.entity.Passport;
import ru.calculator.deal.entity.Statement;
import ru.calculator.deal.entity.enums.ApplicationStatus;
import ru.calculator.deal.entity.enums.ChangeType;
import ru.calculator.deal.exception.StatementNotFoundException;
import ru.calculator.deal.mapper.DealMapper;
import ru.calculator.deal.repository.ClientRepository;
import ru.calculator.deal.repository.CreditRepository;
import ru.calculator.deal.repository.PassportRepository;
import ru.calculator.deal.repository.StatementRepository;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DealPersistenceService {

    private final ClientRepository clientRepository;
    private final PassportRepository passportRepository;
    private final StatementRepository statementRepository;
    private final CreditRepository creditRepository;
    private final DealMapper dealMapper;

    @Transactional
    public Statement createStatement(LoanStatementRequestDto request) {
        log.info("Сохранение заявки и связанных сущностей");

        Passport passport = dealMapper.toPassport(request);
        passport = passportRepository.save(passport);

        Client client = dealMapper.toClient(request, passport);
        client = clientRepository.save(client);

        Statement statement = new Statement();
        statement.setId(UUID.randomUUID());
        statement.setClient(client);
        statement.setStatus(ApplicationStatus.PREAPPROVAL);
        statement.setCreationDate(LocalDateTime.now());
        statement.getStatusHistory().add(
                new StatementStatusHistoryDto(
                        ApplicationStatus.PREAPPROVAL,
                        LocalDateTime.now(),
                        ChangeType.AUTOMATIC
                )
        );

        statement = statementRepository.save(statement);

        log.info("Заявка сохранена, statementId={}", statement.getId());
        return statement;
    }

    @Transactional
    public ScoringDataDto markApproved(
            UUID statementId,
            LoanOfferDto offer
    ) {
        Statement statement = statementRepository
                .findById(statementId)
                .orElseThrow(() ->
                        new StatementNotFoundException(statementId)
                );

        statement.setStatus(ApplicationStatus.APPROVED);
        statement.setAppliedOffer(
                dealMapper.toAppliedOfferJson(offer)
        );

        statement.getStatusHistory().add(
                new StatementStatusHistoryDto(
                        ApplicationStatus.APPROVED,
                        LocalDateTime.now(),
                        ChangeType.AUTOMATIC
                )
        );

        statementRepository.save(statement);

        return dealMapper.toScoringData(statement, offer);
    }

    @Transactional
    public void attachCredit(UUID statementId, Credit credit) {
        Statement statement = statementRepository
                .findById(statementId)
                .orElseThrow(() ->
                        new StatementNotFoundException(statementId)
                );

        Credit savedCredit = creditRepository.save(credit);

        statement.setCredit(savedCredit);
        statement.setStatus(ApplicationStatus.CC_APPROVED);

        statement.getStatusHistory().add(
                new StatementStatusHistoryDto(
                        ApplicationStatus.CC_APPROVED,
                        LocalDateTime.now(),
                        ChangeType.AUTOMATIC
                )
        );

        statementRepository.save(statement);

        log.info(
                "Кредит сохранён, заявка переведена в CC_APPROVED"
        );
    }
}
