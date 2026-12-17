package com.nfe_processor.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.support.converter.MessageConverter;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "nfe.exchange";
    public static final String FILA = "nfe.processamento";
    public static final String RK_RECEBIDA = "nfe.recebida";

    @Bean
    DirectExchange nfeExchange() {
        return new DirectExchange(EXCHANGE);
    }

    @Bean
    Queue filaProcessamento() {
        return QueueBuilder.durable(FILA).build();
    }

    @Bean
    Binding bindingNotaRecebida(Queue filaProcessamento, DirectExchange nfeExchange) {
        return BindingBuilder.bind(filaProcessamento).to(nfeExchange).with(RK_RECEBIDA);
    }

    @Bean
    MessageConverter messageConverter(JsonMapper jsonMapper) {
        return new JacksonJsonMessageConverter(jsonMapper);
    }

}
