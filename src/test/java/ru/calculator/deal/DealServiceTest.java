package ru.calculator.deal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.calculator.deal.client.CalculatorClient;
import ru.calculator.deal.dto.request.LoanStatementRequestDto;
import ru.calculator.deal.dto.request.ScoringDataDto;
import ru.calculator.deal.dto.response.CreditDto;
import ru.calculator.deal.dto.response.LoanOfferDto;
import ru.calculator.deal.entity.Credit;
import ru.calculator.deal.entity.Statement;
import ru.calculator.deal.exception.StatementNotFoundException;
import ru.calculator.deal.mapper.DealMapper;
import ru.calculator.deal.service.DealPersistenceService;
import ru.calculator.deal.service.DealService;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DealServiceTest {

    @Mock
    private DealPersistenceService persistenceService;

    @Mock
    private CalculatorClient calculatorClient;

    @Mock
    private DealMapper dealMapper;

    @InjectMocks
    private DealService dealService;

    @Test
    void createStatementShouldAttachStatementIdToOffers() {
        LoanStatementRequestDto request = new LoanStatementRequestDto();

        Statement statement = new Statement();
        UUID statementId = UUID.randomUUID();
        statement.setId(statementId);

        when(persistenceService.createStatement(request))
                .thenReturn(statement);

        LoanOfferDto offer = new LoanOfferDto();

        when(calculatorClient.getOffers(request))
                .thenReturn(new ArrayList<>(List.of(offer)));

        List<LoanOfferDto> result =
                dealService.createStatement(request);

        assertEquals(1, result.size());
        assertEquals(statementId, result.get(0).getStatementId());

        verify(persistenceService).createStatement(request);
        verify(calculatorClient).getOffers(request);
    }

    @Test
    void selectOfferShouldThrowWhenStatementDoesNotExist() {
        UUID statementId = UUID.randomUUID();

        LoanOfferDto offer = new LoanOfferDto();
        offer.setStatementId(statementId);

        when(persistenceService.markApproved(statementId, offer))
                .thenThrow(new StatementNotFoundException(statementId));

        assertThrows(
                StatementNotFoundException.class,
                () -> dealService.selectOffer(offer)
        );

        verify(persistenceService).markApproved(statementId, offer);
        verifyNoInteractions(calculatorClient);
    }

    @Test
    void selectOfferShouldCalculateCreditAndAttachIt() {
        UUID statementId = UUID.randomUUID();

        LoanOfferDto offer = new LoanOfferDto();
        offer.setStatementId(statementId);

        ScoringDataDto scoringData = new ScoringDataDto();
        CreditDto creditDto = new CreditDto();
        Credit credit = new Credit();

        when(persistenceService.markApproved(statementId, offer))
                .thenReturn(scoringData);
        when(calculatorClient.calculateCredit(scoringData))
                .thenReturn(creditDto);
        when(dealMapper.toCredit(creditDto))
                .thenReturn(credit);

        dealService.selectOffer(offer);

        verify(persistenceService).markApproved(statementId, offer);
        verify(calculatorClient).calculateCredit(scoringData);
        verify(dealMapper).toCredit(creditDto);
        verify(persistenceService).attachCredit(statementId, credit);
    }
}
