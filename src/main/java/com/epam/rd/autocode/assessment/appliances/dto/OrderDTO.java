package com.epam.rd.autocode.assessment.appliances.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderDTO {
    private Long id;
    
    @NotNull(message = "order.validation.client")
    @Positive(message = "validation.price.positive")
    private Long clientId;
    
    @Positive(message = "validation.price.positive")
    private Long employeeId;
    
    @NotEmpty(message = "order.validation.items")
    private Set<OrderRowDTO> orderRows;
    
    @DecimalMin(value = "0.01", message = "validation.price.positive")
    private BigDecimal totalAmount;
    
    private Boolean approved;
}
