package ru.calculator.deal.client;

import ru.calculator.deal.dto.request.ScoringDataDto;
import ru.calculator.deal.dto.response.CreditDto;
import ru.calculator.deal.dto.response.LoanOfferDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import ru.calculator.deal.dto.request.LoanStatementRequestDto;

import java.util.List;

@Component
public class CalculatorClient {

    private static final Logger log =
            LoggerFactory.getLogger(CalculatorClient.class);

    private final RestClient restClient;
    private final String calculatorUrl;

    public CalculatorClient(
            RestClient restClient,
            @Value("${calculator.url}") String calculatorUrl
    ) {
        this.restClient = restClient;
        this.calculatorUrl = calculatorUrl;
    }

    public List<LoanOfferDto> getOffers(LoanStatementRequestDto request) {
        log.info("Отправка запроса предложений в Calculator");

        List<LoanOfferDto> offers = restClient.post()
                .uri(calculatorUrl + "/calculator/offers")
                .body(request)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        if (offers == null) {
            throw new IllegalStateException(
                    "Calculator вернул пустой ответ при запросе предложений"
            );
        }

        log.info("Calculator вернул {} предложений", offers.size());
        return offers;
    }

    public CreditDto calculateCredit(ScoringDataDto request) {
        log.info("Отправка данных на полный расчёт кредита");

        CreditDto credit = restClient.post()
                .uri(calculatorUrl + "/calculator/calc")
                .body(request)
                .retrieve()
                .body(CreditDto.class);

        if (credit == null) {
            throw new IllegalStateException(
                    "Calculator вернул пустой ответ при расчёте кредита"
            );
        }

        log.info("Calculator успешно рассчитал кредит");
        return credit;
    }
}