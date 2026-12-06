package ru.calculator.deal.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import ru.calculator.deal.client.CalculatorClient;
import ru.calculator.deal.dto.request.LoanStatementRequestDto;
import ru.calculator.deal.dto.request.ScoringDataDto;
import ru.calculator.deal.dto.response.CreditDto;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class DealService {

    private static final Logger log =
            LoggerFactory.getLogger(DealService.class);

    private final ClientRepository clientRepository;
    private final PassportRepository passportRepository;
    private final StatementRepository statementRepository;
    private final CreditRepository creditRepository;
    private final CalculatorClient calculatorClient;
    private final DealMapper dealMapper;
    private final ObjectMapper objectMapper;

    public DealService(
            ClientRepository clientRepository,
            PassportRepository passportRepository,
            StatementRepository statementRepository,
            CreditRepository creditRepository,
            CalculatorClient calculatorClient,
            DealMapper dealMapper,
            ObjectMapper objectMapper
    ) {
        this.clientRepository = clientRepository;
        this.passportRepository = passportRepository;
        this.statementRepository = statementRepository;
        this.creditRepository = creditRepository;
        this.calculatorClient = calculatorClient;
        this.dealMapper = dealMapper;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public List<LoanOfferDto> createStatement(
            LoanStatementRequestDto request
    ) {
        log.info("Начало создания заявки");

        Passport passport = dealMapper.toPassport(request);
        passport = passportRepository.save(passport);

        Client client = dealMapper.toClient(request, passport);
        client = clientRepository.save(client);

        Statement statement = new Statement();
        statement.setId(UUID.randomUUID());
        statement.setClient(client);
        statement.setStatus(ApplicationStatus.PREAPPROVAL);
        statement.setCreationDate(LocalDateTime.now());
        statement.setStatusHistory(
                new java.util.ArrayList<>()
        );

        statement.getStatusHistory().add(
                new StatementStatusHistoryDto(
                        ApplicationStatus.PREAPPROVAL,
                        LocalDateTime.now(),
                        ChangeType.AUTOMATIC
                )
        );

        statement = statementRepository.save(statement);

        log.info("Заявка сохранена, statementId={}", statement.getId());

        List<LoanOfferDto> offers =
                calculatorClient.getOffers(request);

        for (LoanOfferDto offer : offers) {
            offer.setStatementId(statement.getId());
        }

        log.info("Предложения по заявке получены");
        return offers;
    }

    @Transactional
    public void selectOffer(LoanOfferDto offer) {
        log.info(
                "Выбор предложения по заявке statementId={}",
                offer.getStatementId()
        );

        Statement statement = statementRepository
                .findById(offer.getStatementId())
                .orElseThrow(() ->
                        new StatementNotFoundException(
                                offer.getStatementId()
                        )
                );

        statement.setStatus(ApplicationStatus.APPROVED);
        statement.setAppliedOffer(
                dealMapper.toJsonNode(offer)
        );

        statement.getStatusHistory().add(
                new StatementStatusHistoryDto(
                        ApplicationStatus.CC_APPROVED,
                        LocalDateTime.now(),
                        ChangeType.AUTOMATIC
                )
        );

        statementRepository.save(statement);

        ScoringDataDto scoringData =
                createScoringData(statement, offer);

        CreditDto creditDto =
                calculatorClient.calculateCredit(scoringData);

        Credit credit = dealMapper.toCredit(creditDto);
        credit = creditRepository.save(credit);

        statement.setCredit(credit);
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

    private ScoringDataDto createScoringData(
            Statement statement,
            LoanOfferDto offer
    ) {
        Client client = statement.getClient();
        Passport passport = client.getPassport();

        ScoringDataDto scoringData = new ScoringDataDto();

        scoringData.setAmount(offer.getTotalAmount());
        scoringData.setTerm(offer.getTerm());

        scoringData.setFirstName(client.getFirstName());
        scoringData.setLastName(client.getLastName());
        scoringData.setMiddleName(client.getMiddleName());
        scoringData.setBirthdate(client.getBirthDate());

        scoringData.setPassportSeries(passport.getSeries());
        scoringData.setPassportNumber(passport.getNumber());

        scoringData.setIsInsuranceEnabled(
                offer.getIsInsuranceEnabled()
        );
        scoringData.setIsSalaryClient(
                offer.getIsSalaryClient()
        );

        log.info("Данные для скоринга сформированы");

        return scoringData;
    }
}