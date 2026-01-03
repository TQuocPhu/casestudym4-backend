package com.casestudy.modals;

import com.casestudy.domain.PaymentMethod;
import com.casestudy.domain.PaymentStatus;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

public class PaymentDetails {
    private String paymentId;

    // ID giao dịch Stripe (PaymentIntent)
    private String stripePaymentIntentId;

    // ID charge (nếu có)
    private String stripeChargeId;

    // Phương thức thanh toán
    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod; // CARD, WALLET, COD

    private PaymentStatus status;

}
