package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ManufacturerServiceImpl implements ManufacturerService {
    
    private final ManufacturerRepository manufacturerRepository;
    
    public ManufacturerServiceImpl(ManufacturerRepository manufacturerRepository) {
        this.manufacturerRepository = manufacturerRepository;
    }
    
    @Override
    public Manufacturer createManufacturer(Manufacturer manufacturer) {
        return manufacturerRepository.save(manufacturer);
    }
    
    @Override
    public Optional<Manufacturer> getManufacturerById(Long id) {
        return manufacturerRepository.findById(id);
    }
    
    @Override
    public List<Manufacturer> getAllManufacturers() {
        return manufacturerRepository.findAll();
    }
    
    @Override
    public Optional<Manufacturer> getManufacturerByName(String name) {
        return manufacturerRepository.findByName(name);
    }
    
    @Override
    public Manufacturer updateManufacturer(Long id, Manufacturer manufacturerUpdates) {
        return manufacturerRepository.findById(id)
                .map(manufacturer -> {
                    if (manufacturerUpdates.getName() != null) {
                        manufacturer.setName(manufacturerUpdates.getName());
                    }
                    return manufacturerRepository.save(manufacturer);
                })
                .orElseThrow(() -> new RuntimeException("Manufacturer not found with id: " + id));
    }
    
    @Override
    public void deleteManufacturer(Long id) {
        manufacturerRepository.deleteById(id);
    }
}
