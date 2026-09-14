package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.CartItemDTO;
import com.epam.rd.autocode.assessment.appliances.exception.ProductNotFoundException;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.service.CartService;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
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
        log.info("Adding appliance id={} quantity={} to cart", applianceId, quantity);
        
        if (cart.containsKey(applianceId)) {
            CartItemDTO item = cart.get(applianceId);
            item.setQuantity(item.getQuantity() + quantity);
            if (item.getPrice() == null) {
                item.setPrice(appliance.getPrice());
            }
        } else {
            CartItemDTO item = new CartItemDTO();
            item.setApplianceId(applianceId);
            item.setApplianceName(appliance.getName());
            item.setDescription(appliance.getDescription());
            item.setPrice(appliance.getPrice());
            item.setQuantity(quantity);
            cart.put(applianceId, item);
        }
    }
    
    @Override
    public void removeItemFromCart(Long applianceId) {
        if (applianceId == null || applianceId <= 0) {
            throw new IllegalArgumentException("Appliance ID must be valid");
        }
        log.info("Removing appliance id={} from cart", applianceId);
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
        log.info("Updated cart item id={} quantity={}", applianceId, quantity);
    }
    
    @Override
    public Map<Long, CartItemDTO> getCartItems() {
        cart.values().forEach(item -> {
            if (item.getPrice() == null && item.getApplianceId() != null) {
                applianceRepository.findById(item.getApplianceId())
                        .map(appliance -> appliance.getPrice())
                        .ifPresent(item::setPrice);
            }
        });
        return new HashMap<>(cart);
    }
    
    @Override
    public BigDecimal getCartTotal() {
        return cart.values().stream()
                .map(item -> {
                    BigDecimal itemPrice = item.getPrice();
                    if (itemPrice == null && item.getApplianceId() != null) {
                        itemPrice = applianceRepository.findById(item.getApplianceId())
                                .map(appliance -> appliance.getPrice())
                                .orElse(BigDecimal.ZERO);
                    }
                    if (itemPrice != null) {
                        return itemPrice.multiply(BigDecimal.valueOf(item.getQuantity()));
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
        log.debug("Clearing cart");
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
    public Optional<CartItemDTO> getCartItem(Long applianceId) {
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
