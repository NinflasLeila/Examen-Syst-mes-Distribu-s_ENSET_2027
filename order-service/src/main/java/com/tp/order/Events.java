package com.tp.order;

import java.util.List;

public class Events {
    public record OrderCreated(String id, String customerId, String orderDate, String deliveryDate,
                               String deliveryAddress, List<Commands.Line> lines) {}
    public record OrderStatusChanged(String id, OrderStatus status) {}
}
