package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDTO;
import com.epam.rd.autocode.assessment.appliances.model.*;
import com.epam.rd.autocode.assessment.appliances.service.*;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/management")
@PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
@Slf4j
public class AdminController {

    private final ApplianceService applianceService;
    private final ManufacturerService manufacturerService;
    private final ClientService clientService;
    private final OrderService orderService;
    private final EmployeeService employeeService;
    private final ModelMapper modelMapper;

    public AdminController(
            ApplianceService applianceService,
            ManufacturerService manufacturerService,
            ClientService clientService,
            OrderService orderService,
            EmployeeService employeeService,
            ModelMapper modelMapper
    ) {
        this.applianceService = applianceService;
        this.manufacturerService = manufacturerService;
        this.clientService = clientService;
        this.orderService = orderService;
        this.employeeService = employeeService;
        this.modelMapper = modelMapper;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        log.debug("Rendering admin dashboard");
        var allAppliances = applianceService.getAllAppliances();
        var allOrders = orderService.getAllOrders();
        model.addAttribute("totalProducts", allAppliances.size());
        model.addAttribute("totalCustomers", clientService.getAllClients().size());
        model.addAttribute("totalOrders", allOrders.size());
        model.addAttribute("pendingOrders",
                allOrders.stream()
                        .filter(o -> o.getApproved() == null || !o.getApproved())
                        .toList()
                        .size()
        );
        return "management/dashboard";
    }

    @GetMapping("/appliances")
    public String listAppliances(@RequestParam(required = false) String keyword, Model model) {
        String trimmedKeyword = keyword == null ? "" : keyword.trim();
        if (!trimmedKeyword.isEmpty()) {
            log.debug("Admin appliance search keyword='{}'", trimmedKeyword);
        }
        model.addAttribute("keyword", trimmedKeyword);
        model.addAttribute("appliances", trimmedKeyword.isEmpty()
                ? applianceService.getAllAppliances()
                : applianceService.searchAppliances(trimmedKeyword));
        return "management/appliances";
    }

    @GetMapping("/appliances/new")
    public String newApplianceForm(Model model) {
        prepareApplianceFormModel(model, new Appliance());
        return "management/appliance-form";
    }

    @PostMapping("/appliances")
    public String createAppliance(@Valid @ModelAttribute Appliance appliance, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            log.warn("Appliance create validation failed: {}", bindingResult.getAllErrors());
            prepareApplianceFormModel(model, appliance);
            return "management/appliance-form";
        }
        resolveManufacturer(appliance);
        log.info("Creating appliance from admin panel name='{}'", appliance.getName());
        applianceService.createAppliance(appliance);
        return "redirect:/management/appliances";
    }

    @GetMapping("/appliances/{id}/edit")
    public String editApplianceForm(@PathVariable Long id, Model model) {
        Appliance appliance = applianceService.getApplianceById(id)
                .orElseThrow(() -> new RuntimeException("Appliance not found"));
        prepareApplianceFormModel(model, appliance);
        return "management/appliance-form";
    }

    @PostMapping("/appliances/{id}")
    public String updateAppliance(@PathVariable Long id, @Valid @ModelAttribute Appliance applianceUpdates, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            log.warn("Appliance update validation failed for id={}: {}", id, bindingResult.getAllErrors());
            applianceUpdates.setId(id);
            prepareApplianceFormModel(model, applianceUpdates);
            return "management/appliance-form";
        }
        resolveManufacturer(applianceUpdates);
        log.info("Updating appliance from admin panel id={}", id);
        applianceService.updateAppliance(id, applianceUpdates);
        return "redirect:/management/appliances";
    }

    @PostMapping("/appliances/{id}/delete")
    public String deleteAppliance(@PathVariable Long id) {
        log.info("Deleting appliance from admin panel id={}", id);
        applianceService.deleteAppliance(id);
        return "redirect:/management/appliances";
    }

    @GetMapping("/manufacturers")
    public String listManufacturers(Model model) {
        model.addAttribute("manufacturers", manufacturerService.getAllManufacturers());
        return "management/manufacturers";
    }

    @GetMapping("/manufacturers/new")
    public String newManufacturerForm(Model model) {
        model.addAttribute("manufacturer", new Manufacturer());
        return "management/manufacturer-form";
    }

    @PostMapping("/manufacturers")
    public String createManufacturer(@ModelAttribute Manufacturer manufacturer) {
        manufacturerService.createManufacturer(manufacturer);
        return "redirect:/management/manufacturers";
    }

    @GetMapping("/manufacturers/{id}/edit")
    public String editManufacturerForm(@PathVariable Long id, Model model) {
        Manufacturer manufacturer = manufacturerService.getManufacturerById(id)
                .orElseThrow(() -> new RuntimeException("Manufacturer not found"));
        model.addAttribute("manufacturer", manufacturer);
        return "management/manufacturer-form";
    }

    @PostMapping("/manufacturers/{id}")
    public String updateManufacturer(@PathVariable Long id, @ModelAttribute Manufacturer manufacturerUpdates) {
        manufacturerService.updateManufacturer(id, manufacturerUpdates);
        return "redirect:/management/manufacturers";
    }

    @PostMapping("/manufacturers/{id}/delete")
    public String deleteManufacturer(@PathVariable Long id) {
        manufacturerService.deleteManufacturer(id);
        return "redirect:/management/manufacturers";
    }

    @GetMapping("/orders")
    public String listOrders(Model model) {
        model.addAttribute("orders", orderService.getAllOrders());
        return "management/orders";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("clients", clientService.getAllClients());
        model.addAttribute("employees", employeeService.getAllEmployees());
        return "management/users";
    }

    @PostMapping("/orders/{id}/status")
    public String updateOrderStatus(@PathVariable Long id, @RequestParam OrderStatus status) {
        log.info("Updating order status id={} status={}", id, status);
        orderService.updateOrderStatus(id, status);
        return "redirect:/management/orders";
    }

    @PostMapping("/orders/{id}/delete")
    public String deleteOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            orderService.deleteOrder(id);
        } catch (IllegalStateException ex) {
            log.warn("Blocked order deletion id={}: {}", id, ex.getMessage());
            redirectAttributes.addFlashAttribute("deleteBlockedOrder", true);
        }
        return "redirect:/management/orders";
    }

    @GetMapping("/clients")
    public String listClients(Model model) {
        model.addAttribute("clients", clientService.getAllClients());
        return "management/clients";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/clients/{id}/delete")
    public String deleteClient(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            clientService.deleteClient(id);
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("deleteBlocked", true);
            return "redirect:/management/users";
        }
        return "redirect:/management/users";
    }

    @GetMapping("/clients/{id}")
    public String viewClientDetail(@PathVariable Long id, Model model) {
        Client client = clientService.getClientById(id)
                .orElseThrow(() -> new RuntimeException("Client not found"));
        model.addAttribute("client", client);
        return "management/client-detail";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/employees")
    public String listEmployees(Model model) {
        return "redirect:/management/users";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/employees/new")
    public String newEmployeeForm(Model model) {
        model.addAttribute("employee", new Employee());
        return "management/employee-form";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/employees")
    public String createEmployee(@Valid @ModelAttribute Employee employee, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("employee", employee);
            return "management/employee-form";
        }
        employeeService.createEmployee(employee);
        return "redirect:/management/users";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/employees/{id}/edit")
    public String editEmployeeForm(@PathVariable Long id, Model model) {
        Employee employee = employeeService.getEmployeeById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
        model.addAttribute("employee", employee);
        return "management/employee-form";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/employees/{id}")
    public String updateEmployee(@PathVariable Long id, @Valid @ModelAttribute Employee employeeUpdates, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            employeeUpdates.setId(id);
            model.addAttribute("employee", employeeUpdates);
            return "management/employee-form";
        }
        employeeService.updateEmployee(id, employeeUpdates);
        return "redirect:/management/users";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/employees/{id}/delete")
    public String deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return "redirect:/management/users";
    }

    private void resolveManufacturer(Appliance appliance) {
        if (appliance == null || appliance.getManufacturer() == null || appliance.getManufacturer().getId() == null) {
            return;
        }
        Manufacturer manufacturer = manufacturerService.getManufacturerById(appliance.getManufacturer().getId())
                .orElseThrow(() -> new RuntimeException("Manufacturer not found"));
        appliance.setManufacturer(manufacturer);
    }

    private void prepareApplianceFormModel(Model model, Appliance appliance) {
        if (appliance.getManufacturer() == null) {
            appliance.setManufacturer(new Manufacturer());
        }
        model.addAttribute("appliance", appliance);
        model.addAttribute("categories", Category.values());
        model.addAttribute("powerTypes", PowerType.values());
        model.addAttribute("manufacturers", manufacturerService.getAllManufacturers());
    }
}
