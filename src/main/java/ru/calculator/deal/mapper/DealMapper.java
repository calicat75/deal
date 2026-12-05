package ru.calculator.deal.mapper;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import ru.calculator.deal.dto.request.LoanStatementRequestDto;
import ru.calculator.deal.dto.response.CreditDto;
import ru.calculator.deal.dto.response.LoanOfferDto;
import ru.calculator.deal.entity.Client;
import ru.calculator.deal.entity.Credit;
import ru.calculator.deal.entity.Passport;

import java.util.UUID;

@Component
public class DealMapper {

    private final ObjectMapper objectMapper;

    public DealMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public Passport toPassport(LoanStatementRequestDto request) {
        Passport passport = new Passport();

        passport.setId(UUID.randomUUID());
        passport.setSeries(request.getPassportSeries());
        passport.setNumber(request.getPassportNumber());

        return passport;
    }

    public Client toClient(
            LoanStatementRequestDto request,
            Passport passport
    ) {
        Client client = new Client();

        client.setId(UUID.randomUUID());
        client.setLastName(request.getLastName());
        client.setFirstName(request.getFirstName());
        client.setMiddleName(request.getMiddleName());
        client.setBirthDate(request.getBirthdate());
        client.setEmail(request.getEmail());
        client.setPassport(passport);

        return client;
    }

    public Credit toCredit(CreditDto creditDto) {
        Credit credit = new Credit();

        credit.setId(UUID.randomUUID());
        credit.setAmount(creditDto.getAmount());
        credit.setTerm(creditDto.getTerm());
        credit.setMonthlyPayment(creditDto.getMonthlyPayment());
        credit.setRate(creditDto.getRate());
        credit.setPsk(creditDto.getPsk());

        JsonNode paymentSchedule =
                objectMapper.valueToTree(creditDto.getPaymentSchedule());

        credit.setPaymentSchedule(paymentSchedule);
        credit.setInsuranceEnabled(creditDto.getIsInsuranceEnabled());
        credit.setSalaryClient(creditDto.getIsSalaryClient());

        return credit;
    }

    public JsonNode toJsonNode(LoanOfferDto offer) {
        return objectMapper.valueToTree(offer);
    }
}