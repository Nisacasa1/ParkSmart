package com.nisacasa.parksmart.listener;

import com.nisacasa.parksmart.service.ParqueaderoService;
import com.nisacasa.parksmart.util.ArchivoUtil;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import java.io.InputStream;
import java.nio.file.Paths;

/**
 * Listener del ciclo de vida de la aplicación web.
 * Inicializa el ParqueaderoService al arrancar Tomcat y persiste datos al apagar.
 * Registrado solo en web.xml (sin @WebListener para evitar doble-registro).
 */
public class AppContextListener implements ServletContextListener {

    /** Directorio de datos en tiempo de ejecución (ephemeral en Render, persiste en local). */
    private static final String DATA_DIR = System.getProperty("java.io.tmpdir") + "/parksmart";

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext ctx = sce.getServletContext();
        ctx.log("[ParkSmart] Inicializando sistema...");

        // Copiar tarifas solo si no existen; usuarios siempre se actualiza desde el WAR
        copiarSemillaForzado(ctx, "WEB-INF/data/usuarios.txt",       DATA_DIR + "/usuarios.txt");
        copiarSemilla(ctx,        "WEB-INF/data/tarifas.properties", DATA_DIR + "/tarifas.properties");

        // Crear e inicializar el servicio
        ParqueaderoService service = new ParqueaderoService();
        service.cargarDesdeArchivos(DATA_DIR);

        ctx.setAttribute(ParqueaderoService.CTX_KEY, service);
        ctx.log("[ParkSmart] Sistema listo. Data dir: " + DATA_DIR);
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        ParqueaderoService service = (ParqueaderoService)
                sce.getServletContext().getAttribute(ParqueaderoService.CTX_KEY);
        if (service != null) {
            service.persistir();
            sce.getServletContext().log("[ParkSmart] Estado persistido. Sistema detenido.");
        }
    }

    /** Copia solo si el archivo destino no existe aún (para tarifas, etc.). */
    private void copiarSemilla(ServletContext ctx, String recurso, String destino) {
        try (InputStream is = ctx.getResourceAsStream("/" + recurso)) {
            if (is != null) {
                ArchivoUtil.copiarRecursoSiNoExiste(is, Paths.get(destino));
            }
        } catch (Exception e) {
            ctx.log("[ParkSmart] Advertencia copiando semilla " + recurso + ": " + e.getMessage());
        }
    }

    /** Siempre sobreescribe el destino desde el WAR (para que el hash del admin nunca quede obsoleto). */
    private void copiarSemillaForzado(ServletContext ctx, String recurso, String destino) {
        try (InputStream is = ctx.getResourceAsStream("/" + recurso)) {
            if (is != null) {
                ArchivoUtil.crearDirectorioSiNoExiste(Paths.get(destino).getParent());
                java.nio.file.Files.copy(is, Paths.get(destino),
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception e) {
            ctx.log("[ParkSmart] Advertencia copiando semilla forzado " + recurso + ": " + e.getMessage());
        }
    }
}
