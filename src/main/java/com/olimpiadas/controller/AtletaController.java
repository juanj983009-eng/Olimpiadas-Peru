package com.olimpiadas.controller;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.olimpiadas.dto.AtletaRequestDTO;
import com.olimpiadas.dto.AtletaResponseDTO;
import com.olimpiadas.service.AtletaService;
import com.olimpiadas.exception.BusinessException;
import com.olimpiadas.exception.ResourceNotFoundException;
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
 * Controlador API (Servlet) para gestionar el ciclo de vida de los atletas.
 * Recupera sus dependencias del ServletContextListener (IoC Manual).
 * La serialización JSON se delega al singleton centralizado JsonMapper.get().
 */
@WebServlet("/api/atletas")
public class AtletaController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private AtletaService atletaService;

    @Override
    public void init() throws ServletException {
        super.init();
        // Recuperación de la dependencia única a través del ServletContext (IoC Manual)
        this.atletaService = (AtletaService) getServletContext().getAttribute("atletaService");
        if (this.atletaService == null) {
            throw new ServletException("AtletaService no fue inicializado correctamente en el ServletContext.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        req.setCharacterEncoding("UTF-8");

        PrintWriter out = resp.getWriter();

        String nombres    = req.getParameter("nombres");
        String apellidos  = req.getParameter("apellidos");
        String disciplina = req.getParameter("disciplina");
        String categoria  = req.getParameter("categoria");
        String documento  = req.getParameter("documento");
        String paisCodigo = req.getParameter("paisCodigo");

        if (estaVacio(nombres) || estaVacio(apellidos) ||
            estaVacio(disciplina) || estaVacio(categoria) ||
            estaVacio(documento) || estaVacio(paisCodigo)) {

            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonMapper.get().writeValue(out, new ApiResponse(false, "Todos los campos son obligatorios.", null, null));
            return;
        }

        if (atletaService.existePorDocumento(documento.strip())) {
            resp.setStatus(HttpServletResponse.SC_CONFLICT);
            JsonMapper.get().writeValue(out, new ApiResponse(false, "El documento '" + documento + "' ya esta registrado.", null, null));
            return;
        }

        try {
            AtletaRequestDTO requestDTO = new AtletaRequestDTO(
                nombres, apellidos, disciplina, categoria, documento, paisCodigo
            );

            boolean exito = atletaService.registrarAtleta(requestDTO);

            if (exito) {
                resp.setStatus(HttpServletResponse.SC_CREATED);
                String nombreCompleto = nombres.strip() + " " + apellidos.strip();
                JsonMapper.get().writeValue(out, new ApiResponse(true, "Atleta registrado con exito.", 1, nombreCompleto));
            } else {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                JsonMapper.get().writeValue(out, new ApiResponse(false, "Error interno al guardar el atleta.", null, null));
            }
        } catch (BusinessException | ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            // Propagacion de excepcion limpia para evitar fugas de informacion sensible al cliente
            throw new RuntimeException("Error inesperado en controlador al registrar atleta", e);
        }
        out.flush();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        PrintWriter out = resp.getWriter();
        String idStr = req.getParameter("id");
        String disciplina = req.getParameter("disciplina");
        String pais = req.getParameter("pais");

        try {
            if (idStr != null && !idStr.isBlank()) {
                int id = Integer.parseInt(idStr);
                AtletaResponseDTO atleta = atletaService.buscarPorId(id);
                resp.setStatus(HttpServletResponse.SC_OK);
                JsonMapper.get().writeValue(out, atleta);
            } else {
                List<AtletaResponseDTO> atletas = atletaService.listarAtletas(disciplina, pais);
                resp.setStatus(HttpServletResponse.SC_OK);
                JsonMapper.get().writeValue(out, atletas);
            }
        } catch (BusinessException | ResourceNotFoundException e) {
            throw e;
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonMapper.get().writeValue(out, new ApiResponse(false, "El formato del ID es invalido.", null, null));
        } catch (Exception e) {
            // Propagacion de excepcion limpia para evitar fugas de informacion sensible al cliente
            throw new RuntimeException("Error inesperado en controlador al procesar consulta de atleta", e);
        }
        out.flush();
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        PrintWriter out = resp.getWriter();
        String idStr = req.getParameter("id");

        if (idStr == null || idStr.isBlank()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonMapper.get().writeValue(out, new ApiResponse(false, "El parametro 'id' es requerido.", null, null));
            return;
        }

        try {
            int id = Integer.parseInt(idStr);
            AtletaRequestDTO requestDTO = JsonMapper.get().readValue(req.getReader(), AtletaRequestDTO.class);

            if (estaVacio(requestDTO.nombres()) || estaVacio(requestDTO.apellidos()) ||
                estaVacio(requestDTO.disciplina()) || estaVacio(requestDTO.categoria()) ||
                estaVacio(requestDTO.documento()) || estaVacio(requestDTO.paisCodigo())) {

                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                JsonMapper.get().writeValue(out, new ApiResponse(false, "Todos los campos son obligatorios.", null, null));
                return;
            }

            boolean exito = atletaService.actualizarAtleta(id, requestDTO);
            if (exito) {
                resp.setStatus(HttpServletResponse.SC_OK);
                JsonMapper.get().writeValue(out, new ApiResponse(true, "Atleta actualizado con exito.", id, null));
            } else {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                JsonMapper.get().writeValue(out, new ApiResponse(false, "Error interno al actualizar el atleta.", null, null));
            }
        } catch (BusinessException | ResourceNotFoundException e) {
            throw e;
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonMapper.get().writeValue(out, new ApiResponse(false, "El formato del ID es invalido.", null, null));
        } catch (Exception e) {
            // Propagacion de excepcion limpia para evitar fugas de informacion sensible al cliente
            throw new RuntimeException("Error inesperado en controlador al actualizar atleta", e);
        }
        out.flush();
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        PrintWriter out = resp.getWriter();
        String idStr = req.getParameter("id");

        if (idStr == null || idStr.isBlank()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonMapper.get().writeValue(out, new ApiResponse(false, "El parametro 'id' es requerido.", null, null));
            return;
        }

        try {
            int id = Integer.parseInt(idStr);
            boolean exito = atletaService.eliminarAtleta(id);
            resp.setStatus(HttpServletResponse.SC_OK);
            JsonMapper.get().writeValue(out, new ApiResponse(true, "Atleta eliminado con exito.", id, null));
        } catch (BusinessException | ResourceNotFoundException e) {
            throw e;
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonMapper.get().writeValue(out, new ApiResponse(false, "El formato del ID es invalido.", null, null));
        } catch (Exception e) {
            // Propagacion de excepcion limpia para evitar fugas de informacion sensible al cliente
            throw new RuntimeException("Error inesperado en controlador al eliminar atleta", e);
        }
        out.flush();
    }

    private boolean estaVacio(String valor) {
        return valor == null || valor.isBlank();
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private record ApiResponse(
        boolean exito,
        String mensaje,
        Integer id,
        String atleta
    ) {}
}
