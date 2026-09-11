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

    private final OrderService orderService;
    private final OrdersRepository ordersRepository;

    public IndexController(
            OrderService orderService,
            OrdersRepository ordersRepository
    ) {
        this.orderService = orderService;
        this.ordersRepository = ordersRepository;
    }

    @GetMapping({"/", "/index"})
    public String index() { 
        return "index"; 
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

        Set<OrderRow> rows = order.getOrderRowSet() == null ? new LinkedHashSet<>() : order.getOrderRowSet();
        OrderRow orderRow = new OrderRow();
        orderRow.setNumber(numbers);
        orderRow.setAmount(price.multiply(BigDecimal.valueOf(numbers)));
        rows.add(orderRow);
        order.setOrderRowSet(rows);
        ordersRepository.save(order);

        return "redirect:/orders/" + id + "/edit";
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
        orderService.approveOrder(id, 1L);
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
}