package com.olimpiadas.config;

import com.olimpiadas.dao.AtletaDAO;
import com.olimpiadas.dao.AtletaDAOImpl;
import com.olimpiadas.dao.MedalleroDAO;
import com.olimpiadas.dao.MedalleroDAOImpl;
import com.olimpiadas.dao.PaisDAO;
import com.olimpiadas.dao.PaisDAOImpl;
import com.olimpiadas.dao.CompetenciaDAO;
import com.olimpiadas.dao.CompetenciaDAOImpl;
import com.olimpiadas.service.AtletaService;
import com.olimpiadas.service.AtletaServiceImpl;
import com.olimpiadas.service.MedalleroService;
import com.olimpiadas.service.MedalleroServiceImpl;
import com.olimpiadas.service.PaisService;
import com.olimpiadas.service.PaisServiceImpl;
import com.olimpiadas.service.CompetenciaService;
import com.olimpiadas.service.CompetenciaServiceImpl;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/**
 * Contenedor IoC manual que gestiona el ciclo de vida e inyeccion de dependencias
 * de los DAOs y servicios de la aplicacion en el ambito del ServletContext.
 */
@WebListener
public class AppServletContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        // Instanciacion unica de los componentes de acceso a datos (DAO)
        AtletaDAO atletaDAO = new AtletaDAOImpl();
        MedalleroDAO medalleroDAO = new MedalleroDAOImpl();
        PaisDAO paisDAO = new PaisDAOImpl();
        CompetenciaDAO competenciaDAO = new CompetenciaDAOImpl();

        // Inyeccion de dependencias via constructores parametrizados
        AtletaService atletaService = new AtletaServiceImpl(atletaDAO);
        MedalleroService medalleroService = new MedalleroServiceImpl(medalleroDAO);
        PaisService paisService = new PaisServiceImpl(paisDAO);
        CompetenciaService competenciaService = new CompetenciaServiceImpl(competenciaDAO);

        // Registro de los servicios en el contexto de la aplicacion
        sce.getServletContext().setAttribute("atletaService", atletaService);
        sce.getServletContext().setAttribute("medalleroService", medalleroService);
        sce.getServletContext().setAttribute("paisService", paisService);
        sce.getServletContext().setAttribute("competenciaService", competenciaService);
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // Cierre limpio de los recursos del pool de conexiones HikariCP
        HikariCPDataSource.shutdown();
    }
}
