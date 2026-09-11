package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDTO;
import com.epam.rd.autocode.assessment.appliances.model.*;
import com.epam.rd.autocode.assessment.appliances.service.*;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/management")
@PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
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
        model.addAttribute("applianceCount", applianceService.getAllAppliances().size());
        model.addAttribute("clientCount", clientService.getAllClients().size());
        model.addAttribute("orderCount", orderService.getAllOrders().size());
        model.addAttribute("pendingOrders",
                orderService.getAllOrders().stream()
                        .filter(o -> o.getApproved() == null || !o.getApproved())
                        .toList()
                        .size()
        );
        return "management/dashboard";
    }

    @GetMapping("/appliances")
    public String listAppliances(Model model) {
        model.addAttribute("appliances", applianceService.getAllAppliances());
        return "management/appliances";
    }

    @GetMapping("/appliances/new")
    public String newApplianceForm(Model model) {
        model.addAttribute("appliance", new Appliance());
        model.addAttribute("categories", Category.values());
        model.addAttribute("powerTypes", PowerType.values());
        model.addAttribute("manufacturers", manufacturerService.getAllManufacturers());
        return "management/appliance-form";
    }

    @PostMapping("/appliances")
    public String createAppliance(@Valid @ModelAttribute Appliance appliance) {
        applianceService.createAppliance(appliance);
        return "redirect:/management/appliances";
    }

    @GetMapping("/appliances/{id}/edit")
    public String editApplianceForm(@PathVariable Long id, Model model) {
        Appliance appliance = applianceService.getApplianceById(id)
                .orElseThrow(() -> new RuntimeException("Appliance not found"));
        model.addAttribute("appliance", appliance);
        model.addAttribute("categories", Category.values());
        model.addAttribute("powerTypes", PowerType.values());
        model.addAttribute("manufacturers", manufacturerService.getAllManufacturers());
        return "management/appliance-form";
    }

    @PostMapping("/appliances/{id}")
    public String updateAppliance(@PathVariable Long id, @Valid @ModelAttribute Appliance applianceUpdates) {
        applianceService.updateAppliance(id, applianceUpdates);
        return "redirect:/management/appliances";
    }

    @PostMapping("/appliances/{id}/delete")
    public String deleteAppliance(@PathVariable Long id) {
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

    @GetMapping("/orders/{id}")
    public String viewOrderDetail(@PathVariable Long id, Model model) {
        Orders order = orderService.getOrderById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        model.addAttribute("order", order);
        model.addAttribute("rows", order.getOrderRowSet());
        model.addAttribute("employees", employeeService.getAllEmployees());
        return "management/order-detail";
    }

    @PostMapping("/orders/{id}/approve")
    public String approveOrder(@PathVariable Long id, @RequestParam Long employeeId) {
        orderService.approveOrder(id, employeeId);
        return "redirect:/management/orders";
    }

    @PostMapping("/orders/{id}/reject")
    public String rejectOrder(@PathVariable Long id) {
        Orders order = orderService.getOrderById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setApproved(false);
        order.setEmployee(null);
        orderService.createOrder(order);
        return "redirect:/management/orders";
    }

    @GetMapping("/clients")
    public String listClients(Model model) {
        model.addAttribute("clients", clientService.getAllClients());
        return "management/clients";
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
        model.addAttribute("employees", employeeService.getAllEmployees());
        return "management/employees";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/employees/new")
    public String newEmployeeForm(Model model) {
        model.addAttribute("employee", new Employee());
        return "management/employee-form";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/employees")
    public String createEmployee(@ModelAttribute Employee employee) {
        employeeService.createEmployee(employee);
        return "redirect:/management/employees";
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
    public String updateEmployee(@PathVariable Long id, @ModelAttribute Employee employeeUpdates) {
        employeeService.updateEmployee(id, employeeUpdates);
        return "redirect:/management/employees";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/employees/{id}/delete")
    public String deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return "redirect:/management/employees";
    }
}
