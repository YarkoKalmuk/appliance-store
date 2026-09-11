package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

public interface CartService {
    
    void addItemToCart(Long applianceId, Long quantity);
    
    void removeItemFromCart(Long applianceId);
    
    void updateItemQuantity(Long applianceId, Long quantity);
    
    Map<Long, Object> getCartItems();
    
    BigDecimal getCartTotal();
    
    Long getTotalItemCount();
    
    void clearCart();
    
    boolean isItemInCart(Long applianceId);
    
    Optional<Object> getCartItem(Long applianceId);
}
