# PayFlow — Sistema de Pagos con Microservicios

Sistema de pagos construido con arquitectura de microservicios usando Spring Boot, Spring Cloud Gateway, RabbitMQ y Docker. Proyecto personal desarrollado para demostrar conocimientos en arquitectura backend moderna.

---

## Arquitectura

```
Cliente
   │
   ▼
API Gateway (8080)
   ├── /usuarios/**  ──► Usuario Service (8081)
   ├── /cuentas/**   ──► Cuenta Service (8082)
   └── /transacciones/** ──► Transaccion Service (8083)
                                    │
                                    ▼ (RabbitMQ)
                            Notificacion Service (8084)
```

Cada servicio tiene su propia base de datos independiente — principio fundamental de microservicios.

---

## Servicios

| Servicio | Puerto | Descripción |
|---|---|---|
| api-gateway | 8080 | Punto de entrada único, enrutamiento de peticiones |
| usuario-service | 8081 | Registro y gestión de usuarios con Spring Security |
| cuenta-service | 8082 | Gestión de cuentas bancarias y saldos |
| transaccion-service | 8083 | Procesamiento de pagos entre cuentas |
| notificacion-service | 8084 | Notificaciones asíncronas via RabbitMQ |

---

## Tecnologías

- **Java 21**
- **Spring Boot 4.x**
- **Spring Cloud Gateway** — API Gateway con enrutamiento dinámico
- **Spring Data JPA** — Persistencia de datos
- **Spring Security** — Seguridad y control de acceso
- **RabbitMQ** — Mensajería asíncrona entre servicios
- **WebClient** — Comunicación REST entre microservicios
- **H2 Database** — Base de datos en memoria para desarrollo
- **Docker** — Contenedorización de servicios
- **Maven** — Gestión de dependencias
- **Lombok** — Reducción de código boilerplate

---

## Flujo de una Transacción

1. Cliente envía `POST /transacciones` al API Gateway (puerto 8080)
2. Gateway enruta la petición al Transaccion Service (8083)
3. Transaccion Service llama al Cuenta Service para debitar la cuenta origen
4. Transaccion Service llama al Cuenta Service para depositar en la cuenta destino
5. Transaccion Service publica un evento en RabbitMQ
6. Notificacion Service consume el evento y procesa la notificación

---

## Requisitos previos

- Java 17+
- Maven 3.8+
- Docker Desktop
- IntelliJ IDEA (recomendado)

---

## Cómo ejecutar el proyecto

### 1. Levantar RabbitMQ con Docker

```bash
docker run -d --name rabbitmq \
  -p 5672:5672 \
  -p 15672:15672 \
  rabbitmq:3-management
```

### 2. Levantar los servicios en orden

```bash
# 1. Usuario Service
cd usuario-service && mvn spring-boot:run

# 2. Cuenta Service
cd cuenta-service && mvn spring-boot:run

# 3. Transaccion Service
cd transaccion-service && mvn spring-boot:run

# 4. Notificacion Service
cd notificacion-service && mvn spring-boot:run

# 5. API Gateway
cd api-gateway && mvn spring-boot:run
```

### 3. Verificar que todo está corriendo

| Servicio | URL | Credenciales |
|---|---|---|
| API Gateway | http://localhost:8080 | — |
| H2 Console Usuario | http://localhost:8081/h2-console | sa / (sin contraseña) |
| H2 Console Cuenta | http://localhost:8082/h2-console | sa / (sin contraseña) |
| H2 Console Transaccion | http://localhost:8083/h2-console | sa / (sin contraseña) |
| RabbitMQ Console | http://localhost:15672 | guest / guest |

---

## Endpoints principales

### Usuarios
```
POST   /usuarios              — Crear usuario
GET    /usuarios              — Listar usuarios
GET    /usuarios/{id}         — Buscar por ID
DELETE /usuarios/{id}         — Eliminar usuario
```

### Cuentas
```
POST   /cuentas/usuario/{id}  — Crear cuenta para un usuario
GET    /cuentas/{id}          — Buscar cuenta por ID
GET    /cuentas/usuario/{id}  — Listar cuentas de un usuario
PUT    /cuentas/{id}/depositar — Depositar saldo
PUT    /cuentas/{id}/debitar   — Debitar saldo
```

### Transacciones
```
POST   /transacciones                — Realizar transacción
GET    /transacciones/historial/{id} — Historial de una cuenta
```

---

## Ejemplo de uso

### Crear un usuario
```bash
curl -X POST http://localhost:8080/usuarios \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Juan Diego",
    "email": "juan@payflow.com",
    "password": "1234",
    "rol": "CLIENTE"
  }'
```

### Crear una cuenta
```bash
curl -X POST http://localhost:8080/cuentas/usuario/1
```

### Realizar un pago
```bash
curl -X POST http://localhost:8080/transacciones \
  -H "Content-Type: application/json" \
  -d '{
    "cuentaOrigenId": 1,
    "cuentaDestinoId": 2,
    "monto": 500.00,
    "descripcion": "Pago de servicios"
  }'
```

---

## Autor

**Juan Diego Zegarra Villanueva**  
Backend Developer — Lima, Perú  
[LinkedIn](https://linkedin.com/in/juan-diego-zegarra-villanueva) | [GitHub](https://github.com/juandiezzv)
