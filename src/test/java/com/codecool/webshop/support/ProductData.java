package com.codecool.webshop.support;

import java.math.BigDecimal;
import java.util.List;

public final class ProductData {
    public static final String BACKPACK = "Sauce Labs Backpack";
    public static final String BIKE_LIGHT = "Sauce Labs Bike Light";
    public static final String BACKPACK_PATH = "/inventory-item.html?id=4";

    // Reference baseline observed with standard_user on November 18, 2026.
    // Image prefixes deliberately exclude the build-specific asset hash.
    public static final List<Product> PRODUCTS = List.of(
            new Product(BACKPACK,
                    "carry.allTheThings() with the sleek, streamlined Sly Pack that melds uncompromising style with unequaled laptop and tablet protection.",
                    new BigDecimal("29.99"), "sauce-backpack-1200x1500-"),
            new Product(BIKE_LIGHT,
                    "A red light isn't the desired state in testing but it sure helps when riding your bike at night. Water-resistant with 3 lighting modes, 1 AAA battery included.",
                    new BigDecimal("9.99"), "bike-light-1200x1500-"),
            new Product("Sauce Labs Bolt T-Shirt",
                    "Get your testing superhero on with the Sauce Labs bolt T-shirt. From American Apparel, 100% ringspun combed cotton, heather gray with red bolt.",
                    new BigDecimal("15.99"), "bolt-shirt-1200x1500-"),
            new Product("Sauce Labs Fleece Jacket",
                    "It's not every day that you come across a midweight quarter-zip fleece jacket capable of handling everything from a relaxing day outdoors to a busy day at the office.",
                    new BigDecimal("49.99"), "sauce-pullover-1200x1500-"),
            new Product("Sauce Labs Onesie",
                    "Rib snap infant onesie for the junior automation engineer in development. Reinforced 3-snap bottom closure, two-needle hemmed sleeved and bottom won't unravel.",
                    new BigDecimal("7.99"), "red-onesie-1200x1500-"),
            new Product("Test.allTheThings() T-Shirt (Red)",
                    "This classic Sauce Labs t-shirt is perfect to wear when cozying up to your keyboard to automate a few tests. Super-soft and comfy ringspun combed cotton.",
                    new BigDecimal("15.99"), "red-tatt-1200x1500-")
    );

    private ProductData() {
    }

    public static List<String> names() {
        return PRODUCTS.stream().map(Product::name).toList();
    }

    public static Product product(String name) {
        return PRODUCTS.stream().filter(product -> product.name().equals(name)).findFirst().orElseThrow();
    }

    public record Product(String name, String description, BigDecimal price, String imagePrefix) {
    }
}
