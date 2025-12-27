package com.casestudy.modals;

import com.casestudy.domain.PaymentMethod;
import com.casestudy.domain.PaymentOrderStatus;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
//@EqualsAndHashCode
public class PaymentOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long amount;

    private PaymentOrderStatus status = PaymentOrderStatus.PENDING;

    private PaymentMethod paymentMethod;

    // Stripe only (nullable)
    private String stripePaymentIntentId;
    private String stripeChargeId;

    private String paymentLinkId;

    @ManyToOne
    private User user;

    @OneToMany(mappedBy = "paymentOrder")
    private Set<Order> orders = new HashSet<>();
}
