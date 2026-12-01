package com.tp.customer;

import java.util.List;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

@Component
public class CustomerProjection {
    private final CustomerRepository repo;

    public CustomerProjection(CustomerRepository repo) { this.repo = repo; }

    @EventHandler
    public void on(Events.CustomerCreated e) {
        repo.save(new Customer(e.id(), e.name(), e.address(), e.email(), e.phone()));
    }

    @EventHandler
    public void on(Events.CustomerUpdated e) {
        repo.save(new Customer(e.id(), e.name(), e.address(), e.email(), e.phone()));
    }

    @QueryHandler(queryName = "all")
    public List<Customer> all(String ignored) { return repo.findAll(); }

    @QueryHandler(queryName = "byId")
    public Customer byId(String id) { return repo.findById(id).orElseThrow(); }
}
