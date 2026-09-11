package com.epam.rd.autocode.assessment.appliances.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CartDTO {
    private Map<Long, CartItemDTO> items = new HashMap<>();
    private BigDecimal totalPrice = BigDecimal.ZERO;
    private Long totalItems = 0L;
}
