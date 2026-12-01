package com.tp.customer;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

// Côté COMMAND : l'état est reconstruit à partir des événements (Event Sourcing)
@Aggregate
public class CustomerAggregate {
    @AggregateIdentifier
    private String id;

    protected CustomerAggregate() {}

    @CommandHandler
    public CustomerAggregate(Commands.CreateCustomer c) {
        AggregateLifecycle.apply(new Events.CustomerCreated(c.id(), c.name(), c.address(), c.email(), c.phone()));
    }

    @CommandHandler
    public void handle(Commands.UpdateCustomer c) {
        AggregateLifecycle.apply(new Events.CustomerUpdated(c.id(), c.name(), c.address(), c.email(), c.phone()));
    }

    @EventSourcingHandler
    public void on(Events.CustomerCreated e) { this.id = e.id(); }
}
