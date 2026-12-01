package com.tp.inventory;

import java.util.List;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

@Component
public class InventoryProjection {
    private final CategoryRepository categories;
    private final ProductRepository products;

    public InventoryProjection(CategoryRepository categories, ProductRepository products) {
        this.categories = categories;
        this.products = products;
    }

    @EventHandler
    public void on(Events.CategoryCreated e) { categories.save(new Category(e.id(), e.name(), e.description())); }

    @EventHandler
    public void on(Events.ProductCreated e) {
        products.save(new Product(e.id(), e.name(), e.price(), e.quantity(), e.state(), e.categoryId()));
    }

    @EventHandler
    public void on(Events.ProductUpdated e) {
        products.save(new Product(e.id(), e.name(), e.price(), e.quantity(), e.state(), e.categoryId()));
    }

    @QueryHandler(queryName = "categories")
    public List<Category> categories(String ignored) { return categories.findAll(); }

    @QueryHandler(queryName = "products")
    public List<Product> products(String ignored) { return products.findAll(); }

    @QueryHandler(queryName = "productById")
    public Product productById(String id) { return products.findById(id).orElseThrow(); }
}
