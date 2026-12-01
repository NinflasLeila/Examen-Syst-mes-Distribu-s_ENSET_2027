package com.tp.inventory;

public class Events {
    public record CategoryCreated(String id, String name, String description) {}
    public record ProductCreated(String id, String name, double price, int quantity, ProductState state, String categoryId) {}
    public record ProductUpdated(String id, String name, double price, int quantity, ProductState state, String categoryId) {}
}
