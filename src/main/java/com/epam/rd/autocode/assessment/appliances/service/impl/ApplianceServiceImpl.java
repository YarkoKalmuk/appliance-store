package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class ApplianceServiceImpl implements ApplianceService {
    
    private final ApplianceRepository applianceRepository;
    
    public ApplianceServiceImpl(ApplianceRepository applianceRepository) {
        this.applianceRepository = applianceRepository;
    }
    
    @Override
    public Appliance createAppliance(Appliance appliance) {
        return applianceRepository.save(appliance);
    }
    
    @Override
    public Optional<Appliance> getApplianceById(Long id) {
        return applianceRepository.findById(id);
    }
    
    @Override
    public List<Appliance> getAllAppliances() {
        return applianceRepository.findAll();
    }
    
    @Override
    public List<Appliance> getAppliancesByCategory(Category category) {
        return applianceRepository.findByCategory(category);
    }
    
    @Override
    public List<Appliance> getAppliancesByPowerType(PowerType powerType) {
        return applianceRepository.findByPowerType(powerType);
    }
    
    @Override
    public List<Appliance> getAppliancesByManufacturer(Long manufacturerId) {
        return applianceRepository.findByManufacturerId(manufacturerId);
    }
    
    @Override
    public List<Appliance> getAppliancesByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return applianceRepository.findByPriceRange(minPrice, maxPrice);
    }
    
    @Override
    public List<Appliance> getAppliancesByMinimumPower(Integer power) {
        return applianceRepository.findByMinimumPower(power);
    }
    
    @Override
    public List<Appliance> searchAppliances(String keyword) {
        return applianceRepository.searchByKeyword(keyword);
    }
    
    @Override
    public Appliance updateAppliance(Long id, Appliance applianceUpdates) {
        return applianceRepository.findById(id)
                .map(appliance -> {
                    if (applianceUpdates.getName() != null) {
                        appliance.setName(applianceUpdates.getName());
                    }
                    if (applianceUpdates.getPrice() != null) {
                        appliance.setPrice(applianceUpdates.getPrice());
                    }
                    if (applianceUpdates.getCategory() != null) {
                        appliance.setCategory(applianceUpdates.getCategory());
                    }
                    if (applianceUpdates.getPowerType() != null) {
                        appliance.setPowerType(applianceUpdates.getPowerType());
                    }
                    if (applianceUpdates.getDescription() != null) {
                        appliance.setDescription(applianceUpdates.getDescription());
                    }
                    return applianceRepository.save(appliance);
                })
                .orElseThrow(() -> new RuntimeException("Appliance not found with id: " + id));
    }
    
    @Override
    public void deleteAppliance(Long id) {
        applianceRepository.deleteById(id);
    }
}
