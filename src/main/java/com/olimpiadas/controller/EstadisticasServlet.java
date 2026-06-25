package com.olimpiadas.controller;

import com.olimpiadas.dto.MedalleroDTO;
import com.olimpiadas.service.MedalleroService;
import com.olimpiadas.util.JsonMapper;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;

/**
 * Servlet API para exponer las estadísticas del medallero en tiempo real.
 */
@WebServlet("/api/estadisticas")
public class EstadisticasServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private MedalleroService medalleroService;

    @Override
    public void init() throws ServletException {
        super.init();
        this.medalleroService = (MedalleroService) getServletContext().getAttribute("medalleroService");
        if (this.medalleroService == null) {
            throw new ServletException("MedalleroService no fue inicializado correctamente en el ServletContext.");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        PrintWriter out = resp.getWriter();

        if ("medallero-oficial".equals(action)) {
            try {
                List<MedalleroDTO> ranking = medalleroService.obtenerRankingOficial();
                resp.setStatus(HttpServletResponse.SC_OK);
                JsonMapper.get().writeValue(out, ranking);
            } catch (SQLException e) {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.write("{\"error\":\"" + e.getMessage() + "\"}");
            }
        } else {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.write("{\"error\":\"Acción no válida o no especificada.\"}");
        }
        out.flush();
    }
}
