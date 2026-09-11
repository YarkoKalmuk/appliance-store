package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ApplianceService {

    Appliance createAppliance(Appliance appliance);

    Optional<Appliance> getApplianceById(Long id);

    List<Appliance> getAllAppliances();
    
    List<Appliance> getAppliancesByPage(int offset, int limit);
    
    List<Appliance> getAppliancesSorted(String sortBy, String direction);

    List<Appliance> getAppliancesByCategory(Category category);

    List<Appliance> getAppliancesByPowerType(PowerType powerType);

    List<Appliance> getAppliancesByManufacturer(Long manufacturerId);

    List<Appliance> getAppliancesByPriceRange(BigDecimal minPrice, BigDecimal maxPrice);

    List<Appliance> getAppliancesByMinimumPower(Integer power);

    List<Appliance> searchAppliances(String keyword);
    
    List<Appliance> searchAppliancesWithPagination(String keyword, int offset, int limit);

    Appliance updateAppliance(Long id, Appliance applianceUpdates);

    void deleteAppliance(Long id);
}
