package com.manage.service;

import com.manage.model.*;
import com.manage.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Transactional
    public String placeCompleteOrder(Integer userId, Integer productId, Integer quantity) {
        // 1. Validate User
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found!"));

        // 2. Validate Product & Stock
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found!"));

        if (product.getStock_quantity() < quantity) {
            throw new RuntimeException("Insufficient stock for: " + product.getName());
        }

        // 3. Create the Order Header
        Order order = new Order();
        order.setUser(user);
        order.setStatus("PLACED");
        order.setPayment_status("PENDING");
        order.setOrder_date(LocalDateTime.now());
        order.setTotal_amount(product.getPrice() * quantity);
        orderRepository.save(order);

        // 4. Create the Order Item (The Bridge)
        OrderItem item = new OrderItem();
        item.setOrder(order);
        item.setProduct(product);
        item.setQuantity(quantity);
        orderItemRepository.save(item);

        // 5. Update Inventory (Subtract Stock)
        product.setStock_quantity(product.getStock_quantity() - quantity);
        productRepository.save(product);

        return "Order " + order.getOrder_id() + " placed successfully for " + user.getUsername();
    }
}