package ru.calculator.deal.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import ru.calculator.deal.dto.request.LoanStatementRequestDto;
import ru.calculator.deal.dto.request.ScoringDataDto;
import ru.calculator.deal.dto.response.CreditDto;
import ru.calculator.deal.dto.response.LoanOfferDto;

import java.util.List;

@Slf4j
@Component
public class CalculatorClient {

    private final RestClient restClient;
    private final String calculatorUrl;
    private final String offersPath;
    private final String calcPath;

    public CalculatorClient(
            RestClient restClient,
            @Value("${calculator.url}") String calculatorUrl,
            @Value("${calculator.endpoints.offers}") String offersPath,
            @Value("${calculator.endpoints.calc}") String calcPath
    ) {
        this.restClient = restClient;
        this.calculatorUrl = calculatorUrl;
        this.offersPath = offersPath;
        this.calcPath = calcPath;
    }

    public List<LoanOfferDto> getOffers(LoanStatementRequestDto request) {
        log.info("Отправка запроса предложений в Calculator");

        List<LoanOfferDto> offers = restClient.post()
                .uri(calculatorUrl + offersPath)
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
                .uri(calculatorUrl + calcPath)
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
