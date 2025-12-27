//package com.casestudy.services.impl;
//
//import com.casestudy.domain.PaymentOrderStatus;
//import com.casestudy.domain.PaymentStatus;
//import com.casestudy.modals.Order;
//import com.casestudy.modals.PaymentOrder;
//import com.casestudy.repository.OrderRepository;
//import com.casestudy.repository.PaymentOrderRepository;
//import com.casestudy.services.StripeWebhookService;
//import com.stripe.exception.SignatureVerificationException;
//import com.stripe.model.Event;
//import com.stripe.model.PaymentIntent;
//import com.stripe.model.billingportal.Session;
//import com.stripe.net.Webhook;
//import lombok.RequiredArgsConstructor;
//import lombok.Value;
//import org.springframework.stereotype.Service;
//
//@Service
//@RequiredArgsConstructor
//public class StripeWebhookServiceImpl implements StripeWebhookService {
//
//    @Value("${stripe.webhook.secret}")
//    private String webhookSecret;
//
//    private final PaymentOrderRepository paymentOrderRepository;
//    private final OrderRepository orderRepository;
//
//    @Override
//    public void handleWebhook(String payload, String sigHeader) {
//        Event event;
//
//        try {
//            event = Webhook.constructEvent(
//                    payload,
//                    sigHeader,
//                    webhookSecret
//            );
//        } catch (SignatureVerificationException e) {
//            throw new RuntimeException("Invalid Stripe signature");
//        }
//
//        switch (event.getType()) {
//
//            case "checkout.session.completed" -> {
//                Session session = (Session) event.getDataObjectDeserializer()
//                        .getObject().orElseThrow();
//
//                String paymentLinkId = session.getPaymentLink();
//                String paymentIntentId = session.getPaymentIntent();
//
//                PaymentOrder paymentOrder = paymentOrderRepository
//                        .findByPaymentLinkId(paymentLinkId).orElseThrow(() -> new RuntimeException("PaymentOrder not found"));
//
//                paymentOrder.setStatus(PaymentOrderStatus.SUCCESS);
//                paymentOrder.setStripePaymentIntentId(paymentIntentId);
//                paymentOrderRepository.save(paymentOrder);
//
//                // Update orders
//                for (Order order : paymentOrder.getOrders()) {
//                    order.setPaymentStatus(PaymentStatus.COMPLETED);
//                    orderRepository.save(order);
//                }
//            }
//
//            case "payment_intent.payment_failed" -> {
//                PaymentIntent intent = (PaymentIntent) event.getDataObjectDeserializer()
//                        .getObject().orElseThrow();
//
//                paymentOrderRepository
//                        .findByStripePaymentIntentId(intent.getId())
//                        .ifPresent(po -> {
//                            po.setStatus(PaymentOrderStatus.FAILED);
//                            paymentOrderRepository.save(po);
//                        });
//            }
//
//            default -> {
//                // ignore
//            }
//        }
//    }
//}
