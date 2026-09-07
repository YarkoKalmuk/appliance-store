package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import java.util.List;
import java.util.Optional;

public interface ManufacturerService {

    Manufacturer createManufacturer(Manufacturer manufacturer);

    Optional<Manufacturer> getManufacturerById(Long id);

    List<Manufacturer> getAllManufacturers();

    Optional<Manufacturer> getManufacturerByName(String name);

    Manufacturer updateManufacturer(Long id, Manufacturer manufacturerUpdates);

    void deleteManufacturer(Long id);
}
