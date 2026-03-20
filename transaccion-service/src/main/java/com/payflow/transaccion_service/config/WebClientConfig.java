package com.payflow.transaccion_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 *
 * Es la forma moderna de hacer llamadas HTTP entre microservicios. Reemplaza al antiguo RestTemplate.
 *
 * La diferencia clave:
 * // RestTemplate — bloqueante (viejo)
 * Cuenta cuenta = restTemplate.getForObject(
 *     "http://localhost:8082/cuentas/1", Cuenta.class);
 * // El hilo se queda esperando la respuesta
 *
 * // WebClient — no bloqueante (moderno)
 * Mono<Cuenta> cuenta = webClient.get()
 *     .uri("http://localhost:8082/cuentas/1")
 *     .retrieve()
 *     .bodyToMono(Cuenta.class);
 * // El hilo sigue libre mientras espera
 *
 *
 * **/

@Configuration
public class WebClientConfig
{
    @Bean
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }
}
