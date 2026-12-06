package ru.calculator.deal.controller;

import ru.calculator.deal.dto.request.LoanStatementRequestDto;
import ru.calculator.deal.dto.response.LoanOfferDto;
import ru.calculator.deal.service.DealService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/deal")
@Tag(name = "Deal", description = "API микросервиса заявок")
public class DealController {

    private static final Logger log =
            LoggerFactory.getLogger(DealController.class);

    private final DealService dealService;

    public DealController(DealService dealService) {
        this.dealService = dealService;
    }

    @PostMapping("/statement")
    @Operation(
            summary = "Создание заявки и получение предложений"
    )
    public ResponseEntity<List<LoanOfferDto>> createStatement(
            @Valid @RequestBody LoanStatementRequestDto request
    ) {
        log.info("Получен запрос POST /deal/statement");

        List<LoanOfferDto> offers =
                dealService.createStatement(request);

        return ResponseEntity.ok(offers);
    }

    @PostMapping("/offer/select")
    @Operation(summary = "Выбор кредитного предложения")
    public ResponseEntity<Void> selectOffer(
            @RequestBody LoanOfferDto offer
    ) {
        log.info("Получен запрос POST /deal/offer/select");

        dealService.selectOffer(offer);

        return ResponseEntity.ok().build();
    }
}