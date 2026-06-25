package com.olimpiadas.exception;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.Instant;

import com.olimpiadas.util.JsonMapper;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Interceptor global de excepciones para las rutas de la API.
 * Despacha excepciones a metodos anotados especificos mediante reflexion.
 */
@WebFilter(filterName = "GlobalExceptionHandler", urlPatterns = "/api/*")
public class GlobalExceptionHandler implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private final ObjectMapper objectMapper = JsonMapper.get();

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        HttpServletRequest httpRequest = (HttpServletRequest) request;

        // Centralizacion de cabeceras CORS para todas las respuestas de la API
        httpResponse.setHeader("Access-Control-Allow-Origin", "*");
        httpResponse.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        httpResponse.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");

        // Resolucion automatica de solicitudes preflight OPTIONS
        if ("OPTIONS".equalsIgnoreCase(httpRequest.getMethod())) {
            httpResponse.setStatus(HttpServletResponse.SC_OK);
            return;
        }
        
        try {
            chain.doFilter(request, response);
        } catch (Throwable throwable) {
            Throwable causaReal = throwable;
            while (causaReal.getCause() != null && 
                   !(causaReal instanceof BusinessException) && 
                   !(causaReal instanceof ResourceNotFoundException)) {
                causaReal = causaReal.getCause();
            }

            Method metodoManejador = buscarManejador(causaReal.getClass());
            if (metodoManejador != null) {
                try {
                    @SuppressWarnings("unchecked")
                    ResponseEntity<ErrorDetails> responseEntity = (ResponseEntity<ErrorDetails>) metodoManejador.invoke(this, causaReal);
                    escribirRespuesta(httpResponse, responseEntity);
                } catch (IllegalAccessException | InvocationTargetException e) {
                    despacharErrorPorDefecto(httpResponse, causaReal);
                }
            } else {
                despacharErrorPorDefecto(httpResponse, causaReal);
            }
        }
    }

    /**
     * Intercepta de forma quirurgica excepciones de recurso no encontrado.
     *
     * @param ex excepcion de recurso no encontrado.
     * @return ResponseEntity estructurado con ErrorDetails y codigo 404.
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorDetails> manejarResourceNotFound(ResourceNotFoundException ex) {
        ErrorDetails details = new ErrorDetails(
            Instant.now().toString(),
            ex.getMessage(),
            "El recurso solicitado no fue encontrado en la base de datos.",
            HttpServletResponse.SC_NOT_FOUND
        );
        return ResponseEntity.<ErrorDetails>status(HttpServletResponse.SC_NOT_FOUND).body(details);
    }

    /**
     * Intercepta de forma quirurgica excepciones de reglas de negocio.
     *
     * @param ex excepcion de negocio.
     * @return ResponseEntity estructurado con ErrorDetails y codigo 400.
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorDetails> manejarBusinessException(BusinessException ex) {
        ErrorDetails details = new ErrorDetails(
            Instant.now().toString(),
            ex.getMessage(),
            "Error en la validacion de reglas de negocio.",
            HttpServletResponse.SC_BAD_REQUEST
        );
        return ResponseEntity.<ErrorDetails>status(HttpServletResponse.SC_BAD_REQUEST).body(details);
    }

    /**
     * Intercepta de forma quirurgica excepciones de tiempo de ejecucion generales.
     * Loguea el error interno con traza completa y retorna una respuesta sanitizada.
     *
     * @param ex excepcion general.
     * @return ResponseEntity estructurado con ErrorDetails y codigo 500.
     */
    @ExceptionHandler(Throwable.class)
    public ResponseEntity<ErrorDetails> manejarErrorGeneral(Throwable ex) {
        // Registro de traza de stacktrace completa con severidad critica para soporte interno
        logger.error("Excepción interna no controlada detectada: ", ex);

        // Mensaje generico, opaco y sanitizado para prevenir fuga de informacion sensible (revelacion de tablas o esquema)
        ErrorDetails details = new ErrorDetails(
            Instant.now().toString(),
            "Ocurrió un error inesperado al procesar la solicitud en el servidor.",
            "Error interno de ejecucion del sistema.",
            HttpServletResponse.SC_INTERNAL_SERVER_ERROR
        );
        return ResponseEntity.<ErrorDetails>status(HttpServletResponse.SC_INTERNAL_SERVER_ERROR).body(details);
    }

    private Method buscarManejador(Class<? extends Throwable> tipoExcepcion) {
        Class<?> current = tipoExcepcion;
        while (current != null && Throwable.class.isAssignableFrom(current)) {
            for (Method method : this.getClass().getDeclaredMethods()) {
                if (method.isAnnotationPresent(ExceptionHandler.class)) {
                    ExceptionHandler annotation = method.getAnnotation(ExceptionHandler.class);
                    for (Class<? extends Throwable> targetClass : annotation.value()) {
                        if (targetClass == current) {
                            return method;
                        }
                    }
                }
            }
            current = current.getSuperclass();
        }
        return null;
    }

    private void escribirRespuesta(HttpServletResponse response, ResponseEntity<ErrorDetails> responseEntity) throws IOException {
        response.setStatus(responseEntity.getStatusCode());
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter writer = response.getWriter();
        objectMapper.writeValue(writer, responseEntity.getBody());
        writer.flush();
    }

    private void despacharErrorPorDefecto(HttpServletResponse response, Throwable ex) throws IOException {
        ResponseEntity<ErrorDetails> responseEntity = manejarErrorGeneral(ex);
        escribirRespuesta(response, responseEntity);
    }

    @Override
    public void destroy() {
    }
}
