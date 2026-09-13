package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.CartItemDTO;
import com.epam.rd.autocode.assessment.appliances.exception.ProductNotFoundException;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.service.CartService;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Service;
import org.springframework.web.context.WebApplicationContext;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
@Scope(value = WebApplicationContext.SCOPE_SESSION, proxyMode = ScopedProxyMode.TARGET_CLASS)
public class CartServiceImpl implements CartService {
    
    private final Map<Long, CartItemDTO> cart = new HashMap<>();
    private final ApplianceRepository applianceRepository;
    
    public CartServiceImpl(ApplianceRepository applianceRepository) {
        this.applianceRepository = applianceRepository;
    }
    
    @Override
    public void addItemToCart(Long applianceId, Long quantity) {
        validateInput(applianceId, quantity);
        
        var appliance = applianceRepository.findById(applianceId)
                .orElseThrow(() -> new ProductNotFoundException(applianceId));
        
        if (cart.containsKey(applianceId)) {
            CartItemDTO item = cart.get(applianceId);
            item.setQuantity(item.getQuantity() + quantity);
        } else {
            CartItemDTO item = new CartItemDTO();
            item.setApplianceId(applianceId);
            item.setApplianceName(appliance.getName());
            item.setDescription(appliance.getDescription());
            item.setQuantity(quantity);
            cart.put(applianceId, item);
        }
    }
    
    @Override
    public void removeItemFromCart(Long applianceId) {
        if (applianceId == null || applianceId <= 0) {
            throw new IllegalArgumentException("Appliance ID must be valid");
        }
        cart.remove(applianceId);
    }
    
    @Override
    public void updateItemQuantity(Long applianceId, Long quantity) {
        validateInput(applianceId, quantity);
        
        if (!cart.containsKey(applianceId)) {
            throw new IllegalArgumentException("Item not found in cart with id: " + applianceId);
        }
        
        CartItemDTO item = cart.get(applianceId);
        item.setQuantity(quantity);
    }
    
    @Override
    public Map<Long, Object> getCartItems() {
        return new HashMap<>(cart);
    }
    
    @Override
    public BigDecimal getCartTotal() {
        return cart.values().stream()
                .map(item -> {
                    var appliance = applianceRepository.findById(item.getApplianceId())
                            .orElse(null);
                    if (appliance != null) {
                        return appliance.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                    }
                    return BigDecimal.ZERO;
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    @Override
    public Long getTotalItemCount() {
        return cart.values().stream()
                .map(CartItemDTO::getQuantity)
                .reduce(0L, Long::sum);
    }
    
    @Override
    public void clearCart() {
        cart.clear();
    }
    
    @Override
    public boolean isItemInCart(Long applianceId) {
        if (applianceId == null || applianceId <= 0) {
            throw new IllegalArgumentException("Appliance ID must be valid");
        }
        return cart.containsKey(applianceId);
    }
    
    @Override
    public Optional<Object> getCartItem(Long applianceId) {
        if (applianceId == null || applianceId <= 0) {
            throw new IllegalArgumentException("Appliance ID must be valid");
        }
        return Optional.ofNullable(cart.get(applianceId));
    }
    
    private void validateInput(Long applianceId, Long quantity) {
        if (applianceId == null || applianceId <= 0) {
            throw new IllegalArgumentException("Appliance ID must be valid");
        }
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
    }
}
