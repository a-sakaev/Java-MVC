package com.example.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

    @Entity
    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    @Setter
    @Table(name = "orders")
    public class Order {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "order_id")
        private Long orderId;

        @ManyToOne(optional = false, fetch = FetchType.LAZY)
        @JoinColumn(name = "customer_id", nullable = false)
        private Customer customer;

        @ManyToMany
        @JoinTable(
                name = "order_products",
                joinColumns = @JoinColumn(name = "order_id"),
                inverseJoinColumns = @JoinColumn(name = "product_id")
        )
        private List<Product> products = new ArrayList<>();

        @Column(nullable = false)
        private OffsetDateTime orderDate;

        @Column(nullable = false)
        private String shippingAddress;

        @Column(nullable = false, precision = 19, scale = 2)
        private BigDecimal totalPrice;

        @Enumerated(EnumType.STRING)
        @Column(nullable = false)
        private OrderStatus orderStatus;

}
