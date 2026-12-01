package com.tp.inventory;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class ProductAggregate {
    @AggregateIdentifier
    private String id;

    protected ProductAggregate() {}

    @CommandHandler
    public ProductAggregate(Commands.CreateProduct c) {
        AggregateLifecycle.apply(new Events.ProductCreated(c.id(), c.name(), c.price(), c.quantity(), c.state(), c.categoryId()));
    }

    @CommandHandler
    public void handle(Commands.UpdateProduct c) {
        AggregateLifecycle.apply(new Events.ProductUpdated(c.id(), c.name(), c.price(), c.quantity(), c.state(), c.categoryId()));
    }

    @EventSourcingHandler
    public void on(Events.ProductCreated e) { this.id = e.id(); }
}
