package com.casestudy.services;

import com.casestudy.domain.OrderStatus;
import com.casestudy.modals.*;

import java.util.List;
import java.util.Set;

public interface OrderService {

    Set<Order> createOrders(User user, Address shippingAddress, Cart cart);

    Order findOrderById(Long orderId) throws Exception;

    List<Order> userOrdersHistory(Long userId);

    List<Order> sellerOrders(Long sellerId);

    Order updateOrderStatus(Long orderId, OrderStatus orderStatus) throws Exception;

    Order cancelOrder(Long orderId, User user) throws Exception;

    OrderItem getOrderItemById(Long id) throws Exception;
}
