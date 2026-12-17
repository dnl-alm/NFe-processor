package com.nfe_processor.messaging;

import com.nfe_processor.config.RabbitConfig;
import com.nfe_processor.event.LoteRecebidoEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class NotaPublisher {

    private final RabbitTemplate rabbitTemplate;

    public NotaPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publicar (LoteRecebidoEvent loteRecebidoEvent) {
        for (Long id : loteRecebidoEvent.notaIds()) {
            rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.RK_RECEBIDA, new NotaRecebidaMessage(id));
        }
    }

}
