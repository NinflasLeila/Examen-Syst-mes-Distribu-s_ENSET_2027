package com.tp.customer;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public class Commands {
    public record CreateCustomer(@TargetAggregateIdentifier String id, String name, String address, String email, String phone) {}
    public record UpdateCustomer(@TargetAggregateIdentifier String id, String name, String address, String email, String phone) {}
}
