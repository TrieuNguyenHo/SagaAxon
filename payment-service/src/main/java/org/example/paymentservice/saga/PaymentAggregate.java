package org.example.paymentservice.saga;

import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import org.example.commonlibrary.saga.command.InitiatePaymentCommand;
import org.example.commonlibrary.saga.command.PayOrderCommand;
import org.example.commonlibrary.saga.event.PaymentFailEvent;
import org.example.commonlibrary.saga.event.PaymentInitiatedEvent;
import org.example.commonlibrary.saga.event.PaymentSuccessEvent;

@Aggregate
@Slf4j
public class PaymentAggregate {
    @AggregateIdentifier
    private String orderId;
    private double price;
    private String status;

    public PaymentAggregate() {
    } // Required by Axon

    // Lệnh khởi tạo (Ví dụ: tạo bản ghi chờ thanh toán)
    @CommandHandler
    public PaymentAggregate(InitiatePaymentCommand cmd) {
        log.info("Initiating payment for order: {}", cmd.getOrderId());
        AggregateLifecycle.apply(new PaymentInitiatedEvent(cmd.getOrderId(), cmd.getPrice()));
    }

    @CommandHandler
    public void handlePayment(PayOrderCommand cmd) {
        if (cmd.getPrice() > 1000) {
            AggregateLifecycle.apply(new PaymentFailEvent(cmd.getOrderId(), "Amount exceeds limit"));
        } else {
            AggregateLifecycle.apply(new PaymentSuccessEvent(cmd.getOrderId()));
        }
    }

    @EventSourcingHandler
    public void on(PaymentInitiatedEvent event) {
        this.orderId = event.getOrderId();
        this.price = event.getPrice();
        this.status = "INITIATED PAYMENT";
    }

    @EventSourcingHandler
    public void on(PaymentSuccessEvent event) {
        this.status = "PAYMENT_SUCCESS";
    }

    @EventSourcingHandler
    public void on(PaymentFailEvent event) {
        this.status = "PAYMENT_FAILED";
    }
}