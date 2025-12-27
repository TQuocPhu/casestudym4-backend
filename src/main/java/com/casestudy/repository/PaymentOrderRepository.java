package com.casestudy.repository;

import com.casestudy.modals.PaymentOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentOrderRepository extends JpaRepository<PaymentOrder, Long> {
    PaymentOrder findByStripePaymentIntentId(String intentId);
    PaymentOrder findByPaymentLinkId(String paymentLinkId);
}
