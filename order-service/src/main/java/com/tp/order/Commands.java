package com.tp.order;

import java.util.List;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public class Commands {
    public record Line(String id, String productId, int quantity, double unitPrice, double discount) {}
    public record CreateOrder(@TargetAggregateIdentifier String id, String customerId, String orderDate,
                              String deliveryDate, String deliveryAddress, List<Line> lines) {}
    public record ChangeStatus(@TargetAggregateIdentifier String id, OrderStatus status) {}
}
