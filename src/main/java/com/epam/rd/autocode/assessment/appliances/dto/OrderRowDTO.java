package com.epam.rd.autocode.assessment.appliances.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderRowDTO {
    private Long id;
    
    @NotNull(message = "validation.required")
    @Positive(message = "validation.price.positive")
    private Long applianceId;
    
    @NotNull(message = "validation.required")
    @DecimalMin(value = "0.01", message = "validation.price.positive")
    private BigDecimal amount;
    
    @NotNull(message = "validation.required")
    @Positive(message = "validation.quantity.positive")
    private Long number;
}
