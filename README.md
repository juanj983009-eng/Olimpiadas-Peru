# Olimpiadas Perú - Sistema de Gestión y Cronograma de Competencias

## Descripción del Sistema
Solución corporativa diseñada para la administración descentralizada, control de participantes y orquestación de cronogramas de eventos deportivos de alta concurrencia. El sistema implementa mecanismos avanzados de seguridad perimetral y abstracción de datos para garantizar la consistencia, integridad y auditoría de la información en entornos transaccionales concurrentes.

## Arquitectura de Software (Desacoplada con DTOs)
El sistema se rige bajo una arquitectura multicapa estrictamente desacoplada, aplicando los principios SOLID y Clean Code para maximizar la mantenibilidad y el aislamiento de responsabilidades:

*   **Capa de Presentación e Infraestructura de Vistas:** Las interfaces de usuario han sido trasladadas al directorio protegido `/WEB-INF/views/`, explotando el mecanismo de blindaje nativo del servidor de aplicaciones Apache Tomcat. El acceso directo desde el cliente web queda mitigado, forzando la interceptación y el despacho controlado a través de un componente centralizado (`ViewController`).
*   **Capa de Control e Interceptación:** Expone los puntos de entrada de la API y gestiona el flujo de peticiones HTTP, delegando la lógica del negocio de manera inmediata para mantener controladores ligeros.
*   **Capa de Transferencia de Datos (DTO):** Implementación exhaustiva del patrón Data Transfer Object (DTO). Esta capa encapsula las solicitudes y respuestas de la API, bloqueando la exposición directa de las entidades de dominio hacia el exterior y permitiendo mutaciones seguras de datos.
*   **Capa de Servicios y Lógica de Negocio:** Centraliza las reglas operativas del sistema de forma agnóstica a la infraestructura de persistencia.
*   **Manejo Global de Excepciones:** Centralización del control de anomalías operativas mediante el componente `GlobalExceptionHandler`. Este mecanismo intercepta de forma reactiva las excepciones de la aplicación, unifica las respuestas de error en estructuras JSON corporativas y previene la fuga de trazas de depuración (*stack traces*) en entornos de producción.
*   **Persistencia Tolerante a Fallos (Soft Delete):** Implementación de borrado lógico para registros críticos. Los componentes de datos ejecutan actualizaciones de estado en lugar de sentencias destructivas (`DELETE`), asegurando la preservación histórica para auditorías regulatorias y la recuperación inmediata de la información.

## Stack Tecnológico
*   **Core Engine:** Java / Spring Boot Framework
*   **Servidor de Aplicaciones:** Apache Tomcat
*   **Motor de Persistencia:** PostgreSQL Relational Database
*   **Orquestación y Entornos:** Docker / Docker Compose Engine
*   **Control de Versiones:** Git con políticas restrictivas de exclusión

## Instrucciones de Despliegue con Docker
El ecosistema completo de la aplicación se encuentra encapsulado para su distribución homogénea. Para instanciar los servicios (servidor de aplicaciones y base de datos relacional) en aislamiento hermético, ejecute la siguiente secuencia en la terminal de comandos:

```bash
docker compose up --build -d
