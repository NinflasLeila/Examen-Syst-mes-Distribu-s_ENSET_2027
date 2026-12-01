package com.tp.inventory;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class CategoryAggregate {
    @AggregateIdentifier
    private String id;

    protected CategoryAggregate() {}

    @CommandHandler
    public CategoryAggregate(Commands.CreateCategory c) {
        AggregateLifecycle.apply(new Events.CategoryCreated(c.id(), c.name(), c.description()));
    }

    @EventSourcingHandler
    public void on(Events.CategoryCreated e) { this.id = e.id(); }
}
