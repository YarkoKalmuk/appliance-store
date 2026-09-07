package com.epam.rd.autocode.assessment.appliances.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Entity
@Table(name = "order_row")
@Getter
@Setter
public class OrderRow {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "appliance_id")
    private Appliance appliance;
    
    private BigDecimal amount;
    private Long number;
    
    public OrderRow() {}
    
    public OrderRow(Long id, Appliance appliance, BigDecimal amount, Long number) {
        this.id = id;
        this.appliance = appliance;
        this.amount = amount;
        this.number = number;
    }
}
