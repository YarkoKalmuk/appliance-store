package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.*;
import com.epam.rd.autocode.assessment.appliances.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class FrontendController {

    private final ApplianceService applianceService;
    private final ClientService clientService;
    private final OrderService orderService;
    private final ManufacturerService manufacturerService;
    private static final int PAGE_SIZE = 12;

    public FrontendController(
            ApplianceService applianceService,
            ClientService clientService,
            OrderService orderService,
            ManufacturerService manufacturerService
    ) {
        this.applianceService = applianceService;
        this.clientService = clientService;
        this.orderService = orderService;
        this.manufacturerService = manufacturerService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("featuredAppliances", applianceService.getAllAppliances().stream().limit(6).toList());
        model.addAttribute("manufacturers", manufacturerService.getAllManufacturers());
        return "index";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("client", new Client());
        return "client/newClient";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute Client client) {
        clientService.registerClient(client);
        return "redirect:/login?success";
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

        if (keyword != null && !keyword.isEmpty()) {
            filteredAppliances = applianceService.searchAppliances(keyword);
        } else if (category != null && !category.isEmpty()) {
            filteredAppliances = applianceService.getAppliancesByCategory(Category.valueOf(category.toUpperCase()));
        } else if (manufacturer != null) {
            filteredAppliances = applianceService.getAppliancesByManufacturer(manufacturer);
        } else {
            filteredAppliances = applianceService.getAllAppliances();
        }

        // Apply sorting
        if (sortBy != null && !sortBy.isEmpty()) {
            filteredAppliances = applianceService.getAppliancesSorted(sortBy, sortDirection);
        }

        // Calculate total pages
        int totalPages = (int) Math.ceil((double) filteredAppliances.size() / PAGE_SIZE);

        // Apply pagination
        List<Appliance> pageAppliances = filteredAppliances.stream()
                .skip(offset)
                .limit(PAGE_SIZE)
                .toList();

        model.addAttribute("appliances", pageAppliances);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDirection", sortDirection);
        model.addAttribute("keyword", keyword);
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
        int offset = page * PAGE_SIZE;
        List<Appliance> results = applianceService.searchAppliances(keyword);
        int totalPages = (int) Math.ceil((double) results.size() / PAGE_SIZE);

        List<Appliance> pageResults = results.stream()
                .skip(offset)
                .limit(PAGE_SIZE)
                .toList();

        model.addAttribute("appliances", pageResults);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("keyword", keyword);
        model.addAttribute("manufacturers", manufacturerService.getAllManufacturers());
        model.addAttribute("categories", Category.values());
        return "appliance/appliances";
    }

    @GetMapping("/appliances/{id}")
    public String applianceDetail(@PathVariable Long id, Model model) {
        Appliance appliance = applianceService.getApplianceById(id)
                .orElseThrow(() -> new RuntimeException("Appliance not found"));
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
