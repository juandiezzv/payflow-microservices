package com.payflow.transaccion_service.service;

import com.payflow.transaccion_service.model.Transaccion;
import com.payflow.transaccion_service.repository.TransaccionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 *
 * webClient
 *     .put()                          // 1. método HTTP
 *     .uri("/cuentas/1/debitar")      // 2. URL destino
 *     .bodyValue(Map.of("monto", 500))// 3. cuerpo del request
 *     .retrieve()                     // 4. ejecuta y obtén la respuesta
 *     .bodyToMono(Object.class)       // 5. convierte la respuesta a un tipo
 *     .block();                       // 6. espera el resultado
 *
 *
 * **/

@Service
@RequiredArgsConstructor
public class TransaccionService
{
    private final TransaccionRepository transaccionRepository;
    private final WebClient.Builder webClientBuilder;
    private final RabbitTemplate rabbitTemplate;

    @Value("${cuenta.service.url}")
    private String cuentaServiceUrl;

    @Value("${rabbitmq.exchange}")
    private String exchange;

    @Value("${rabbitmq.routing-key}")
    private String routingKey;



    public Transaccion realizar(Long cuentaOrigenId,
                                Long cuentaDestinoId,
                                BigDecimal monto,
                                String descripcion)
    {

        Transaccion transaccion = new Transaccion();
        transaccion.setCuentaOrigenId(cuentaOrigenId);
        transaccion.setCuentaDestinoId(cuentaDestinoId);
        transaccion.setMonto(monto);
        transaccion.setDescripcion(descripcion);

        try
        {
            // 1. Debitar de la cuenta origen
            webClientBuilder.build()
                    .put()
                    .uri(cuentaServiceUrl + "/cuentas/" + cuentaOrigenId + "/debitar")
                    .bodyValue(Map.of("monto",monto))
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block();

            // 2. Depositar en la cuenta destino
            webClientBuilder.build()
                    .put()
                    .uri(cuentaServiceUrl + "/cuentas/" + cuentaDestinoId + "/depositar")
                    .bodyValue(Map.of("monto", monto))
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block();

            // 3. Marcar transaccion como completada
            transaccion.setEstado(Transaccion.EstadoTransaccion.COMPLETADA);
            Transaccion guardada = transaccionRepository.save(transaccion);

            // 4. Publicar evento en RabbitMQ
            rabbitTemplate.convertAndSend(exchange, routingKey,
                    "Transaccion completada: " + guardada.getId() +
                            " | Monto: " + monto +
                            " | Origen: " + cuentaOrigenId +
                            " | Destino: " + cuentaDestinoId);
            return guardada;
        } catch (Exception e)
        {
            transaccion.setEstado(Transaccion.EstadoTransaccion.FALLIDA);
            return transaccionRepository.save(transaccion);
        }
    }

    public List<Transaccion> historial(Long cuentaId)
    {
        return transaccionRepository.findByCuentaOrigenIdOrCuentaDestinoId(cuentaId, cuentaId);
    }

}
