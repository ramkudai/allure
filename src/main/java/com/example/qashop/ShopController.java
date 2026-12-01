package com.example.qashop;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ShopController {

    private final List<Product> products = List.of(
            new Product(1, "Wireless Mouse", 4500, "Беспроводная мышь"),
            new Product(2, "Mechanical Keyboard", 12500, "Механическая клавиатура"),
            new Product(3, "USB-C Hub", 7800, "Компактный USB-C хаб")
    );

    @GetMapping("/products")
    public List<Product> getProducts() {
        return products;
    }

    @PostMapping("/orders")
    public Map<String, Object> createOrder(@RequestBody OrderRequest request) {
        if (request.customerName() == null || request.customerName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer name is required");
        }
        if (request.productIds() == null || request.productIds().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cart is empty");
        }

        boolean allProductsExist = request.productIds().stream()
                .allMatch(id -> products.stream().anyMatch(product -> product.id() == id));

        if (!allProductsExist) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown product");
        }

        return Map.of(
                "orderId", 1001,
                "customerName", request.customerName(),
                "status", "CREATED"
        );
    }
}
