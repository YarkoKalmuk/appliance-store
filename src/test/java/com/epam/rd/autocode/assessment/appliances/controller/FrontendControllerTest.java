package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FrontendControllerTest {

    @Mock private ApplianceService applianceService;
    @Mock private ClientService clientService;
    @Mock private OrderService orderService;
    @Mock private ManufacturerService manufacturerService;
    @Mock private Model model;

    private FrontendController controller;

    @BeforeEach
    void setUp() {
        controller = new FrontendController(applianceService, clientService, orderService, manufacturerService);
    }

    @Test
    void homeUsesFeaturedAppliances() {
        when(applianceService.getAllAppliances()).thenReturn(List.of(new Appliance(), new Appliance()));
        when(manufacturerService.getAllManufacturers()).thenReturn(List.of());

        assertEquals("index", controller.home(model));
        verify(model).addAttribute(eq("featuredAppliances"), any());
    }

    @Test
    void appliancesCatalogUsesSearchKeyword() {
        when(applianceService.searchAppliances("vacuum")).thenReturn(List.of(new Appliance()));
        when(manufacturerService.getAllManufacturers()).thenReturn(List.of());

        assertEquals("appliance/appliances", controller.appliancesCatalog(0, "name", "asc", " vacuum ", null, null, model));
        verify(applianceService).searchAppliances("vacuum");
        verify(model).addAttribute(eq("keyword"), eq("vacuum"));
    }

    @Test
    void updateCardRejectsInvalidNumber() {
        var authentication = new TestingAuthenticationToken("john@example.com", "secret", "ROLE_CUSTOMER");
        var redirectAttributes = new RedirectAttributesModelMap();

        assertEquals("redirect:/profile", controller.updateCard(authentication, "123", redirectAttributes));
        assertEquals(Boolean.TRUE, redirectAttributes.getFlashAttributes().get("cardError"));
    }

    @Test
    void userProfileRedirectsToProfileView() {
        var authentication = new TestingAuthenticationToken("john@example.com", "secret", "ROLE_CUSTOMER");
        Client client = new Client();
        client.setId(1L);
        when(clientService.getClientByEmail("john@example.com")).thenReturn(Optional.of(client));
        when(orderService.getOrdersByClientId(1L)).thenReturn(List.of());

        assertEquals("profile/profile", controller.userProfile(model, authentication));
        verify(model).addAttribute(eq("client"), any(Client.class));
    }
}
