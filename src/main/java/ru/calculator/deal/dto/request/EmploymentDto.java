package ru.calculator.deal.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class EmploymentDto {

    private String employmentStatus;

    private String employerINN;

    private BigDecimal salary;

    private String position;

    private Integer workExperienceTotal;

    private Integer workExperienceCurrent;
}
