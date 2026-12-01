package com.tp.order;

import jakarta.persistence.*;
import java.util.List;
import lombok.Data;

@Entity
@Table(name = "orders")
@Data
public class OrderEntity {
    @Id
    private String id;
    private String customerId;
    private String orderDate;
    private String deliveryDate;
    private String deliveryAddress;
    @Enumerated(EnumType.STRING)
    private OrderStatus status;
    private double total;
    @ElementCollection(fetch = FetchType.EAGER)
    private List<OrderLine> lines;
}
