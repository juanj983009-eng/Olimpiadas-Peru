package com.olimpiadas.controller;

import com.olimpiadas.dto.PaisResponseDTO;
import com.olimpiadas.service.PaisService;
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
 * Controlador API (Servlet) para obtener la lista de paises registrados en el catalogo.
 * Recupera sus dependencias del ServletContextListener (IoC Manual) y delega
 * la gestion de excepciones al interceptor global.
 * La serialización JSON se delega al singleton centralizado JsonMapper.get().
 */
@WebServlet("/api/paises")
public class PaisServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private PaisService paisService;

    @Override
    public void init() throws ServletException {
        super.init();
        // Recuperación de la dependencia única a través del ServletContext (IoC Manual)
        this.paisService = (PaisService) getServletContext().getAttribute("paisService");
        if (this.paisService == null) {
            throw new ServletException("PaisService no fue inicializado correctamente en el ServletContext.");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        PrintWriter out = resp.getWriter();

        // Se propaga cualquier excepcion para ser homogeneizada por el GlobalExceptionHandler
        List<PaisResponseDTO> paises = paisService.listarTodos();
        resp.setStatus(HttpServletResponse.SC_OK);
        JsonMapper.get().writeValue(out, paises);
        out.flush();
    }
}
