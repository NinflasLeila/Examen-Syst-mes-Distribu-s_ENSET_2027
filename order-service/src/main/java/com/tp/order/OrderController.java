package com.tp.order;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
public class OrderController {
    public record OrderRequest(String customerId, String orderDate, String deliveryDate,
                               String deliveryAddress, List<Commands.Line> lines) {}

    private final CommandGateway commands;
    private final QueryGateway queries;

    public OrderController(CommandGateway commands, QueryGateway queries) {
        this.commands = commands;
        this.queries = queries;
    }

    @PostMapping
    public CompletableFuture<String> create(@RequestBody OrderRequest r) {
        return commands.send(new Commands.CreateOrder(UUID.randomUUID().toString(), r.customerId(),
                r.orderDate(), r.deliveryDate(), r.deliveryAddress(), r.lines()));
    }

    @PutMapping("/{id}/status")
    public CompletableFuture<Object> status(@PathVariable String id, @RequestParam OrderStatus status) {
        return commands.send(new Commands.ChangeStatus(id, status));
    }

    @GetMapping
    public CompletableFuture<List<OrderEntity>> all() {
        return queries.query("orders", "", ResponseTypes.multipleInstancesOf(OrderEntity.class));
    }

    @GetMapping("/{id}")
    public CompletableFuture<OrderEntity> byId(@PathVariable String id) {
        return queries.query("orderById", id, ResponseTypes.instanceOf(OrderEntity.class));
    }
}
