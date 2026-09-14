package com.epam.rd.autocode.assessment.appliances.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CartItemDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @NotNull(message = "{validation.required}")
    @Positive(message = "{validation.price.positive}")
    private Long applianceId;
    
    @NotBlank(message = "{validation.not.blank}")
    private String applianceName;
    
    @NotNull(message = "{validation.required}")
    @Positive(message = "{validation.quantity.positive}")
    private Long quantity;
    
    @Positive(message = "{validation.price.positive}")
    private BigDecimal price;

    @Size(max = 500, message = "{validation.size.max}")
    private String description;
}
