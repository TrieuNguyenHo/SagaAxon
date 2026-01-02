package org.example.orderservice.saga;

import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.modelling.saga.EndSaga;
import org.axonframework.modelling.saga.SagaEventHandler;
import org.axonframework.modelling.saga.StartSaga;
import org.axonframework.spring.stereotype.Saga;
import org.example.commonlibrary.saga.command.InitiatePaymentCommand;
import org.example.commonlibrary.saga.event.OrderCreatedEvent;
import org.example.commonlibrary.saga.command.PayOrderCommand;
import org.example.commonlibrary.saga.event.PaymentFailEvent;
import org.example.commonlibrary.saga.event.PaymentInitiatedEvent;
import org.example.commonlibrary.saga.event.PaymentSuccessEvent;
import org.example.commonlibrary.saga.command.RejectOrderCommand;
import org.springframework.beans.factory.annotation.Autowired;

@Saga
@Slf4j
public class OrderSaga {
    @Autowired
    private transient CommandGateway commandGateway;

    @StartSaga
    @SagaEventHandler(associationProperty = "orderId")
    public void on(OrderCreatedEvent event) {
        log.info("Saga started for order: {}", event.getOrderId());
        // Saga bắt đầu khi đơn hàng được tạo
        // Khởi tạo quy trình thanh toán bằng cách gửi lệnh InitiatePaymentCommand
        commandGateway.send(new InitiatePaymentCommand(event.getOrderId(), event.getPrice()));
    }

    @SagaEventHandler(associationProperty = "orderId")
    public void on(PaymentInitiatedEvent event) {
        log.info("Payment initiated for order: {}", event.getOrderId());
        // Sau khi thanh toán được khởi tạo, gửi lệnh để thực hiện thanh toán
        commandGateway.send(new PayOrderCommand(event.getOrderId(), event.getPrice()));
    }

    @SagaEventHandler(associationProperty = "orderId")
    public void handle(PaymentFailEvent event) {
        log.error("Thanh toán thất bại cho đơn hàng {}. Đang thực hiện hoàn tác...", event.getOrderId());

        // Gửi lệnh bù đắp: Hủy đơn hàng
        commandGateway.send(new RejectOrderCommand(event.getOrderId(), "Payment failed"));
    }

    @EndSaga
    @SagaEventHandler(associationProperty = "orderId")
    public void on(PaymentSuccessEvent event) {
        log.info("Saga finished for order: {}", event.getOrderId());
    }
}