package com.casestudy.controllers;

import com.casestudy.domain.OrderStatus;
import com.casestudy.domain.PaymentMethod;
import com.casestudy.modals.*;
import com.casestudy.repository.AddressRepository;
import com.casestudy.repository.CartItemRepository;
import com.casestudy.response.ApiResponse;
import com.casestudy.response.PaymentLinkResponse;
import com.casestudy.services.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;
    private final AddressRepository addressRepository;
    private final CartService cartService;
    private final CartItemRepository cartItemRepository;
    private final SellerService sellerService;
    private final SellerReportService sellerReportService;
    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<?> createOrderHandler(
            @RequestBody Address shippingAddress,
            @RequestParam PaymentMethod paymentMethod,
            @RequestHeader("Authorization") String jwt) throws Exception {

        User user = userService.findUserByJwtToken(jwt);
        Cart cart = cartService.findUserCart(user);

        if (cart.getCartItems().isEmpty()) {
            return ResponseEntity.badRequest().body("Cart is empty");
        }

        Set<Order> orders = orderService.createOrders(user, shippingAddress, cart);


        if (paymentMethod == PaymentMethod.COD) {
            PaymentOrder paymentOrder = paymentService.createPaymentOrder(user, orders, PaymentMethod.COD);
            ApiResponse apiResponse = new ApiResponse();
            apiResponse.setMessage("Order placed successfully with COD");
            return ResponseEntity.ok(apiResponse);
        }

        if(paymentMethod == PaymentMethod.STRIPE){
            PaymentOrder paymentOrder =
                    paymentService.createPaymentOrder(user, orders, PaymentMethod.STRIPE);

            PaymentLinkResponse response = new PaymentLinkResponse();
//            response.setPayment_link_url(paymentOrder.);
            response.setPayment_link_id(paymentOrder.getPaymentLinkId());
            return ResponseEntity.ok(response);
        }

        throw new IllegalArgumentException("Unsupported payment method");
    }

    @PutMapping("/{orderId}/status")
    public ResponseEntity<Order> updateOrderStatusHandler(
            @PathVariable Long orderId,
            @RequestParam OrderStatus orderStatus,
            @RequestHeader("Authorization") String jwt) throws Exception {

        // Chỉ admin hoặc seller mới được quyền này (nên bổ sung logic check quyền)
        Order order = orderService.updateOrderStatus(orderId, orderStatus);
        return ResponseEntity.ok(order);
    }

    @GetMapping("/user")
    public ResponseEntity<List<Order>> userOrdersHistoryHandler(
            @RequestHeader("Authorization") String jwt) throws Exception {

        User user = userService.findUserByJwtToken(jwt);
        List<Order> orders = orderService.userOrdersHistory(user.getId());

        return new ResponseEntity<>(orders, HttpStatus.ACCEPTED);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<Order> getOrderByIdHandler(
            @PathVariable Long orderId,
            @RequestHeader("Authorization") String jwt) throws Exception {

        User user = userService.findUserByJwtToken(jwt);
        Order order = orderService.findOrderById(orderId);

        return new ResponseEntity<>(order, HttpStatus.ACCEPTED);
    }

    @GetMapping("/item/{orderItemId}")
    public ResponseEntity<OrderItem> getOrderItemByIdHandler(
            @PathVariable Long orderItemId,
            @RequestHeader("Authorization") String jwt) throws Exception {

        User user = userService.findUserByJwtToken(jwt);
        OrderItem orderItem = orderService.getOrderItemById(orderItemId);

        return new ResponseEntity<>(orderItem, HttpStatus.ACCEPTED);
    }

    @PutMapping("/{orderId}/cancel")
    public ResponseEntity<Order> cancelOrderHandler(
            @PathVariable Long orderId,
            @RequestHeader("Authorization") String jwt) throws Exception {

        User user = userService.findUserByJwtToken(jwt);
        Order order = orderService.cancelOrder(orderId, user);

        Seller seller = sellerService.getSellerById(order.getSellerId());
        SellerReport report = sellerReportService.getSellerReport(seller);

        report.setCanceledOrders(report.getCanceledOrders() + 1);
        report.setTotalRefunds((long) (report.getTotalRefunds() + order.getTotalSellingPrice()));
        sellerReportService.updateSellerReport(report);

        return ResponseEntity.ok(order);
    }
}
