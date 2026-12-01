package com.tp.inventory;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public class Commands {
    public record CreateCategory(@TargetAggregateIdentifier String id, String name, String description) {}
    public record CreateProduct(@TargetAggregateIdentifier String id, String name, double price, int quantity, ProductState state, String categoryId) {}
    public record UpdateProduct(@TargetAggregateIdentifier String id, String name, double price, int quantity, ProductState state, String categoryId) {}
}
