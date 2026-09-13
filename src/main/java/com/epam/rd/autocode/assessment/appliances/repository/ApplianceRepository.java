package com.epam.rd.autocode.assessment.appliances.repository;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ApplianceRepository extends JpaRepository<Appliance, Long> {

    Optional<Appliance> findByName(String name);
    List<Appliance> findByCategory(Category category);
    List<Appliance> findByPowerType(PowerType powerType);
    List<Appliance> findByManufacturerId(Long manufacturerId);

    @Query("SELECT a FROM Appliance a WHERE a.price >= :minPrice AND a.price <= :maxPrice ORDER BY a.price ASC")
    List<Appliance> findByPriceRange(@Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice);

    @Query("SELECT a FROM Appliance a WHERE a.power >= :power ORDER BY a.power DESC")
    List<Appliance> findByMinimumPower(@Param("power") Integer power);

    @Query("SELECT a FROM Appliance a WHERE (:keyword IS NULL OR :keyword = '') OR LOWER(a.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(a.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Appliance> searchByKeyword(@Param("keyword") String keyword);
}
