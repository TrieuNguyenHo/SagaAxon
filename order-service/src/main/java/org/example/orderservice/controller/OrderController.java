package org.example.orderservice.controller;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.example.commonlibrary.saga.command.CreateOrderCommand;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final CommandGateway commandGateway;

    public OrderController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping("/create")
    public CompletableFuture<String> createOrder(@RequestParam double price) {
        // Gửi lệnh tạo đơn hàng - Đây là điểm bắt đầu của Saga
        String autoOrderId = UUID.randomUUID().toString();
        return commandGateway.send(new CreateOrderCommand(autoOrderId, price));
    }
}