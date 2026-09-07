package com.epam.rd.autocode.assessment.appliances.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Entity
@Table(name = "appliance")
@Getter
@Setter
public class Appliance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    
    @Enumerated(EnumType.STRING)
    private Category category;
    
    private String model;
    
    @ManyToOne
    @JoinColumn(name = "manufacturer_id")
    private Manufacturer manufacturer;
    
    @Enumerated(EnumType.STRING)
    private PowerType powerType;
    
    private String characteristic;
    private String description;
    private Integer power;
    private BigDecimal price;
    
    public Appliance() {}
    
    public Appliance(Long id, String name, Category category, String model, Manufacturer manufacturer, 
                     PowerType powerType, String characteristic, String description, Integer power, BigDecimal price) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.model = model;
        this.manufacturer = manufacturer;
        this.powerType = powerType;
        this.characteristic = characteristic;
        this.description = description;
        this.power = power;
        this.price = price;
    }
}
