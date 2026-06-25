package com.olimpiadas.controller;

import com.olimpiadas.dto.MedalleroResponseDTO;
import com.olimpiadas.service.MedalleroService;
import com.olimpiadas.util.JsonMapper;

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
 * Recupera sus dependencias del ServletContextListener (IoC Manual) y delega
 * la gestion de excepciones al interceptor global.
 * La serialización JSON se delega al singleton centralizado JsonMapper.get().
 */
@WebServlet("/api/medallero")
public class MedalleroServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private MedalleroService medalleroService;

    @Override
    public void init() throws ServletException {
        super.init();
        // Recuperación de la dependencia única a través del ServletContext (IoC Manual)
        this.medalleroService = (MedalleroService) getServletContext().getAttribute("medalleroService");
        if (this.medalleroService == null) {
            throw new ServletException("MedalleroService no fue inicializado correctamente en el ServletContext.");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        PrintWriter out = resp.getWriter();

        // Se propaga cualquier excepción libremente para ser interceptada y homogeneizada
        // de forma centralizada por el WebFilter GlobalExceptionHandler
        List<MedalleroResponseDTO> medallero = medalleroService.obtenerMedallero();
        resp.setStatus(HttpServletResponse.SC_OK);
        JsonMapper.get().writeValue(out, medallero);
        out.flush();
    }
}
