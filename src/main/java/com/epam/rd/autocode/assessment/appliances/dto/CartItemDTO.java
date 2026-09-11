package com.epam.rd.autocode.assessment.appliances.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CartItemDTO {
    @NotNull(message = "validation.required")
    @Positive(message = "validation.price.positive")
    private Long applianceId;
    
    @NotBlank(message = "validation.not.blank")
    private String applianceName;
    
    @NotNull(message = "validation.required")
    @Positive(message = "validation.quantity.positive")
    private Long quantity;
    
    @Size(max = 500, message = "validation.size.max")
    private String description;
}
