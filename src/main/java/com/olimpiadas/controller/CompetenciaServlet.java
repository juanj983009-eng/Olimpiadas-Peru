package com.olimpiadas.controller;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.JsonNode;
import com.olimpiadas.dto.CompetenciaResponseDTO;
import com.olimpiadas.model.Competencia;
import com.olimpiadas.service.CompetenciaService;
import com.olimpiadas.util.JsonMapper;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Controlador API REST para la gestion del cronograma de competencias.
 * Atiende los verbos GET (listado), POST (registro) y PUT (finalizacion con podio).
 * Toda serializacion JSON se delega al singleton centralizado JsonMapper.get().
 */
@WebServlet("/api/competencias")
public class CompetenciaServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    /**
     * Zona horaria oficial del sistema (Peru, UTC-5).
     * Ancla LocalDateTime.now() a la misma referencia horaria que el cliente,
     * previniendo el desfase de 5 horas entre el contenedor Docker (UTC) y Lima.
     */
    private static final ZoneId ZONA_HORARIA_PERU = ZoneId.of("America/Lima");

    /** Formato ISO-8601 sin segundos, emitido por inputs datetime-local del navegador. */
    private static final DateTimeFormatter FORMATTER_SIN_SEGUNDOS = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    /** Formato ISO-8601 con segundos (fallback si el cliente envia la cadena completa). */
    private static final DateTimeFormatter FORMATTER_CON_SEGUNDOS = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private CompetenciaService competenciaService;

    @Override
    public void init() throws ServletException {
        super.init();
        // Recuperacion de la dependencia unica a traves del ServletContext (IoC Manual)
        this.competenciaService = (CompetenciaService) getServletContext().getAttribute("competenciaService");
        if (this.competenciaService == null) {
            throw new ServletException("CompetenciaService no fue inicializado correctamente en el ServletContext.");
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/competencias  ->  Listado completo del cronograma
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        PrintWriter out = resp.getWriter();

        String action = req.getParameter("action");
        if ("banner-metrics".equals(action)) {
            try {
                java.util.Map<String, Integer> metrics = competenciaService.obtenerMetricasBanner();
                resp.setStatus(HttpServletResponse.SC_OK);
                JsonMapper.get().writeValue(out, metrics);
            } catch (SQLException e) {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                JsonMapper.get().writeValue(out, new ApiResponse(false, "Error al consultar las metricas del banner: " + e.getMessage(), null));
            }
            out.flush();
            return;
        }

        List<CompetenciaResponseDTO> competencias = competenciaService.listarTodas();
        resp.setStatus(HttpServletResponse.SC_OK);
        JsonMapper.get().writeValue(out, competencias);
        out.flush();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // POST /api/competencias  ->  Registro de nueva competencia
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        req.setCharacterEncoding("UTF-8");

        PrintWriter out = resp.getWriter();

        JsonNode body;
        try {
            body = JsonMapper.get().readTree(req.getReader());
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonMapper.get().writeValue(out, new ApiResponse(false, "El cuerpo de la peticion no es JSON valido.", null));
            return;
        }

        // Extraccion con estrategia Fail-Fast
        String disciplina = leerTexto(body, "disciplina");
        String evento     = leerTexto(body, "evento");
        String fase       = leerTexto(body, "fase");
        String fechaHoraStr = leerTexto(body, "fechaHora");
        String lugar      = leerTexto(body, "lugar");

        if (estaVacio(disciplina) || estaVacio(evento) || estaVacio(fase)
                || estaVacio(fechaHoraStr) || estaVacio(lugar)) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonMapper.get().writeValue(out, new ApiResponse(false,
                "Los campos disciplina, evento, fase, fechaHora y lugar son obligatorios.", null));
            return;
        }

        // Parseo con fallback: primero sin segundos (formato datetime-local), luego con segundos
        LocalDateTime fechaHora = parsearFechaHora(fechaHoraStr.trim());
        if (fechaHora == null) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonMapper.get().writeValue(out, new ApiResponse(false,
                "El formato de fechaHora es invalido. Se esperaba: yyyy-MM-ddTHH:mm o yyyy-MM-ddTHH:mm:ss", null));
            return;
        }

        // Regla de negocio cronologica: el servidor es la unica fuente de verdad del estado
        String estadoCalculado = calcularEstadoCronologico(fechaHora);

        Competencia competencia = new Competencia(
            disciplina.trim(), evento.trim(), fase.trim(),
            fechaHora, lugar.trim(), estadoCalculado
        );

        try {
            competenciaService.registrarCompetencia(competencia);
            resp.setStatus(HttpServletResponse.SC_CREATED);
            JsonMapper.get().writeValue(out, new ApiResponse(true,
                "Competencia '" + evento.trim() + "' registrada con estado: " + estadoCalculado, null));
        } catch (SQLException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            JsonMapper.get().writeValue(out, new ApiResponse(false,
                "Error interno al registrar la competencia.", null));
        }
        out.flush();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // PUT /api/competencias  ->  Finalizacion con asignacion de podio olimpico
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        PrintWriter out = resp.getWriter();

        JsonNode body;
        try {
            body = JsonMapper.get().readTree(req.getReader());
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonMapper.get().writeValue(out, new ApiResponse(false, "El cuerpo de la peticion no es JSON valido.", null));
            return;
        }

        // Extraccion de IDs con estrategia Fail-Fast
        Integer competenciaId = leerEntero(body, "competenciaId");
        Integer oroId         = leerEntero(body, "oroId");
        Integer plataId       = leerEntero(body, "plataId");
        Integer bronceId      = leerEntero(body, "bronceId");

        if (competenciaId == null || oroId == null || plataId == null || bronceId == null) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonMapper.get().writeValue(out, new ApiResponse(false,
                "Los campos competenciaId, oroId, plataId y bronceId son obligatorios y deben ser enteros.", null));
            return;
        }

        if (oroId.equals(plataId) || oroId.equals(bronceId) || plataId.equals(bronceId)) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonMapper.get().writeValue(out, new ApiResponse(false,
                "Los tres atletas del podio deben ser diferentes.", null));
            return;
        }

        try {
            competenciaService.finalizarCompetencia(competenciaId, oroId, plataId, bronceId);
            resp.setStatus(HttpServletResponse.SC_OK);
            JsonMapper.get().writeValue(out, new ApiResponse(true,
                "Competencia ID " + competenciaId + " finalizada con exito.", competenciaId));
        } catch (SQLException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            JsonMapper.get().writeValue(out, new ApiResponse(false,
                "Error interno al finalizar la competencia: " + e.getMessage(), null));
        }
        out.flush();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Utilidades privadas
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Intenta parsear la cadena de fecha/hora con dos formatos:
     * primero sin segundos (input datetime-local del navegador),
     * luego con segundos como fallback. Retorna null si ambos fallan.
     */
    private LocalDateTime parsearFechaHora(String fechaHoraStr) {
        try {
            return LocalDateTime.parse(fechaHoraStr, FORMATTER_SIN_SEGUNDOS);
        } catch (DateTimeParseException ignored) {
            // intento con formato alternativo
        }
        try {
            return LocalDateTime.parse(fechaHoraStr, FORMATTER_CON_SEGUNDOS);
        } catch (DateTimeParseException ignored) {
            return null;
        }
    }

    /**
     * Determina el estado de una competencia comparando su fechaHora contra el instante actual.
     * Regla de negocio (ventana de duracion estandar: 2 horas):
     *   - EN_VIVO   : el evento ya inicio (o coincide en segundo exacto) y no han transcurrido mas de 2 horas.
     *   - FINALIZADO: han transcurrido las 2 horas completas desde el inicio del evento.
     *   - PROGRAMADO: cualquier escenario previo al inicio del evento.
     *
     * El null-guard previene NPE en flujos donde fechaHora no sea obligatorio.
     *
     * @param fechaEvento timestamp del inicio del evento.
     * @return el literal de estado correspondiente.
     */
    /**
     * Determina el estado de una competencia comparando su fechaHora contra el instante actual.
     *
     * NOTA CRITICA: Se usa ZoneId America/Lima para obtener la hora local del servidor
     * y evitar el desfase de 5 horas entre el contenedor Docker (UTC) y la hora del cliente.
     *
     * Regla de negocio (ventana de duracion estandar: 2 horas):
     *   - EN_VIVO   : el evento ya inicio (o es exactamente ahora) y no han pasado 2 horas.
     *   - FINALIZADO: la hora actual supera estrictamente inicio + 2 horas.
     *   - PROGRAMADO: cualquier escenario previo al inicio.
     *
     * @param fechaEvento timestamp del inicio del evento (en hora de Lima).
     * @return literal de estado correspondiente.
     */
    private String calcularEstadoCronologico(LocalDateTime fechaEvento) {
        if (fechaEvento == null) return "PROGRAMADO";

        // Hora actual en Lima (UTC-5) — misma referencia que el cliente del navegador
        LocalDateTime ahora = LocalDateTime.now(ZONA_HORARIA_PERU);

        // Condicion 1: ya inicio (o coincide) y la ventana de 2 horas aun no expiro
        if ((fechaEvento.isBefore(ahora) || fechaEvento.isEqual(ahora))
                && fechaEvento.plusHours(2).isAfter(ahora)) {
            return "EN_VIVO";
        }

        // Condicion 2: el evento solo pasa a FINALIZADO si ya transcurrieron las 2 horas completas
        if (ahora.isAfter(fechaEvento.plusHours(2))) {
            return "FINALIZADO";
        }

        // Condicion 3: evento futuro — mantener como PROGRAMADO
        return "PROGRAMADO";
    }

    private String leerTexto(JsonNode node, String campo) {
        JsonNode nodo = node.get(campo);
        return (nodo == null || nodo.isNull()) ? null : nodo.asText();
    }

    private Integer leerEntero(JsonNode node, String campo) {
        JsonNode nodo = node.get(campo);
        if (nodo == null || nodo.isNull() || !nodo.isNumber()) return null;
        return nodo.asInt();
    }

    private boolean estaVacio(String valor) {
        return valor == null || valor.isBlank();
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private record ApiResponse(boolean exito, String mensaje, Integer id) {}
}
