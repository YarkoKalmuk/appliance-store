package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDTO;
import com.epam.rd.autocode.assessment.appliances.model.*;
import com.epam.rd.autocode.assessment.appliances.service.*;
import com.epam.rd.autocode.assessment.appliances.exception.DuplicateEmailException;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@Slf4j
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

    @GetMapping({"/", "/index"})
    public String home(Model model) {
        log.debug("Rendering home page");
        model.addAttribute("featuredAppliances", applianceService.getAllAppliances().stream().limit(6).toList());
        model.addAttribute("manufacturers", manufacturerService.getAllManufacturers());
        return "index";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("client", new ClientDTO());
        return "register";
    }

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute("client") ClientDTO clientDto,
            BindingResult bindingResult,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            log.debug("Registration validation failed for email='{}'", clientDto.getEmail());
            return "register";
        }

        Client client = new Client();
        client.setName(clientDto.getName());
        client.setEmail(clientDto.getEmail());
        client.setPassword(clientDto.getPassword());
        client.setCard(clientDto.getCard());

        try {
            clientService.registerClient(client);
            log.info("Registered client email='{}'", client.getEmail());
            return "redirect:/login?success";
        } catch (DuplicateEmailException ex) {
            bindingResult.rejectValue("email", "client.email.exists");
        } catch (IllegalArgumentException ex) {
            String errorCode = ex.getMessage();
            switch (errorCode) {
                case "validation.name.letters", "validation.name.blank", "user.name.is.mandatory" ->
                        bindingResult.rejectValue("name", errorCode);
                case "validation.email.invalid", "user.email.is.blank", "user.email.is.correctly" ->
                        bindingResult.rejectValue("email", errorCode);
                case "validation.password.invalid", "validation.password.letter", "user.password.is.correctly" ->
                        bindingResult.rejectValue("password", errorCode);
                case "validation.card.length", "validation.card.digits" ->
                        bindingResult.rejectValue("card", errorCode);
                default ->
                        bindingResult.rejectValue("email", errorCode);
            }
        }
        model.addAttribute("client", clientDto);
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
            log.debug("Catalog search keyword='{}'", trimmedKeyword);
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
    public String userProfile(Model model, Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            log.debug("Rendering profile for user='{}'", authentication.getName());
            clientService.getClientByEmail(authentication.getName()).ifPresentOrElse(client -> {
                model.addAttribute("client", client);
                model.addAttribute("displayName", client.getName());
                model.addAttribute("orders", orderService.getOrdersByClientId(client.getId()));
            }, () -> {
                Client client = new Client();
                client.setEmail(authentication.getName());
                model.addAttribute("client", client);
                model.addAttribute("displayName", authentication.getName());
            });
        }
        return "profile/profile";
    }

    @PostMapping("/profile/card")
    public String updateCard(
            Authentication authentication,
            @RequestParam String card,
            RedirectAttributes redirectAttributes
    ) {
        if (authentication == null || authentication.getName() == null) {
            return "redirect:/login";
        }

        String trimmedCard = card == null ? "" : card.trim();
        if (trimmedCard.isEmpty() || !trimmedCard.matches("^[0-9]{13,19}$")) {
            redirectAttributes.addFlashAttribute("cardError", true);
            log.warn("Rejected invalid card update for user='{}'", authentication.getName());
            return "redirect:/profile";
        }

        Client updatedClient = clientService.getClientByEmail(authentication.getName())
                .map(existing -> {
                    Client clientUpdates = new Client();
                    clientUpdates.setCard(trimmedCard);
                    return clientService.updateClient(existing.getId(), clientUpdates);
                })
                .orElseGet(() -> {
                    Client client = new Client();
                    client.setName("Store Customer");
                    client.setEmail(authentication.getName());
                    client.setPassword("Client12345");
                    client.setCard(trimmedCard);
                    return clientService.registerClient(client);
                });

        redirectAttributes.addFlashAttribute("cardUpdated", true);
        log.info("Updated card for user='{}'", authentication.getName());
        return "redirect:/profile";
    }

    @GetMapping("/orders")
    public String viewOrders(Authentication authentication) {
        if (authentication == null) {
            return "redirect:/login";
        }
        if (authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"))
                || authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_EMPLOYEE"))) {
            return "redirect:/management/orders";
        }
        return "redirect:/profile";
    }

    @GetMapping("/error/403")
    public String accessDenied(Model model) {
        model.addAttribute("status", 403);
        model.addAttribute("message", "Access denied");
        return "error";
    }

    @GetMapping("/error/404")
    public String notFound(Model model) {
        model.addAttribute("status", 404);
        model.addAttribute("message", "The requested page could not be found");
        return "error";
    }
}
