package com.example.service;

import com.example.dto.CustomerDto;
import com.example.dto.OrderDto;
import com.example.model.Customer;
import com.example.model.Order;
import com.example.model.OrderStatus;
import com.example.model.Product;
import com.example.exception.NotFoundException;
import com.example.repository.CustomerRepository;
import com.example.repository.OrderRepository;
import com.example.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository,
                        CustomerRepository customerRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
    }

    public OrderDto getById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found: " + id));
        return toDto(order);
    }

    @Transactional
    public OrderDto create(OrderDto dto) {
        Customer customer = customerRepository.findByEmail(dto.customer.email)
                .orElseGet(() -> customerRepository.save(toEntity(dto.customer)));

        List<Product> products = productRepository.findAllById(dto.productIds);
        if (products.size() != dto.productIds.size()) {
            throw new NotFoundException("Не все продукты найдены по id");
        }

        BigDecimal total = products.stream()
                .map(Product::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Order order = new Order();
        order.setCustomer(customer);
        order.setProducts(products);
        order.setShippingAddress(dto.shippingAddress);
        order.setOrderDate(OffsetDateTime.now());
        order.setTotalPrice(total);
        order.setOrderStatus(OrderStatus.NEW);

        return toDto(orderRepository.save(order));
    }

    private Customer toEntity(CustomerDto dto) {
        Customer c = new Customer();
        c.setFirstName(dto.firstName);
        c.setLastName(dto.lastName);
        c.setEmail(dto.email);
        c.setContactNumber(dto.contactNumber);
        return c;
    }

    private OrderDto toDto(Order order) {
        OrderDto dto = new OrderDto();
        dto.orderId = order.getOrderId();
        dto.shippingAddress = order.getShippingAddress();

        Customer c = order.getCustomer();
        CustomerDto cdto = new CustomerDto();
        cdto.customerId = c.getCustomerId();
        cdto.firstName = c.getFirstName();
        cdto.lastName = c.getLastName();
        cdto.email = c.getEmail();
        cdto.contactNumber = c.getContactNumber();
        dto.customer = cdto;

        dto.productIds = order.getProducts().stream().map(Product::getProductId).toList();
        return dto;
    }
}