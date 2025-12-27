package com.casestudy.services;

import com.casestudy.domain.PaymentMethod;
import com.casestudy.modals.Order;
import com.casestudy.modals.PaymentOrder;
import com.casestudy.modals.User;

import java.util.Set;

public interface PaymentService {
//    PaymentOrder createOrder(User user, Set<Order> orders);
//    PaymentOrder getPaymentOrderById(Long id);
//    PaymentOrder getPaymentOrderByPaymentId(Long paymentId);
//    Boolean proceedPaymentOrder(PaymentOrder paymentOrder, String paymentId, String paymentLink);

    PaymentOrder createPaymentOrder(
            User user,
            Set<Order> orders,
            PaymentMethod paymentMethod
    );

    PaymentOrder getPaymentOrderById(Long id);

    PaymentOrder getPaymentOrderByStripeIntentId(String intentId);
    PaymentOrder confirmPaymentSuccess(Long paymentOrderId, String paymentIntentId, String chargeId);
    PaymentOrder cancelPayment(Long paymentOrderId);
}
