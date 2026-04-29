package com.nisacasa.parksmart.util;

import com.nisacasa.parksmart.model.Usuario;
import com.nisacasa.parksmart.model.Vehiculo;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Utilidades de lectura y escritura de archivos para persistencia del sistema.
 * Todos los métodos son estáticos. Los archivos usan UTF-8 y separador '|' en CSV.
 */
public class ArchivoUtil {

    private static final DateTimeFormatter FMT_DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter FMT_D  = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // ─── Vehículos activos ───────────────────────────────────────────────────

    public static List<Vehiculo> leerVehiculos(Path archivo) {
        List<Vehiculo> lista = new ArrayList<>();
        if (!Files.exists(archivo)) return lista;
        try (BufferedReader br = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = br.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) continue;
                Vehiculo v = Vehiculo.fromCSV(linea);
                if (v != null) lista.add(v);
            }
        } catch (IOException e) {
            System.err.println("[ArchivoUtil] Error leyendo vehículos: " + e.getMessage());
        }
        return lista;
    }

    public static void guardarVehiculos(Path archivo, List<Vehiculo> vehiculos) {
        try {
            crearDirectorioSiNoExiste(archivo.getParent());
            try (BufferedWriter bw = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
                for (Vehiculo v : vehiculos) {
                    bw.write(v.toCSV());
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("[ArchivoUtil] Error guardando vehículos: " + e.getMessage());
        }
    }

    // ─── Historial ───────────────────────────────────────────────────────────

    public static List<Vehiculo> leerHistorial(Path archivo) {
        return leerVehiculos(archivo);
    }

    public static void guardarHistorial(Path archivo, List<Vehiculo> historial) {
        guardarVehiculos(archivo, historial);
    }

    // ─── Tarifas ─────────────────────────────────────────────────────────────

    public static Map<String, Double> leerTarifas(Path archivo) {
        Map<String, Double> tarifas = new LinkedHashMap<>();
        if (!Files.exists(archivo)) return tarifas;
        try (BufferedReader br = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = br.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) continue;
                String[] partes = linea.split("=", 2);
                if (partes.length == 2) {
                    try {
                        tarifas.put(partes[0].trim(), Double.parseDouble(partes[1].trim()));
                    } catch (NumberFormatException ignored) {}
                }
            }
        } catch (IOException e) {
            System.err.println("[ArchivoUtil] Error leyendo tarifas: " + e.getMessage());
        }
        return tarifas;
    }

    public static void guardarTarifas(Path archivo, Map<String, Double> tarifas) {
        try {
            crearDirectorioSiNoExiste(archivo.getParent());
            try (BufferedWriter bw = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
                for (Map.Entry<String, Double> e : tarifas.entrySet()) {
                    bw.write(e.getKey() + "=" + e.getValue());
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("[ArchivoUtil] Error guardando tarifas: " + e.getMessage());
        }
    }

    // ─── Usuarios ────────────────────────────────────────────────────────────

    public static List<Usuario> leerUsuarios(Path archivo) {
        List<Usuario> lista = new ArrayList<>();
        if (!Files.exists(archivo)) return lista;
        try (BufferedReader br = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = br.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) continue;
                Usuario u = Usuario.fromLine(linea);
                if (u != null) lista.add(u);
            }
        } catch (IOException e) {
            System.err.println("[ArchivoUtil] Error leyendo usuarios: " + e.getMessage());
        }
        return lista;
    }

    public static void guardarUsuarios(Path archivo, List<Usuario> usuarios) {
        try {
            crearDirectorioSiNoExiste(archivo.getParent());
            try (BufferedWriter bw = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
                for (Usuario u : usuarios) {
                    bw.write(u.toLine());
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("[ArchivoUtil] Error guardando usuarios: " + e.getMessage());
        }
    }

    // ─── Reporte ─────────────────────────────────────────────────────────────

    public static String generarTextoReporte(List<Vehiculo> historial,
                                              LocalDate desde, LocalDate hasta) {
        StringBuilder sb = new StringBuilder();
        sb.append("=============================================================\n");
        sb.append("          REPORTE DE OPERACIONES - PARKSMART\n");
        sb.append("=============================================================\n");
        sb.append("Período: ").append(desde.format(FMT_D))
          .append(" al ").append(hasta.format(FMT_D)).append("\n");
        sb.append("Generado: ").append(java.time.LocalDateTime.now().format(FMT_DT)).append("\n");
        sb.append("-------------------------------------------------------------\n\n");

        List<Vehiculo> filtrados = new ArrayList<>();
        for (Vehiculo v : historial) {
            if (v.getHoraSalida() != null) {
                LocalDate fechaSalida = v.getHoraSalida().toLocalDate();
                if (!fechaSalida.isBefore(desde) && !fechaSalida.isAfter(hasta)) {
                    filtrados.add(v);
                }
            }
        }

        int totalVehiculos = filtrados.size();
        double ingresoTotal = 0;
        long maxMinutos = 0;
        Vehiculo maxEstadia = null;
        Map<String, Integer> porTipo = new LinkedHashMap<>();
        porTipo.put("CARRO", 0);
        porTipo.put("MOTO", 0);
        porTipo.put("CAMIONETA", 0);

        for (Vehiculo v : filtrados) {
            ingresoTotal += v.getValorCobrado();
            long min = v.getMinutosEstadia();
            if (min > maxMinutos) {
                maxMinutos = min;
                maxEstadia = v;
            }
            String tipo = v.getTipo().name();
            porTipo.put(tipo, porTipo.getOrDefault(tipo, 0) + 1);
        }

        sb.append("RESUMEN\n");
        sb.append("-------\n");
        sb.append(String.format("Total vehículos atendidos : %d%n", totalVehiculos));
        sb.append(String.format("Ingresos totales          : $%.0f%n", ingresoTotal));
        if (maxEstadia != null) {
            sb.append(String.format("Mayor estadía             : %s (%d min)%n",
                    maxEstadia.getPlaca(), maxMinutos));
        }
        sb.append("\nDISTRIBUCIÓN POR TIPO\n");
        sb.append("---------------------\n");
        for (Map.Entry<String, Integer> e : porTipo.entrySet()) {
            sb.append(String.format("  %-12s : %d%n", e.getKey(), e.getValue()));
        }

        sb.append("\nLISTA DE TRANSACCIONES\n");
        sb.append("----------------------\n");
        sb.append(String.format("%-4s %-10s %-10s %-20s %-20s %10s%n",
                "#", "PLACA", "TIPO", "INGRESO", "SALIDA", "VALOR"));
        sb.append("-".repeat(80)).append("\n");
        int i = 1;
        for (Vehiculo v : filtrados) {
            sb.append(String.format("%-4d %-10s %-10s %-20s %-20s %10.0f%n",
                    i++,
                    v.getPlaca(),
                    v.getTipo().name(),
                    v.getHoraIngresoFormateada(),
                    v.getHoraSalidaFormateada(),
                    v.getValorCobrado()));
        }

        sb.append("\n=============================================================\n");
        sb.append("                    FIN DEL REPORTE\n");
        sb.append("=============================================================\n");
        return sb.toString();
    }

    // ─── Utilidad ────────────────────────────────────────────────────────────

    public static void crearDirectorioSiNoExiste(Path dir) {
        if (dir != null && !Files.exists(dir)) {
            try {
                Files.createDirectories(dir);
            } catch (IOException e) {
                System.err.println("[ArchivoUtil] Error creando directorio: " + e.getMessage());
            }
        }
    }

    /** Copia un recurso del classpath a una ruta destino si no existe aún. */
    public static void copiarRecursoSiNoExiste(InputStream origen, Path destino) {
        if (Files.exists(destino)) return;
        try {
            crearDirectorioSiNoExiste(destino.getParent());
            Files.copy(origen, destino, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.err.println("[ArchivoUtil] Error copiando recurso a " + destino + ": " + e.getMessage());
        }
    }
}
