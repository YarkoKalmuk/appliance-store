package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class FrontendController {

    private final ClientService clientService;
    private final EmployeeService employeeService;
    private final ManufacturerService manufacturerService;
    private final ApplianceService applianceService;
    private final OrderService orderService;

    public FrontendController(
            ClientService clientService,
            EmployeeService employeeService,
            ManufacturerService manufacturerService,
            ApplianceService applianceService,
            OrderService orderService
    ) {
        this.clientService = clientService;
        this.employeeService = employeeService;
        this.manufacturerService = manufacturerService;
        this.applianceService = applianceService;
        this.orderService = orderService;
    }

    @GetMapping({"/", "/index"})
    public String index() { return "index"; }

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/clients")
    public String clients(Model model) {
        model.addAttribute("clients", clientService.getAllClients());
        return "client/clients";
    }

    @GetMapping("/employees")
    public String employees(Model model) {
        model.addAttribute("employees", employeeService.getAllEmployees());
        return "employee/employees";
    }

    @GetMapping("/manufacturers")
    public String manufacturers(Model model) {
        model.addAttribute("manufacturers", manufacturerService.getAllManufacturers());
        return "manufacture/manufacturers";
    }

    @GetMapping("/appliances")
    public String appliances(Model model) {
        model.addAttribute("appliances", applianceService.getAllAppliances());
        return "appliance/appliances";
    }

    @GetMapping("/orders")
    public String orders(Model model) {
        model.addAttribute("orders", orderService.getAllOrders());
        return "order/orders";
    }
}