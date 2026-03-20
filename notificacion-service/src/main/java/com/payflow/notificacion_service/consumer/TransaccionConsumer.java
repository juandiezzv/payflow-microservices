package com.payflow.notificacion_service.consumer;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 *
 *
 **¿Qué hace esto?**
 `@RabbitListener(queues = "transaccion.queue")` — le dice a Spring que este método debe ejecutarse automáticamente cada vez que llegue un mensaje a la cola `transaccion.queue`.
 Es así de simple — no necesitas polling ni loops. Spring se encarga de escuchar la cola y llamar al método cuando llega un mensaje.
 **El flujo completo que ya tienes funcionando:**
 ```
 POST /transacciones
 → TransaccionService debita cuenta origen
 → TransaccionService deposita en cuenta destino
 → TransaccionService publica mensaje en RabbitMQ
 → TransaccionConsumer recibe el mensaje
 → Imprime la notificación en consola
 */


@Component
public class TransaccionConsumer
{
    @RabbitListener(queues = "transaccion.queue")
    public void procesarNotificacion(String mensaje) {
        System.out.println("=================================");
        System.out.println("NOTIFICACION RECIBIDA:");
        System.out.println(mensaje);
        System.out.println("=================================");

        // En un sistema real aquí enviarías:
        // - Email al cliente
        // - Push notification a la app
        // - SMS de confirmación
    }
}
