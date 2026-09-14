package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.exception.ProductNotFoundException;
import com.epam.rd.autocode.assessment.appliances.model.*;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplianceServiceImplTest {

    @Mock
    private ApplianceRepository applianceRepository;

    private ApplianceServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ApplianceServiceImpl(applianceRepository, new ModelMapper());
    }

    @Test
    void createApplianceSavesValidAppliance() {
        Appliance appliance = new Appliance(null, "Vacuum", Category.BIG, "V1", new Manufacturer(1L, "Brand"), PowerType.ACCUMULATOR, "Compact", "Nice", 500, BigDecimal.valueOf(99.99));
        when(applianceRepository.save(appliance)).thenReturn(appliance);

        assertSame(appliance, service.createAppliance(appliance));
    }

    @Test
    void searchAppliancesReturnsAllForBlankKeyword() {
        when(applianceRepository.findAll()).thenReturn(List.of(new Appliance()));

        assertEquals(1, service.searchAppliances(" ").size());
        verify(applianceRepository).findAll();
    }

    @Test
    void getAppliancesSortedByPriceDescending() {
        Appliance cheap = new Appliance();
        cheap.setPrice(BigDecimal.valueOf(10));
        Appliance expensive = new Appliance();
        expensive.setPrice(BigDecimal.valueOf(20));
        when(applianceRepository.findAll()).thenReturn(List.of(cheap, expensive));

        List<Appliance> sorted = service.getAppliancesSorted("price", "desc");

        assertEquals(BigDecimal.valueOf(20), sorted.get(0).getPrice());
    }

    @Test
    void updateApplianceUpdatesManufacturerAndPrice() {
        Appliance existing = new Appliance();
        existing.setId(1L);
        existing.setPrice(BigDecimal.valueOf(10));
        existing.setManufacturer(new Manufacturer(1L, "Old"));
        Appliance updates = new Appliance();
        updates.setPrice(BigDecimal.valueOf(15));
        updates.setManufacturer(new Manufacturer(2L, "New"));
        when(applianceRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(applianceRepository.save(any(Appliance.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Appliance updated = service.updateAppliance(1L, updates);

        assertEquals(BigDecimal.valueOf(15), updated.getPrice());
        assertEquals(2L, updated.getManufacturer().getId());
    }

    @Test
    void deleteApplianceRejectsMissingId() {
        when(applianceRepository.existsById(1L)).thenReturn(false);

        assertThrows(ProductNotFoundException.class, () -> service.deleteAppliance(1L));
    }
}
