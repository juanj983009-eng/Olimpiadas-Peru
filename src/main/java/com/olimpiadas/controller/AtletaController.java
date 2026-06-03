package com.olimpiadas.controller;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.olimpiadas.dto.AtletaRequestDTO;
import com.olimpiadas.dto.AtletaResponseDTO;
import com.olimpiadas.service.AtletaService;
import com.olimpiadas.service.AtletaServiceImpl;
import com.olimpiadas.exception.BusinessException;
import com.olimpiadas.exception.ResourceNotFoundException;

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
 */
@WebServlet("/api/atletas")
public class AtletaController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private AtletaService atletaService;
    private ObjectMapper objectMapper;

    @Override
    public void init() throws ServletException {
        super.init();
        this.atletaService = new AtletaServiceImpl();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json;charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "POST, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type");

        req.setCharacterEncoding("UTF-8");

        PrintWriter out = resp.getWriter();

        String nombres      = req.getParameter("nombres");
        String apellidos    = req.getParameter("apellidos");
        String disciplina   = req.getParameter("disciplina");
        String categoria    = req.getParameter("categoria");
        String documento    = req.getParameter("documento");
        String delegacion   = req.getParameter("delegacion");

        if (estaVacio(nombres) || estaVacio(apellidos) ||
            estaVacio(disciplina) || estaVacio(categoria) ||
            estaVacio(documento) || estaVacio(delegacion)) {

            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            objectMapper.writeValue(out, new ApiResponse(false, "Todos los campos son obligatorios.", null, null));
            return;
        }

        if (atletaService.existePorDocumento(documento.strip())) {
            resp.setStatus(HttpServletResponse.SC_CONFLICT);
            objectMapper.writeValue(out, new ApiResponse(false, "El documento '" + documento + "' ya esta registrado.", null, null));
            return;
        }

        try {
            AtletaRequestDTO requestDTO = new AtletaRequestDTO(
                nombres, apellidos, disciplina, categoria, documento, delegacion
            );

            boolean exito = atletaService.registrarAtleta(requestDTO);

            if (exito) {
                resp.setStatus(HttpServletResponse.SC_CREATED);
                String nombreCompleto = nombres.strip() + " " + apellidos.strip();
                objectMapper.writeValue(out, new ApiResponse(true, "Atleta registrado con exito.", 1, nombreCompleto));
            } else {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                objectMapper.writeValue(out, new ApiResponse(false, "Error interno al guardar el atleta.", null, null));
            }
        } catch (BusinessException | ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            objectMapper.writeValue(out, new ApiResponse(false, "Error al registrar atleta: " + e.getMessage(), null, null));
        }
        out.flush();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json;charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type");

        PrintWriter out = resp.getWriter();
        String idStr = req.getParameter("id");

        try {
            if (idStr != null && !idStr.isBlank()) {
                int id = Integer.parseInt(idStr);
                AtletaResponseDTO atleta = atletaService.buscarPorId(id);
                resp.setStatus(HttpServletResponse.SC_OK);
                objectMapper.writeValue(out, atleta);
            } else {
                List<AtletaResponseDTO> atletas = atletaService.listarAtletas();
                resp.setStatus(HttpServletResponse.SC_OK);
                objectMapper.writeValue(out, atletas);
            }
        } catch (BusinessException | ResourceNotFoundException e) {
            throw e;
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            objectMapper.writeValue(out, new ApiResponse(false, "El formato del ID es invalido.", null, null));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            objectMapper.writeValue(out, new ApiResponse(false, "Error al procesar solicitud: " + e.getMessage(), null, null));
        }
        out.flush();
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json;charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type");

        PrintWriter out = resp.getWriter();
        String idStr = req.getParameter("id");

        if (idStr == null || idStr.isBlank()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            objectMapper.writeValue(out, new ApiResponse(false, "El parametro 'id' es requerido.", null, null));
            return;
        }

        try {
            int id = Integer.parseInt(idStr);
            AtletaRequestDTO requestDTO = objectMapper.readValue(req.getReader(), AtletaRequestDTO.class);

            if (estaVacio(requestDTO.nombres()) || estaVacio(requestDTO.apellidos()) ||
                estaVacio(requestDTO.disciplina()) || estaVacio(requestDTO.categoria()) ||
                estaVacio(requestDTO.documento()) || estaVacio(requestDTO.delegacion())) {

                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                objectMapper.writeValue(out, new ApiResponse(false, "Todos los campos son obligatorios.", null, null));
                return;
            }

            boolean exito = atletaService.actualizarAtleta(id, requestDTO);
            if (exito) {
                resp.setStatus(HttpServletResponse.SC_OK);
                objectMapper.writeValue(out, new ApiResponse(true, "Atleta actualizado con exito.", id, null));
            } else {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                objectMapper.writeValue(out, new ApiResponse(false, "Error interno al actualizar el atleta.", null, null));
            }
        } catch (BusinessException | ResourceNotFoundException e) {
            throw e;
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            objectMapper.writeValue(out, new ApiResponse(false, "El formato del ID es invalido.", null, null));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            objectMapper.writeValue(out, new ApiResponse(false, "Error al actualizar atleta: " + e.getMessage(), null, null));
        }
        out.flush();
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json;charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type");

        PrintWriter out = resp.getWriter();
        String idStr = req.getParameter("id");

        if (idStr == null || idStr.isBlank()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            objectMapper.writeValue(out, new ApiResponse(false, "El parametro 'id' es requerido.", null, null));
            return;
        }

        try {
            int id = Integer.parseInt(idStr);
            boolean exito = atletaService.eliminarAtleta(id);
            resp.setStatus(HttpServletResponse.SC_OK);
            objectMapper.writeValue(out, new ApiResponse(true, "Atleta eliminado con exito.", id, null));
        } catch (BusinessException | ResourceNotFoundException e) {
            throw e;
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            objectMapper.writeValue(out, new ApiResponse(false, "El formato del ID es invalido.", null, null));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            objectMapper.writeValue(out, new ApiResponse(false, "Error interno al eliminar atleta: " + e.getMessage(), null, null));
        }
        out.flush();
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "POST, GET, PUT, DELETE, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type");
        resp.setStatus(HttpServletResponse.SC_OK);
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
