package com.tp.customer;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/customers")
public class CustomerController {
    private final CommandGateway commands;
    private final QueryGateway queries;

    public CustomerController(CommandGateway commands, QueryGateway queries) {
        this.commands = commands;
        this.queries = queries;
    }

    @PostMapping
    public CompletableFuture<String> create(@RequestBody Customer c) {
        return commands.send(new Commands.CreateCustomer(UUID.randomUUID().toString(), c.getName(), c.getAddress(), c.getEmail(), c.getPhone()));
    }

    @PutMapping("/{id}")
    public CompletableFuture<Object> update(@PathVariable String id, @RequestBody Customer c) {
        return commands.send(new Commands.UpdateCustomer(id, c.getName(), c.getAddress(), c.getEmail(), c.getPhone()));
    }

    @GetMapping
    public CompletableFuture<List<Customer>> all() {
        return queries.query("all", "", ResponseTypes.multipleInstancesOf(Customer.class));
    }

    @GetMapping("/{id}")
    public CompletableFuture<Customer> byId(@PathVariable String id) {
        return queries.query("byId", id, ResponseTypes.instanceOf(Customer.class));
    }
}
