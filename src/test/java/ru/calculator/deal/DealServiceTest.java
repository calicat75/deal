package ru.calculator.deal;

import com.fasterxml.jackson.databind.ObjectMapper;
import ru.calculator.deal.client.CalculatorClient;
import ru.calculator.deal.dto.request.LoanStatementRequestDto;
import ru.calculator.deal.dto.response.LoanOfferDto;
import ru.calculator.deal.entity.Client;
import ru.calculator.deal.entity.Passport;
import ru.calculator.deal.entity.Statement;
import ru.calculator.deal.entity.enums.ApplicationStatus;
import ru.calculator.deal.exception.StatementNotFoundException;
import ru.calculator.deal.mapper.DealMapper;
import ru.calculator.deal.repository.ClientRepository;
import ru.calculator.deal.repository.CreditRepository;
import ru.calculator.deal.repository.PassportRepository;
import ru.calculator.deal.repository.StatementRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.calculator.deal.service.DealService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DealServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private PassportRepository passportRepository;

    @Mock
    private StatementRepository statementRepository;

    @Mock
    private CreditRepository creditRepository;

    @Mock
    private CalculatorClient calculatorClient;

    @Mock
    private DealMapper dealMapper;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private DealService dealService;

    @Test
    void createStatementShouldSaveClientAndStatement() {
        LoanStatementRequestDto request =
                new LoanStatementRequestDto();

        Passport passport = new Passport();
        Client client = new Client();

        when(dealMapper.toPassport(request))
                .thenReturn(passport);

        when(passportRepository.save(passport))
                .thenReturn(passport);

        when(dealMapper.toClient(request, passport))
                .thenReturn(client);

        when(clientRepository.save(client))
                .thenReturn(client);

        when(statementRepository.save(any(Statement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LoanOfferDto offer = new LoanOfferDto();

        when(calculatorClient.getOffers(request))
                .thenReturn(new ArrayList<>(List.of(offer)));

        List<LoanOfferDto> result =
                dealService.createStatement(request);

        assertEquals(1, result.size());

        verify(passportRepository).save(passport);
        verify(clientRepository).save(client);
        verify(statementRepository).save(any(Statement.class));
        verify(calculatorClient).getOffers(request);

        ArgumentCaptor<Statement> captor =
                ArgumentCaptor.forClass(Statement.class);

        verify(statementRepository).save(captor.capture());

        Statement savedStatement = captor.getValue();

        assertEquals(
                ApplicationStatus.PREAPPROVAL,
                savedStatement.getStatus()
        );

        assertNotNull(savedStatement.getCreationDate());
        assertNotNull(savedStatement.getStatusHistory());
        assertEquals(1, savedStatement.getStatusHistory().size());
    }

    @Test
    void selectOfferShouldThrowWhenStatementDoesNotExist() {
        UUID statementId = UUID.randomUUID();

        LoanOfferDto offer = new LoanOfferDto();
        offer.setStatementId(statementId);

        when(statementRepository.findById(statementId))
                .thenReturn(Optional.empty());

        assertThrows(
                StatementNotFoundException.class,
                () -> dealService.selectOffer(offer)
        );

        verify(statementRepository).findById(statementId);
        verifyNoInteractions(calculatorClient);
    }
}