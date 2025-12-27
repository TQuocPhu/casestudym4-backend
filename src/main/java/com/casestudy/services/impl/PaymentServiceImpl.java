package com.casestudy.services.impl;

import com.casestudy.domain.PaymentMethod;
import com.casestudy.domain.PaymentOrderStatus;
import com.casestudy.domain.PaymentStatus;
import com.casestudy.modals.Order;
import com.casestudy.modals.PaymentOrder;
import com.casestudy.modals.User;
import com.casestudy.repository.PaymentOrderRepository;
import com.casestudy.services.PaymentService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentServiceImpl implements PaymentService {
    private final PaymentOrderRepository paymentOrderRepository;


    @Override
    public PaymentOrder createPaymentOrder(User user, Set<Order> orders, PaymentMethod paymentMethod) {

        double totalAmount = orders.stream().mapToDouble(Order::getTotalSellingPrice).sum();

        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setUser(user);
        paymentOrder.setOrders(orders);
        paymentOrder.setAmount((long) totalAmount);
        paymentOrder.setPaymentMethod(paymentMethod);
        paymentOrder.setStatus(PaymentOrderStatus.PENDING);

        if(paymentMethod == PaymentMethod.COD) {
            paymentOrder.setStatus(PaymentOrderStatus.PENDING);
        }

        return paymentOrderRepository.save(paymentOrder);
    }

    @Override
    public PaymentOrder getPaymentOrderById(Long id) {
        return paymentOrderRepository.findById(id).orElseThrow(()->new EntityNotFoundException("PaymentOrder not found"));
    }

    @Override
    public PaymentOrder getPaymentOrderByStripeIntentId(String intentId) {
        return paymentOrderRepository.findByStripePaymentIntentId(intentId);
    }

    @Override
    public PaymentOrder confirmPaymentSuccess(Long paymentOrderId, String paymentIntentId, String chargeId) {
        PaymentOrder paymentOrder = getPaymentOrderById(paymentOrderId);

        paymentOrder.setStatus(PaymentOrderStatus.SUCCESS);
        paymentOrder.setStripePaymentIntentId(paymentIntentId);
        paymentOrder.setStripeChargeId(chargeId);

        return paymentOrderRepository.save(paymentOrder);
    }

    @Override
    public PaymentOrder cancelPayment(Long paymentOrderId) {
        PaymentOrder paymentOrder = getPaymentOrderById(paymentOrderId);
        paymentOrder.setStatus(PaymentOrderStatus.FAILED);
        return paymentOrderRepository.save(paymentOrder);
    }
}
