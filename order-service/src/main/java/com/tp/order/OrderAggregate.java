package com.tp.order;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class OrderAggregate {
    @AggregateIdentifier
    private String id;
    private OrderStatus status;

    protected OrderAggregate() {}

    @CommandHandler
    public OrderAggregate(Commands.CreateOrder c) {
        AggregateLifecycle.apply(new Events.OrderCreated(c.id(), c.customerId(), c.orderDate(),
                c.deliveryDate(), c.deliveryAddress(), c.lines()));
    }

    @CommandHandler
    public void handle(Commands.ChangeStatus c) {
        AggregateLifecycle.apply(new Events.OrderStatusChanged(c.id(), c.status()));
    }

    @EventSourcingHandler
    public void on(Events.OrderCreated e) { this.id = e.id(); this.status = OrderStatus.CREE; }

    @EventSourcingHandler
    public void on(Events.OrderStatusChanged e) { this.status = e.status(); }
}
