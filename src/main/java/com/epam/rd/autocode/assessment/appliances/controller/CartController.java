package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.service.CartService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public String viewCart(Model model) {
        model.addAttribute("cartItems", cartService.getCartItems());
        model.addAttribute("cartTotal", cartService.getCartTotal());
        return "cart/cart";
    }

    @PostMapping("/add")
    public String addToCart(
            @RequestParam Long applianceId,
            @RequestParam(defaultValue = "1") Long quantity,
            @RequestParam(required = false, defaultValue = "/appliances") String returnUrl
    ) {
        cartService.addItemToCart(applianceId, quantity);
        return "redirect:" + returnUrl;
    }

    @PostMapping("/update")
    public String updateCart(
            @RequestParam Long applianceId,
            @RequestParam Long quantity
    ) {
        cartService.updateItemQuantity(applianceId, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/remove")
    public String removeFromCart(@RequestParam Long applianceId) {
        cartService.removeItemFromCart(applianceId);
        return "redirect:/cart";
    }

    @PostMapping("/clear")
    public String clearCart() {
        cartService.clearCart();
        return "redirect:/cart";
    }
}
