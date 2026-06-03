package com.olimpiadas.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.olimpiadas.dto.MedalleroResponseDTO;
import com.olimpiadas.service.MedalleroService;
import com.olimpiadas.service.MedalleroServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * Controlador API (Servlet) para consultar el medallero oficial de las Olimpiadas.
 */
@WebServlet("/api/medallero")
public class MedalleroServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerFactory.getLogger(MedalleroServlet.class);

    private MedalleroService medalleroService;
    private ObjectMapper objectMapper;

    @Override
    public void init() throws ServletException {
        super.init();
        this.medalleroService = new MedalleroServiceImpl();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json;charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "GET, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type");

        PrintWriter out = resp.getWriter();

        try {
            List<MedalleroResponseDTO> medallero = medalleroService.obtenerMedallero();
            resp.setStatus(HttpServletResponse.SC_OK);
            objectMapper.writeValue(out, medallero);
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"exito\":false,\"mensaje\":\"Error al obtener medallero: " + e.getMessage() + "\"}");
            logger.error("[MedalleroServlet] Error en doGet: {}", e.getMessage(), e);
        }
        out.flush();
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "GET, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type");
        resp.setStatus(HttpServletResponse.SC_OK);
    }
}
