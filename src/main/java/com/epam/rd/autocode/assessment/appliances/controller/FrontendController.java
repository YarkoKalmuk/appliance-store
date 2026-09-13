package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.*;
import com.epam.rd.autocode.assessment.appliances.service.*;
import com.epam.rd.autocode.assessment.appliances.exception.DuplicateEmailException;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;

@Controller
public class FrontendController {

    private final ApplianceService applianceService;
    private final ClientService clientService;
    private final OrderService orderService;
    private final ManufacturerService manufacturerService;
    private final MessageSource messageSource;
    private static final int PAGE_SIZE = 12;

    public FrontendController(
            ApplianceService applianceService,
            ClientService clientService,
            OrderService orderService,
            ManufacturerService manufacturerService,
            MessageSource messageSource
    ) {
        this.applianceService = applianceService;
        this.clientService = clientService;
        this.orderService = orderService;
        this.manufacturerService = manufacturerService;
        this.messageSource = messageSource;
    }

    @GetMapping({"/", "/index"})
    public String home(Model model) {
        model.addAttribute("featuredAppliances", applianceService.getAllAppliances().stream().limit(6).toList());
        model.addAttribute("manufacturers", manufacturerService.getAllManufacturers());
        return "index";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("client", new Client());
        return "register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute("client") Client client, Model model, Locale locale) {
        try {
            clientService.registerClient(client);
            return "redirect:/login?success";
        } catch (DuplicateEmailException ex) {
            model.addAttribute("registrationError",
                    messageSource.getMessage("client.email.exists", null, locale));
        } catch (IllegalArgumentException ex) {
            model.addAttribute("registrationError",
                    messageSource.getMessage(ex.getMessage(), null, ex.getMessage(), locale));
        }
        model.addAttribute("client", client);
        return "register";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/appliances")
    public String appliancesCatalog(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Long manufacturer,
            Model model
    ) {
        int offset = page * PAGE_SIZE;
        List<Appliance> filteredAppliances;
        String trimmedKeyword = keyword == null ? null : keyword.trim();

        if (trimmedKeyword != null && !trimmedKeyword.isEmpty()) {
            filteredAppliances = applianceService.searchAppliances(trimmedKeyword);
        } else if (category != null && !category.isEmpty()) {
            filteredAppliances = applianceService.getAppliancesByCategory(Category.valueOf(category.toUpperCase()));
        } else if (manufacturer != null) {
            filteredAppliances = applianceService.getAppliancesByManufacturer(manufacturer);
        } else {
            filteredAppliances = applianceService.getAllAppliances();
        }

        if (sortBy != null && !sortBy.isEmpty()) {
            filteredAppliances = filteredAppliances.stream()
                    .sorted((a1, a2) -> {
                        int comparison;
                        switch (sortBy.toLowerCase()) {
                            case "name" -> comparison = a1.getName().compareToIgnoreCase(a2.getName());
                            case "price" -> comparison = a1.getPrice().compareTo(a2.getPrice());
                            case "power" -> comparison = Integer.compare(a1.getPower(), a2.getPower());
                            default -> comparison = 0;
                        }
                        return "desc".equalsIgnoreCase(sortDirection) ? -comparison : comparison;
                    })
                    .toList();
        }

        int totalPages = (int) Math.ceil((double) filteredAppliances.size() / PAGE_SIZE);

        List<Appliance> pageAppliances = filteredAppliances.stream()
                .skip(offset)
                .limit(PAGE_SIZE)
                .toList();

        model.addAttribute("appliances", pageAppliances);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDirection", sortDirection);
        model.addAttribute("keyword", trimmedKeyword);
        model.addAttribute("categories", Category.values());
        model.addAttribute("manufacturers", manufacturerService.getAllManufacturers());
        return "appliance/appliances";
    }

    @GetMapping("/appliances/search")
    public String searchAppliances(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            Model model
    ) {
        String trimmedKeyword = keyword == null ? "" : keyword.trim();
        int offset = page * PAGE_SIZE;
        List<Appliance> results = trimmedKeyword.isEmpty()
                ? applianceService.getAllAppliances()
                : applianceService.searchAppliances(trimmedKeyword);
        int totalPages = (int) Math.ceil((double) results.size() / PAGE_SIZE);

        List<Appliance> pageResults = results.stream()
                .skip(offset)
                .limit(PAGE_SIZE)
                .toList();

        model.addAttribute("appliances", pageResults);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("keyword", trimmedKeyword);
        model.addAttribute("manufacturers", manufacturerService.getAllManufacturers());
        model.addAttribute("categories", Category.values());
        return "appliance/appliances";
    }

    @GetMapping("/appliances/{id}")
    public String applianceDetail(@PathVariable Long id, Model model) {
        Appliance appliance = applianceService.getApplianceById(id).orElse(null);
        if (appliance == null) {
            return "redirect:/appliances";
        }
        model.addAttribute("appliance", appliance);
        return "appliance/detail";
    }

    @GetMapping("/profile")
    public String userProfile(Model model) {
        return "profile/profile";
    }

    @GetMapping("/orders")
    public String viewOrders(Model model) {
        model.addAttribute("orders", orderService.getAllOrders());
        return "order/orders";
    }

    @GetMapping("/orders/{id}")
    public String viewOrderDetail(@PathVariable Long id, Model model) {
        Orders order = orderService.getOrderById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        model.addAttribute("order", order);
        model.addAttribute("rows", order.getOrderRowSet());
        return "order/detail";
    }

    @GetMapping("/error/403")
    public String accessDenied() {
        return "error-403";
    }

    @GetMapping("/error/404")
    public String notFound() {
        return "error-404";
    }
}
