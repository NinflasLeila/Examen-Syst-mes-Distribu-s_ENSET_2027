package com.tp.inventory;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

@RestController
public class InventoryController {
    private final CommandGateway commands;
    private final QueryGateway queries;

    public InventoryController(CommandGateway commands, QueryGateway queries) {
        this.commands = commands;
        this.queries = queries;
    }

    @PostMapping("/categories")
    public CompletableFuture<String> createCategory(@RequestBody Category c) {
        return commands.send(new Commands.CreateCategory(UUID.randomUUID().toString(), c.getName(), c.getDescription()));
    }

    @GetMapping("/categories")
    public CompletableFuture<List<Category>> categories() {
        return queries.query("categories", "", ResponseTypes.multipleInstancesOf(Category.class));
    }

    @PostMapping("/products")
    public CompletableFuture<String> createProduct(@RequestBody Product p) {
        return commands.send(new Commands.CreateProduct(UUID.randomUUID().toString(), p.getName(), p.getPrice(), p.getQuantity(), p.getState(), p.getCategoryId()));
    }

    @PutMapping("/products/{id}")
    public CompletableFuture<Object> updateProduct(@PathVariable String id, @RequestBody Product p) {
        return commands.send(new Commands.UpdateProduct(id, p.getName(), p.getPrice(), p.getQuantity(), p.getState(), p.getCategoryId()));
    }

    @GetMapping("/products")
    public CompletableFuture<List<Product>> products() {
        return queries.query("products", "", ResponseTypes.multipleInstancesOf(Product.class));
    }

    @GetMapping("/products/{id}")
    public CompletableFuture<Product> product(@PathVariable String id) {
        return queries.query("productById", id, ResponseTypes.instanceOf(Product.class));
    }
}
