package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.exception.ProductNotFoundException;
import com.epam.rd.autocode.assessment.appliances.model.*;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ApplianceServiceImplTest {

    private ApplianceRepository applianceRepository;

    private ApplianceServiceImpl service;
    private final Map<Long, Appliance> appliancesById = new HashMap<>();

    @BeforeEach
    void setUp() {
        applianceRepository = proxyApplianceRepository();
        service = new ApplianceServiceImpl(applianceRepository, new ModelMapper());
    }

    @Test
    void createApplianceSavesValidAppliance() {
        Appliance appliance = new Appliance(null, "Vacuum", Category.BIG, "V1", new Manufacturer(1L, "Brand"), PowerType.ACCUMULATOR, "Compact", "Nice", 500, BigDecimal.valueOf(99.99));
        assertSame(appliance, service.createAppliance(appliance));
    }

    @Test
    void searchAppliancesReturnsAllForBlankKeyword() {
        appliancesById.put(1L, new Appliance());

        assertEquals(1, service.searchAppliances(" ").size());
    }

    @Test
    void getAppliancesSortedByPriceDescending() {
        Appliance cheap = new Appliance();
        cheap.setPrice(BigDecimal.valueOf(10));
        Appliance expensive = new Appliance();
        expensive.setPrice(BigDecimal.valueOf(20));
        appliancesById.put(1L, cheap);
        appliancesById.put(2L, expensive);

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
        appliancesById.put(1L, existing);

        Appliance updated = service.updateAppliance(1L, updates);

        assertEquals(BigDecimal.valueOf(15), updated.getPrice());
        assertEquals(2L, updated.getManufacturer().getId());
    }

    @Test
    void deleteApplianceRejectsMissingId() {
        assertThrows(ProductNotFoundException.class, () -> service.deleteAppliance(1L));
    }

    private ApplianceRepository proxyApplianceRepository() {
        InvocationHandler handler = (proxy, method, args) -> {
            String name = method.getName();
            return switch (name) {
                case "save" -> {
                    Appliance appliance = (Appliance) args[0];
                    if (appliance.getId() == null) {
                        appliance.setId((long) (appliancesById.size() + 1));
                    }
                    appliancesById.put(appliance.getId(), appliance);
                    yield appliance;
                }
                case "findById" -> Optional.ofNullable(appliancesById.get(args[0]));
                case "findAll" -> List.copyOf(appliancesById.values());
                case "existsById" -> appliancesById.containsKey(args[0]);
                case "findByCategory" -> appliancesById.values().stream()
                        .filter(appliance -> appliance.getCategory() == args[0])
                        .toList();
                case "findByPowerType" -> appliancesById.values().stream()
                        .filter(appliance -> appliance.getPowerType() == args[0])
                        .toList();
                case "findByManufacturerId" -> appliancesById.values().stream()
                        .filter(appliance -> appliance.getManufacturer() != null && Objects.equals(appliance.getManufacturer().getId(), args[0]))
                        .toList();
                case "findByPriceRange" -> appliancesById.values().stream()
                        .filter(appliance -> appliance.getPrice() != null
                                && appliance.getPrice().compareTo((BigDecimal) args[0]) >= 0
                                && appliance.getPrice().compareTo((BigDecimal) args[1]) <= 0)
                        .toList();
                case "findByMinimumPower" -> appliancesById.values().stream()
                        .filter(appliance -> appliance.getPower() != null && appliance.getPower() >= (Integer) args[0])
                        .toList();
                case "searchByKeyword" -> appliancesById.values().stream()
                        .filter(appliance -> appliance.getName() != null && appliance.getName().toLowerCase().contains(((String) args[0]).toLowerCase()))
                        .toList();
                case "deleteById" -> {
                    appliancesById.remove(args[0]);
                    yield null;
                }
                default -> throw new UnsupportedOperationException("Unsupported method: " + name);
            };
        };
        return (ApplianceRepository) Proxy.newProxyInstance(
                ApplianceRepository.class.getClassLoader(),
                new Class<?>[]{ApplianceRepository.class},
                handler
        );
    }
}
