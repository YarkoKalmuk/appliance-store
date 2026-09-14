package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.model.Orders;

public interface CheckoutService {
    Orders placeOrder(String customerEmail);
}
