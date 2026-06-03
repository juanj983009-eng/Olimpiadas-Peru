package com.olimpiadas.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Map;

/**
 * Enrutador seguro de vistas HTML protegidas bajo {@code /WEB-INF/views/}.
 *
 * <p>Intercepta rutas semánticas limpias y despacha internamente la vista correspondiente
 * mediante {@link jakarta.servlet.RequestDispatcher#forward}, evitando la exposición directa
 * de los recursos al cliente y neutralizando el HTTP 404 nativo de Tomcat.</p>
 *
 * @author Juan Parra
 * @version 2.0.0
 */
@WebServlet(
    name        = "ViewController",
    urlPatterns = { "/atletas", "/resultados", "/estadisticas", "/registro" }
)
public class ViewController extends HttpServlet {

    private static final long serialVersionUID = 2L;

    private static final Logger LOG = LoggerFactory.getLogger(ViewController.class);

    /** Mapa inmutable de ruta semántica → recurso protegido bajo WEB-INF. */
    private static final Map<String, String> ROUTE_MAP = Map.of(
        "/atletas",      "/WEB-INF/views/atletas.html",
        "/resultados",   "/WEB-INF/views/resultados.html",
        "/estadisticas", "/WEB-INF/views/estadisticas.html",
        "/registro",     "/WEB-INF/views/registro.html"
    );

    /**
     * Resuelve la ruta solicitada y despacha internamente la vista HTML protegida.
     *
     * @param req  solicitud HTTP entrante
     * @param resp respuesta HTTP saliente
     * @throws ServletException si el dispatcher falla internamente
     * @throws IOException      si ocurre un error de E/S durante el forward
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        final String path     = req.getServletPath();
        final String viewPath = ROUTE_MAP.get(path);

        if (viewPath == null) {
            LOG.warn("Ruta no registrada en ViewController: {}", path);
            resp.sendError(HttpServletResponse.SC_NOT_FOUND,
                           "El recurso solicitado no existe en este servidor.");
            return;
        }

        resp.setContentType("text/html;charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");

        LOG.debug("Despachando vista: {} → {}", path, viewPath);
        req.getRequestDispatcher(viewPath).forward(req, resp);
    }
}
