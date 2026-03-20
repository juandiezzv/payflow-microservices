package com.payflow.transaccion_service.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 *
 * **¿Qué hace cada parte?**
 *
 * `TopicExchange` — es el punto de entrada de los mensajes. El transaccion-service publica mensajes aquí.
 * `Queue` — es la cola donde se almacenan los mensajes. El notificacion-service los consume desde aquí. El `true` significa que la cola es durable — sobrevive si RabbitMQ se reinicia.
 * `Binding` — conecta el Exchange con la Queue usando el routing key. Es como decir: "todos los mensajes que lleguen al exchange con la clave `transaccion.completada` van a la cola `transaccion.queue`".
 *
 * **El flujo completo:**
 *
 * TransaccionService
 *     → publica en exchange "payflow.exchange"
 *     → con routing key "transaccion.completada"
 *     → RabbitMQ enruta a la queue "transaccion.queue"
 *     → NotificacionService consume el mensaje
 *
 * **/

@Configuration
public class RabbitMQConfig {

    @Value("${rabbitmq.exchange}")
    private String exchange;

    @Value("${rabbitmq.routing-key}")
    private String routingKey;

    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(exchange);
    }

    @Bean
    public Queue queue() {
        return new Queue("transaccion.queue", true);
    }

    @Bean
    public Binding binding(Queue queue, TopicExchange exchange) {
        return BindingBuilder
                .bind(queue)
                .to(exchange)
                .with(routingKey);
    }
}
