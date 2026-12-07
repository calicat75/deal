package ru.calculator.deal.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class LoanStatementRequestDto {

    @NotNull
    @DecimalMin(value = "10000.00")
    private BigDecimal amount;

    @NotNull
    @Min(6)
    @Max(360)
    private Integer term;

    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    private String middleName;

    @NotNull
    private LocalDate birthdate;

    @NotBlank
    @Pattern(regexp = "\\d{4}")
    private String passportSeries;

    @NotBlank
    @Pattern(regexp = "\\d{6}")
    private String passportNumber;

    @NotBlank
    @Email
    private String email;
}
