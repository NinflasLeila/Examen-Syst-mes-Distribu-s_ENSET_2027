package com.tp.order;

import java.util.List;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class OrderProjection {
    private final OrderRepository repo;
    private final KafkaTemplate<String, String> kafka;

    public OrderProjection(OrderRepository repo, KafkaTemplate<String, String> kafka) {
        this.repo = repo;
        this.kafka = kafka;
    }

    @EventHandler
    public void on(Events.OrderCreated e) {
        OrderEntity o = new OrderEntity();
        o.setId(e.id());
        o.setCustomerId(e.customerId());
        o.setOrderDate(e.orderDate());
        o.setDeliveryDate(e.deliveryDate());
        o.setDeliveryAddress(e.deliveryAddress());
        o.setStatus(OrderStatus.CREE);
        o.setLines(e.lines().stream()
                .map(l -> new OrderLine(l.id(), l.productId(), l.quantity(), l.unitPrice(), l.discount()))
                .toList());
        double total = e.lines().stream()
                .mapToDouble(l -> l.quantity() * l.unitPrice() * (1 - l.discount() / 100)).sum();
        o.setTotal(total);
        repo.save(o);
        // Publie le montant de la commande dans Kafka pour le service d'analytics
        kafka.send("orders", e.id(), String.valueOf(total));
    }

    @EventHandler
    public void on(Events.OrderStatusChanged e) {
        repo.findById(e.id()).ifPresent(o -> { o.setStatus(e.status()); repo.save(o); });
    }

    @QueryHandler(queryName = "orders")
    public List<OrderEntity> orders(String ignored) { return repo.findAll(); }

    @QueryHandler(queryName = "orderById")
    public OrderEntity orderById(String id) { return repo.findById(id).orElseThrow(); }
}
