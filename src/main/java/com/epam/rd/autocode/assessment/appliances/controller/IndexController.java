package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.*;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import com.epam.rd.autocode.assessment.appliances.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;

@Controller
public class IndexController {

    private final ClientService clientService;
    private final EmployeeService employeeService;
    private final ManufacturerService manufacturerService;
    private final ApplianceService applianceService;
    private final OrderService orderService;
    private final OrdersRepository ordersRepository;

    public IndexController(
            ClientService clientService,
            EmployeeService employeeService,
            ManufacturerService manufacturerService,
            ApplianceService applianceService,
            OrderService orderService,
            OrdersRepository ordersRepository
    ) {
        this.clientService = clientService;
        this.employeeService = employeeService;
        this.manufacturerService = manufacturerService;
        this.applianceService = applianceService;
        this.orderService = orderService;
        this.ordersRepository = ordersRepository;
    }

    @GetMapping({"/", "/index"})
    public String index() { return "index"; }

    @GetMapping("/clients")
    public String clients(Model model) {
        model.addAttribute("clients", clientService.getAllClients());
        return "client/clients";
    }

    @GetMapping("/clients/add")
    public String newClient(Model model) {
        model.addAttribute("client", new Client());
        return "client/newClient";
    }

    @PostMapping("/clients/add")
    public String createClient(@ModelAttribute Client client) {
        clientService.registerClient(client);
        return "redirect:/clients";
    }

    @GetMapping("/clients/{id}/delete")
    public String deleteClient(@PathVariable Long id) {
        clientService.deleteClient(id);
        return "redirect:/clients";
    }

    @GetMapping("/employees")
    public String employees(Model model) {
        model.addAttribute("employees", employeeService.getAllEmployees());
        return "employee/employees";
    }

    @GetMapping("/employees/add")
    public String newEmployee(Model model) {
        model.addAttribute("employee", new Employee());
        return "employee/newEmployee";
    }

    @PostMapping("/employees/add")
    public String createEmployee(@ModelAttribute Employee employee) {
        employeeService.createEmployee(employee);
        return "redirect:/employees";
    }

    @GetMapping("/employees/{id}/delete")
    public String deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return "redirect:/employees";
    }

    @GetMapping("/manufacturers")
    public String manufacturers(Model model) {
        model.addAttribute("manufacturers", manufacturerService.getAllManufacturers());
        return "manufacture/manufacturers";
    }

    @GetMapping("/manufacturers/add")
    public String newManufacturer(Model model) {
        model.addAttribute("manufacturer", new Manufacturer());
        return "manufacture/newManufacturer";
    }

    @PostMapping("/manufacturers/add")
    public String createManufacturer(@ModelAttribute Manufacturer manufacturer) {
        manufacturerService.createManufacturer(manufacturer);
        return "redirect:/manufacturers";
    }

    @GetMapping("/appliances")
    public String appliances(Model model) {
        model.addAttribute("appliances", applianceService.getAllAppliances());
        return "appliance/appliances";
    }

    @GetMapping("/appliances/add")
    public String newAppliance(Model model) {
        model.addAttribute("appliance", new Appliance());
        model.addAttribute("categories", Category.values());
        model.addAttribute("powerTypes", PowerType.values());
        model.addAttribute("manufacturers", manufacturerService.getAllManufacturers());
        return "appliance/newAppliance";
    }

    @PostMapping("/appliances/add")
    public String createAppliance(@ModelAttribute Appliance appliance) {
        applianceService.createAppliance(appliance);
        return "redirect:/appliances";
    }

    @GetMapping("/orders")
    public String orders(Model model) {
        model.addAttribute("orders", orderService.getAllOrders());
        return "order/orders";
    }

    @GetMapping("/orders/add")
    public String newOrder(Model model) {
        model.addAttribute("order", new Orders());
        model.addAttribute("clients", clientService.getAllClients());
        model.addAttribute("employees", employeeService.getAllEmployees());
        return "order/newOrder";
    }

    @PostMapping("/orders/add")
    public String createOrder(@ModelAttribute Orders order) {
        if (order.getEmployee() != null && order.getEmployee().getId() == null) {
            order.setEmployee(null);
        }
        orderService.createOrder(order);
        return "redirect:/orders";
    }

    @GetMapping("/orders/{id}/delete")
    public String deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return "redirect:/orders";
    }

    @GetMapping("/orders/{id}/approved")
    public String approveOrder(@PathVariable Long id) {
        Optional<Orders> maybeOrder = orderService.getOrderById(id);
        if (maybeOrder.isEmpty()) {
            return "redirect:/orders";
        }

        Orders order = maybeOrder.get();
        Long employeeId = order.getEmployee() != null
                ? order.getEmployee().getId()
                : employeeService.getAllEmployees().stream()
                        .map(Employee::getId)
                        .findFirst()
                        .orElse(null);

        if (employeeId != null) {
            orderService.approveOrder(id, employeeId);
        }
        return "redirect:/orders";
    }

    @GetMapping("/orders/{id}/unapproved")
    public String unapproveOrder(@PathVariable Long id) {
        ordersRepository.findById(id).ifPresent(order -> {
            order.setApproved(false);
            order.setEmployee(null);
            ordersRepository.save(order);
        });
        return "redirect:/orders";
    }

    @GetMapping("/orders/{id}/edit")
    public String editOrder(@PathVariable Long id, Model model) {
        Orders order = orderService.getOrderById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
        model.addAttribute("order", order);
        model.addAttribute("rows", order.getOrderRowSet());
        return "order/editOrder";
    }

    @GetMapping("/orders/{id}/choice-appliance")
    public String choiceAppliance(@PathVariable Long id, Model model) {
        model.addAttribute("ordersId", id);
        model.addAttribute("appliances", applianceService.getAllAppliances());
        return "order/choiceAppliance";
    }

    @PostMapping("/orders/{id}/add-into-order")
    public String addIntoOrder(
            @PathVariable Long id,
            @RequestParam Long ordersId,
            @RequestParam Long applianceId,
            @RequestParam Long numbers,
            @RequestParam BigDecimal price
    ) {
        Orders order = orderService.getOrderById(ordersId)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + ordersId));
        Appliance appliance = applianceService.getApplianceById(applianceId)
                .orElseThrow(() -> new RuntimeException("Appliance not found with id: " + applianceId));

        Set<OrderRow> rows = order.getOrderRowSet() == null ? new LinkedHashSet<>() : order.getOrderRowSet();
        OrderRow orderRow = new OrderRow();
        orderRow.setAppliance(appliance);
        orderRow.setNumber(numbers);
        orderRow.setAmount(price.multiply(BigDecimal.valueOf(numbers)));
        rows.add(orderRow);
        order.setOrderRowSet(rows);
        ordersRepository.save(order);

        return "redirect:/orders/" + id + "/edit";
    }
}