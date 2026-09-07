package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/appliances")
public class ApplianceController {

    private final ApplianceService applianceService;

    public ApplianceController(ApplianceService applianceService) {
        this.applianceService = applianceService;
    }

    @PostMapping
    public ResponseEntity<Appliance> createAppliance(@RequestBody Appliance appliance) {
        Appliance created = applianceService.createAppliance(appliance);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Appliance> getApplianceById(@PathVariable Long id) {
        return applianceService.getApplianceById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<Appliance>> getAllAppliances() {
        return ResponseEntity.ok(applianceService.getAllAppliances());
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<Appliance>> getByCategory(@PathVariable Category category) {
        return ResponseEntity.ok(applianceService.getAppliancesByCategory(category));
    }

    @GetMapping("/power/{powerType}")
    public ResponseEntity<List<Appliance>> getByPowerType(@PathVariable PowerType powerType) {
        return ResponseEntity.ok(applianceService.getAppliancesByPowerType(powerType));
    }

    @GetMapping("/manufacturer/{manufacturerId}")
    public ResponseEntity<List<Appliance>> getByManufacturer(@PathVariable Long manufacturerId) {
        return ResponseEntity.ok(applianceService.getAppliancesByManufacturer(manufacturerId));
    }

    @GetMapping("/price")
    public ResponseEntity<List<Appliance>> getByPriceRange(
            @RequestParam BigDecimal minPrice,
            @RequestParam BigDecimal maxPrice) {
        return ResponseEntity.ok(applianceService.getAppliancesByPriceRange(minPrice, maxPrice));
    }

    @GetMapping("/power")
    public ResponseEntity<List<Appliance>> getByMinimumPower(@RequestParam Integer power) {
        return ResponseEntity.ok(applianceService.getAppliancesByMinimumPower(power));
    }

    @GetMapping("/search")
    public ResponseEntity<List<Appliance>> search(@RequestParam String keyword) {
        return ResponseEntity.ok(applianceService.searchAppliances(keyword));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Appliance> updateAppliance(@PathVariable Long id, @RequestBody Appliance applianceUpdates) {
        Appliance updated = applianceService.updateAppliance(id, applianceUpdates);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAppliance(@PathVariable Long id) {
        applianceService.deleteAppliance(id);
        return ResponseEntity.noContent().build();
    }
}