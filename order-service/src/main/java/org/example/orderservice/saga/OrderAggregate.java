package org.example.orderservice.saga;

import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import org.example.commonlibrary.saga.command.CreateOrderCommand;
import org.example.commonlibrary.saga.event.OrderCreatedEvent;
import org.example.commonlibrary.saga.command.RejectOrderCommand;
import org.example.commonlibrary.saga.event.OrderRejectedEvent;

@Aggregate
@Slf4j
public class OrderAggregate {
    @AggregateIdentifier
    private String orderId;
    private double price;
    private String status;

    public OrderAggregate() {} // Required by Axon

    @CommandHandler
    public OrderAggregate(CreateOrderCommand cmd) {
        // Handle order creation logic here
        // For example, you might want to validate the order details
        // and then apply an OrderCreatedEvent
        AggregateLifecycle.apply(new OrderCreatedEvent(cmd.getOrderId(), cmd.getPrice()));
    }

    @EventSourcingHandler
    public void on(OrderCreatedEvent event) {
        this.orderId = event.getOrderId();
        this.price = event.getPrice();
        this.status = "CREATED";
        log.info("Order created with ID: {} and Price: {}", event.getOrderId(), event.getPrice());
    }

    @CommandHandler
    public void handle(RejectOrderCommand cmd) {
        // Handle order rejection logic here
        // For example, you might want to apply an OrderRejectedEvent
        log.info("Order {} has been rejected due to: {}", cmd.getOrderId(), cmd.getReason());
        AggregateLifecycle.apply(new OrderRejectedEvent(cmd.getOrderId(), cmd.getReason()));

    }

    @EventSourcingHandler
    public void on(OrderRejectedEvent event) { // Bạn cần tạo Event này nếu chưa có
        this.status = "REJECTED";
    }
}