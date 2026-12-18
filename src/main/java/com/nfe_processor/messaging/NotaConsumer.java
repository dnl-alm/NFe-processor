package com.nfe_processor.messaging;

import com.nfe_processor.config.RabbitConfig;
import com.nfe_processor.service.ProcessamentoNotaService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class NotaConsumer {

    private final ProcessamentoNotaService processamentoNotaService;

    public NotaConsumer(ProcessamentoNotaService processamentoNotaService) {
        this.processamentoNotaService = processamentoNotaService;
    }

    @RabbitListener(queues = RabbitConfig.FILA)
    public void consumir(NotaRecebidaMessage notaRecebidaMessage) {
        processamentoNotaService.processarNota(notaRecebidaMessage.notaId());
    }

}
