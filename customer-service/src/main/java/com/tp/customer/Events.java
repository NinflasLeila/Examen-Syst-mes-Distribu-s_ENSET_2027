package com.tp.customer;

public class Events {
    public record CustomerCreated(String id, String name, String address, String email, String phone) {}
    public record CustomerUpdated(String id, String name, String address, String email, String phone) {}
}
