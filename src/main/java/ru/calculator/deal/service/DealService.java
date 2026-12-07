package ru.calculator.deal.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.calculator.deal.client.CalculatorClient;
import ru.calculator.deal.dto.request.LoanStatementRequestDto;
import ru.calculator.deal.dto.request.ScoringDataDto;
import ru.calculator.deal.dto.response.CreditDto;
import ru.calculator.deal.dto.response.LoanOfferDto;
import ru.calculator.deal.entity.Credit;
import ru.calculator.deal.entity.Statement;
import ru.calculator.deal.mapper.DealMapper;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DealService {

    private final DealPersistenceService persistenceService;
    private final CalculatorClient calculatorClient;
    private final DealMapper dealMapper;

    public List<LoanOfferDto> createStatement(
            LoanStatementRequestDto request
    ) {
        log.info("Начало создания заявки");

        Statement statement =
                persistenceService.createStatement(request);

        List<LoanOfferDto> offers =
                calculatorClient.getOffers(request);

        for (LoanOfferDto offer : offers) {
            offer.setStatementId(statement.getId());
        }

        log.info("Предложения по заявке получены");
        return offers;
    }

    public void selectOffer(LoanOfferDto offer) {
        log.info(
                "Выбор предложения по заявке statementId={}",
                offer.getStatementId()
        );

        ScoringDataDto scoringData = persistenceService.markApproved(
                offer.getStatementId(),
                offer
        );

        CreditDto creditDto =
                calculatorClient.calculateCredit(scoringData);

        Credit credit = dealMapper.toCredit(creditDto);

        persistenceService.attachCredit(
                offer.getStatementId(),
                credit
        );
    }
}
