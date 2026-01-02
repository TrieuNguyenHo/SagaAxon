package org.example.commonlibrary.saga.command;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PayOrderCommand {
    @TargetAggregateIdentifier
    private String orderId;
    private double price;
}