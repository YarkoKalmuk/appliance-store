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
public class ApplianceDTO {
    private Long id;
    
    @NotBlank(message = "validation.not.blank")
    @Size(min = 2, max = 100, message = "validation.size.min")
    private String name;
    
    private String category;
    
    @Size(max = 50, message = "validation.size.max")
    private String model;
    
    private String powerType;
    
    @Size(max = 255, message = "validation.size.max")
    private String characteristic;
    
    @Size(max = 500, message = "validation.size.max")
    private String description;
    
    @Positive(message = "validation.price.positive")
    private Integer power;
    
    @NotNull(message = "validation.required")
    @DecimalMin(value = "0.01", message = "validation.price.positive")
    private BigDecimal price;
}
