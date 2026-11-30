package ma.enset.orderservice.commands;

import lombok.*;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConfirmOrderCommand {

        @TargetAggregateIdentifier
        private String orderId;
}