package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDTO;
import com.epam.rd.autocode.assessment.appliances.exception.ProductNotFoundException;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class ApplianceServiceImpl implements ApplianceService {
    
    private final ApplianceRepository applianceRepository;
    private final ModelMapper modelMapper;
    
    public ApplianceServiceImpl(ApplianceRepository applianceRepository, ModelMapper modelMapper) {
        this.applianceRepository = applianceRepository;
        this.modelMapper = modelMapper;
    }
    
    @Override
    public Appliance createAppliance(Appliance appliance) {
        validateAppliance(appliance);
        log.info("Creating appliance name='{}'", appliance.getName());
        return applianceRepository.save(appliance);
    }
    
    @Override
    public Optional<Appliance> getApplianceById(Long id) {
        return applianceRepository.findById(id);
    }
    
    @Override
    public List<Appliance> getAllAppliances() {
        log.debug("Loading all appliances");
        return applianceRepository.findAll();
    }
    
    @Override
    public List<Appliance> getAppliancesByPage(int offset, int limit) {
        if (offset < 0 || limit <= 0) {
            throw new IllegalArgumentException("Offset must be >= 0 and limit must be > 0");
        }
        log.debug("Loading appliances page offset={} limit={}", offset, limit);
        return applianceRepository.findAll().stream()
                .skip(offset)
                .limit(limit)
                .toList();
    }
    
    @Override
    public List<Appliance> getAppliancesSorted(String sortBy, String direction) {
        if (sortBy == null || sortBy.trim().isEmpty()) {
            throw new IllegalArgumentException("Sort field cannot be empty");
        }
        if (direction == null || direction.trim().isEmpty()) {
            direction = "ASC";
        }
        
        List<Appliance> appliances = applianceRepository.findAll();
        boolean ascending = "ASC".equalsIgnoreCase(direction);
        log.debug("Sorting appliances by '{}' direction='{}'", sortBy, direction);
        
        return appliances.stream()
                .sorted((a1, a2) -> {
                    int comparison = 0;
                    switch (sortBy.toLowerCase()) {
                        case "name" -> comparison = a1.getName().compareTo(a2.getName());
                        case "price" -> comparison = a1.getPrice().compareTo(a2.getPrice());
                        case "power" -> comparison = Integer.compare(a1.getPower(), a2.getPower());
                        default -> throw new IllegalArgumentException("Invalid sort field: " + sortBy);
                    }
                    return ascending ? comparison : -comparison;
                })
                .toList();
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
        if (keyword == null || keyword.trim().isEmpty()) {
            log.debug("Blank appliance search keyword, returning all appliances");
            return applianceRepository.findAll();
        }
        log.debug("Searching appliances by keyword='{}'", keyword.trim());
        return applianceRepository.searchByKeyword(keyword.trim());
    }

    @Override
    public List<Appliance> searchAppliancesWithPagination(String keyword, int offset, int limit) {
        if (offset < 0 || limit <= 0) {
            throw new IllegalArgumentException("Offset must be >= 0 and limit must be > 0");
        }
        String normalizedKeyword = keyword == null ? "" : keyword.trim();
        List<Appliance> results = normalizedKeyword.isEmpty()
                ? applianceRepository.findAll()
                : applianceRepository.searchByKeyword(normalizedKeyword);
        return results.stream()
                .skip(offset)
                .limit(limit)
                .toList();
    }
    
    @Override
    public Appliance updateAppliance(Long id, Appliance applianceUpdates) {
        Appliance appliance = applianceRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        log.info("Updating appliance id={}", id);
        if (applianceUpdates.getName() != null) {
            appliance.setName(applianceUpdates.getName());
        }
        if (applianceUpdates.getModel() != null) {
            appliance.setModel(applianceUpdates.getModel());
        }
        if (applianceUpdates.getManufacturer() != null && applianceUpdates.getManufacturer().getId() != null) {
            appliance.setManufacturer(applianceUpdates.getManufacturer());
        }
        if (applianceUpdates.getPrice() != null) {
            if (applianceUpdates.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Price must be greater than zero");
            }
            appliance.setPrice(applianceUpdates.getPrice());
        }
        if (applianceUpdates.getCategory() != null) {
            appliance.setCategory(applianceUpdates.getCategory());
        }
        if (applianceUpdates.getPowerType() != null) {
            appliance.setPowerType(applianceUpdates.getPowerType());
        }
        if (applianceUpdates.getCharacteristic() != null) {
            appliance.setCharacteristic(applianceUpdates.getCharacteristic());
        }
        if (applianceUpdates.getDescription() != null) {
            appliance.setDescription(applianceUpdates.getDescription());
        }
        if (applianceUpdates.getPower() != null) {
            appliance.setPower(applianceUpdates.getPower());
        }
        return applianceRepository.save(appliance);
    }
    
    @Override
    public void deleteAppliance(Long id) {
        if (!applianceRepository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        log.info("Deleting appliance id={}", id);
        applianceRepository.deleteById(id);
    }
    
    private void validateAppliance(Appliance appliance) {
        if (appliance == null) {
            throw new IllegalArgumentException("Appliance cannot be null");
        }
        if (appliance.getName() == null || appliance.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Appliance name cannot be empty");
        }
        if (appliance.getPrice() == null || appliance.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Appliance price must be greater than zero");
        }
    }
}
