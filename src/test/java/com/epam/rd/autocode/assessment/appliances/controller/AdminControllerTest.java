package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.OrderStatus;
import com.epam.rd.autocode.assessment.appliances.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.ui.Model;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminControllerTest {

    @Mock private ApplianceService applianceService;
    @Mock private ManufacturerService manufacturerService;
    @Mock private ClientService clientService;
    @Mock private OrderService orderService;
    @Mock private EmployeeService employeeService;
    @Mock private Model model;

    private AdminController controller;

    @BeforeEach
    void setUp() {
        controller = new AdminController(applianceService, manufacturerService, clientService, orderService, employeeService, new ModelMapper());
    }

    @Test
    void listAppliancesSearchesByTrimmedKeyword() {
        when(applianceService.searchAppliances("mixer")).thenReturn(List.of(new Appliance()));

        assertEquals("management/appliances", controller.listAppliances(" mixer ", model));
        verify(applianceService).searchAppliances("mixer");
    }

    @Test
    void updateOrderStatusDelegatesToOrderService() {
        assertEquals("redirect:/management/orders", controller.updateOrderStatus(5L, OrderStatus.DONE));
        verify(orderService).updateOrderStatus(5L, OrderStatus.DONE);
    }

    @Test
    void deleteOrderDelegatesToOrderService() {
        assertEquals("redirect:/management/orders", controller.deleteOrder(7L, mock(RedirectAttributes.class)));
        verify(orderService).deleteOrder(7L);
    }
}
