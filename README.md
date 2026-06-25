# Olimpiadas Perú 2026 - Sistema de Gestión y Cronograma de Competencias

Este repositorio contiene el código fuente de producción del sistema web corporativo diseñado para la administración descentralizada, control de participantes y orquestación de cronogramas para los eventos deportivos de alta concurrencia de "Olimpiadas Perú 2026".

## 1. Mapa de Arquitectura y Componentes

El sistema implementa una arquitectura multicapa desacoplada orientada al dominio, siguiendo los principios de alta cohesión y bajo acoplamiento. La inyección de dependencias se gestiona de forma manual en el ciclo de vida de la aplicación.

### Flujo de Interacción General

1. El cliente interactúa con la interfaz web y envía peticiones HTTP (páginas JSP/HTML o peticiones REST en JSON).
2. Los controladores interceptan la petición, deserializan los datos de entrada y validan la integridad básica.
3. Se invoca a la capa de servicios, donde se ejecutan las reglas de negocio y restricciones cronológicas.
4. La capa de persistencia (DAO) interactúa con la base de datos PostgreSQL utilizando conexiones activas provistas por el pool de HikariCP.
5. El resultado es procesado y devuelto en una estructura de respuesta limpia (o DTO) serializada a JSON.

### Estructura de Paquetes Principales

*   **`com.olimpiadas.config`**: Contiene la configuración de infraestructura de la aplicación.
    *   `HikariCPDataSource.java`: Configura de manera estática el pool de conexiones HikariCP, cargando las credenciales de base de datos desde las variables de entorno (`DB_URL`, `DB_USER`, `DB_PASS`) aplicando el principio Fail-Fast.
    *   `AppServletContextListener.java`: Actúa como contenedor IoC manual. Instancia los DAOs y servicios, e inyecta las dependencias a través de constructores en el ámbito de `ServletContext`. En la destrucción del contexto, apaga limpiamente el pool de conexiones de HikariCP.
*   **`com.olimpiadas.controller`**: Servlets de Jakarta que exponen los endpoints de la API REST (por ejemplo, `/api/competencias` en `CompetenciaServlet` y `/api/atletas` en `AtletaController`). Gestionan el flujo de las solicitudes HTTP, establecen las cabeceras de respuesta y delegan la lógica operativa a la capa de servicios. También incluye el `ViewController` para el despacho de vistas web protegidas dentro del directorio `/WEB-INF/views/`.
*   **`com.olimpiadas.dto`**: Clases de transferencia de datos (como `CompetenciaResponseDTO`) utilizadas para encapsular las respuestas de la API, aislando los modelos de dominio y limitando la exposición directa de campos sensibles al cliente.
*   **`com.olimpiadas.service`**: Define los contratos de servicios y sus implementaciones concretas (por ejemplo, `CompetenciaServiceImpl`). Centraliza las validaciones de negocio y controla la lógica de estado del sistema de manera agnóstica a la base de datos.
*   **`com.olimpiadas.dao`**: Contiene las interfaces e implementaciones de acceso a datos (por ejemplo, `CompetenciaDAOImpl`). Ejecuta sentencias SQL nativas y mapea las filas de la base de datos hacia objetos del modelo, obteniendo conexiones transaccionales seguras de `HikariCPDataSource`.
*   **`com.olimpiadas.model`**: Clases de dominio que representan las entidades del negocio (como `Competencia`, `Atleta`, `Pais` y `Medallero`).
*   **`com.olimpiadas.exception`**: Componentes para la gestión de errores globales, destacando `GlobalExceptionHandler`, que intercepta errores no controlados y unifica las respuestas en una estructura JSON estandarizada para evitar la exposición de trazas de depuración (stack traces) en producción.
*   **`com.olimpiadas.util`**: Clases de utilidad general como `JsonMapper` (que expone una instancia única y configurada de Jackson `ObjectMapper`) y `AtletaMapper`.

### Pool de Conexiones HikariCP

La conectividad con PostgreSQL se gestiona mediante el pool HikariCP para garantizar el soporte de múltiples peticiones concurrentes con baja latencia. Su configuración incluye:
*   `maximumPoolSize`: 10 conexiones activas.
*   `minimumIdle`: 2 conexiones inactivas en reserva.
*   `idleTimeout`: 30000 ms (tiempo máximo para liberar conexiones inactivas).
*   `connectionTimeout`: 20000 ms (tiempo de espera límite antes de lanzar una excepción por falta de conexión).
*   `maxLifetime`: 1800000 ms (vida máxima de cada conexión física en el pool).
*   `driverClassName`: `org.postgresql.Driver`.

---

## 2. Lecciones Aprendidas de Arquitectura y Fixes Críticos

Durante la fase de estabilización del núcleo del sistema, se implementaron soluciones clave ante problemas de infraestructura y rendering:

### Saneamiento de Codificación de Caracteres (UTF-8)

*   **Base de Datos**: PostgreSQL está configurado con codificación UTF-8 por defecto.
*   **Servlets y Cabeceras HTTP**: Para neutralizar la distorsión de caracteres con diacríticos (como tildes o la letra "ñ" en palabras como "Perú", "Vóley", "Natación"), se fuerza la codificación UTF-8 tanto a nivel de entrada como de salida en todos los controladores. En las peticiones HTTP se establece `req.setCharacterEncoding("UTF-8")` y en las respuestas `resp.setCharacterEncoding("UTF-8")`, junto con la definición explícita del Content-Type como `application/json;charset=UTF-8` (o `text/html;charset=UTF-8` en el controlador de vistas).
*   **Compilación**: El archivo `pom.xml` define las propiedades `project.build.sourceEncoding` y `project.reporting.outputEncoding` como `UTF-8`, y el plugin de compilación de Maven está fijado explícitamente a este juego de caracteres.
*   **Interfaces**: Las vistas HTML incluyen la etiqueta `<meta charset="UTF-8">` en su cabecera.

### Fix de Zona Horaria (Timezone)

*   **Problema**: Los contenedores Docker ejecutan por defecto su reloj del sistema en UTC. Esto generaba un desfase horario de 5 horas respecto a la hora local peruana (UTC-5 / America/Lima), provocando que la regla de negocio de actualización automática de estados (`PROGRAMADO`, `EN_VIVO`, `FINALIZADO`) evaluara erróneamente las competencias creadas por los usuarios desde sus navegadores.
*   **Solución**: Se integró en `CompetenciaServlet.java` la fijación de la zona horaria del negocio. Se definió la constante `private static final ZoneId ZONA_HORARIA_PERU = ZoneId.of("America/Lima")` y se ancló la obtención de la hora actual en el backend a través de `LocalDateTime.now(ZONA_HORARIA_PERU)`. De esta forma, el cálculo cronológico es inmune a la zona horaria en la que se despliegue el servidor de aplicaciones (Tomcat) o el contenedor de infraestructura.

### Algoritmo de Normalización de Cadenas y Renderizado en `resultados.js`

*   **Problema**: Al realizar el mapeo dinámico de disciplinas deportivas para aplicar estilos visuales (badges CSS) o comparar datos, las variaciones en diacríticos y mayúsculas (por ejemplo, "Natación" frente a "natacion") rompían la lógica de asignación de clases estilísticas o el renderizado dinámico en la interfaz de usuario.
*   **Solución**: En `resultados.js`, el helper de estilos `obtenerEstiloBadge` implementa un algoritmo de limpieza y descomposición de caracteres utilizando la API nativa de JavaScript. La cadena de texto se somete a:
    1. Conversión a minúsculas (`.toLowerCase()`).
    2. Recorte de espacios (`.trim()`).
    3. Normalización Unicode en su forma de descomposición de compatibilidad de caracteres (`.normalize("NFD")`).
    4. Eliminación selectiva de diacríticos utilizando la expresión regular `/[\u0300-\u036f]/g`, que descarta las marcas de acentuación.
    
    Este proceso de normalización convierte cadenas como `"Natación"` en `"natacion"`, permitiendo que la correspondencia con las claves CSS estáticas (`CONFIG_ESTILOS_DISCIPLINAS`) se ejecute de forma robusta e impida errores de renderizado en el cliente.
    Además, la búsqueda y filtro de atletas se delegan de manera segura al servidor mediante el uso de `encodeURIComponent(disciplina)` para que la comparación de texto y caracteres especiales se realice de forma consistente a nivel de persistencia de datos.

---

## 3. Guía de Instalación y Despliegue Seguro

El sistema está preparado para ser compilado localmente o desplegado en contenedores de producción de forma aislada y controlada.

### Requisitos Previos

*   Java Development Kit (JDK) 17 o superior.
*   Apache Maven 3.8 o superior.
*   Docker y Docker Compose.

### Compilación y Empaquetamiento

Para compilar el proyecto y generar el archivo empaquetable en formato web (`.war`), ejecute el siguiente comando en la raíz del proyecto:

```bash
mvn clean package -DskipTests
```

Este comando limpia el directorio de salida `target/` y empaqueta el artefacto final bajo el nombre `olimpiadas-peru.war` omitiendo las pruebas unitarias.

### Despliegue con Docker Compose (Recomendado para Producción)

El ecosistema de producción se compone de dos contenedores orquestados que interactúan en una red puente dedicada (`network-olimpiadas`):

1.  **`postgres-db`**: Base de datos PostgreSQL 15-alpine escuchando en el puerto `5432` y con un volumen asociado que ejecuta el script `schema.sql` para la inicialización y migración automática del esquema.
2.  **`olympic-app`**: Contenedor con Tomcat 10 que expone la aplicación web en el puerto de escucha `8081` (mapeo `8081:8080`).

Para iniciar la construcción de la imagen web y levantar ambos servicios en segundo plano, ejecute:

```bash
docker compose up --build -d
```

#### Verificación del Despliegue

*   **Aplicación Web**: Disponible en `http://localhost:8081/`
*   **Endpoints de API**:
    *   Listado de competencias: `GET http://localhost:8081/api/competencias`
    *   Listado de atletas: `GET http://localhost:8081/api/atletas`
*   **Base de Datos**: PostgreSQL disponible en `localhost:5432` (Credenciales configuradas en `docker-compose.yml`).

### Despliegue Local Alternativo para Desarrollo (Maven Cargo)

Si no dispone de un entorno Docker, puede levantar el servidor Tomcat 10 embebido configurado en el ciclo de vida de Maven utilizando el plugin Cargo:

```bash
mvn cargo:run
```

Este comando arrancará una instancia embebida de Tomcat en el puerto `8081` cargando los cambios de desarrollo local. Nota: Requiere tener una instancia de PostgreSQL en ejecución en el puerto `5432` configurada con las credenciales y el esquema adecuados.
