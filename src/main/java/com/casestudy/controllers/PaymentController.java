package com.casestudy.controllers;

import com.casestudy.domain.PaymentMethod;
import com.casestudy.modals.Order;
import com.casestudy.modals.PaymentOrder;
import com.casestudy.modals.User;
import com.casestudy.services.PaymentService;
import com.casestudy.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/payments")
public class PaymentController {
    private final PaymentService paymentService;
    private final UserService userService;

    @PostMapping()
    public ResponseEntity<PaymentOrder> createPaymentOrder(
            @RequestHeader("Authorization") String jwt,
            @RequestParam PaymentMethod method,
            @RequestBody Set<Order> orders) throws Exception {

        User user = userService.findUserByJwtToken(jwt);

        PaymentOrder paymentOrder = paymentService.createPaymentOrder(user, orders, method);

        return ResponseEntity.ok(paymentOrder);
    }

    @PostMapping("/stripe/success")
    public ResponseEntity<PaymentOrder> stripePaymentSuccess(
            @RequestParam Long paymentOrderId,
            @RequestParam String paymentIntentId,
            @RequestParam String chargeId
    ) {
        PaymentOrder paymentOrder = paymentService.confirmPaymentSuccess(
                paymentOrderId,
                paymentIntentId,
                chargeId);

        return ResponseEntity.ok(paymentOrder);
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<PaymentOrder> cancelPayment(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.cancelPayment(id));
    }
}
