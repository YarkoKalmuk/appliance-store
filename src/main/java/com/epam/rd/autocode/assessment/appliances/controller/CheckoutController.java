package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.exception.ProductNotFoundException;
import com.epam.rd.autocode.assessment.appliances.service.CartService;
import com.epam.rd.autocode.assessment.appliances.service.CheckoutService;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    private final CheckoutService checkoutService;
    private final CartService cartService;

    public CheckoutController(CheckoutService checkoutService, CartService cartService) {
        this.checkoutService = checkoutService;
        this.cartService = cartService;
    }

    @PostMapping("/place-order")
    public String placeOrder(Authentication authentication, RedirectAttributes redirectAttributes) {
        if (authentication == null || authentication instanceof AnonymousAuthenticationToken) {
            return "redirect:/login";
        }

        var cartItems = cartService.getCartItems();
        if (cartItems == null || cartItems.isEmpty()) {
            redirectAttributes.addFlashAttribute("checkoutError", true);
            return "redirect:/cart";
        }

        try {
            checkoutService.placeOrder(authentication.getName());
            redirectAttributes.addFlashAttribute("checkoutSuccess", true);
            return "redirect:/profile";
        } catch (ProductNotFoundException ex) {
            redirectAttributes.addFlashAttribute("checkoutError", true);
            redirectAttributes.addFlashAttribute("checkoutErrorMessage", "checkout.product.missing");
            return "redirect:/cart";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("checkoutError", true);
            redirectAttributes.addFlashAttribute("checkoutErrorMessage", ex.getMessage());
            return "redirect:/cart";
        }
    }
}
