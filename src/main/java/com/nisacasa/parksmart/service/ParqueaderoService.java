package com.nisacasa.parksmart.service;

import com.nisacasa.parksmart.model.ListaDobleEnlazada;
import com.nisacasa.parksmart.model.Usuario;
import com.nisacasa.parksmart.model.Vehiculo;
import com.nisacasa.parksmart.util.ArchivoUtil;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Servicio central de negocio del parqueadero.
 * Actúa como singleton almacenado en el ServletContext bajo la clave "parqueaderoService".
 *
 * Centraliza:
 *  - La lista doblemente enlazada de vehículos activos
 *  - El historial de salidas
 *  - La gestión de usuarios
 *  - Las tarifas de cobro
 *  - La persistencia en archivos
 */
public class ParqueaderoService {

    public static final String CTX_KEY = "parqueaderoService";

    private final ListaDobleEnlazada<Vehiculo> listaActivos;
    private final List<Vehiculo> historial;
    private final List<Usuario> usuarios;
    private final Map<String, Double> tarifas;
    private int contadorTurno;
    private int capacidadMaxima;
    private String dataDir;

    // Nombres de archivos dentro de dataDir
    private static final String FILE_ACTIVOS   = "vehiculos_activos.csv";
    private static final String FILE_HISTORIAL  = "historial.csv";
    private static final String FILE_TARIFAS    = "tarifas.properties";
    private static final String FILE_USUARIOS   = "usuarios.txt";

    public ParqueaderoService() {
        this.listaActivos    = new ListaDobleEnlazada<>();
        this.historial       = new ArrayList<>();
        this.usuarios        = new ArrayList<>();
        this.tarifas         = new LinkedHashMap<>();
        this.contadorTurno   = 1;
        this.capacidadMaxima = 50;
    }

    // ─── Inicialización y persistencia ──────────────────────────────────────

    public void cargarDesdeArchivos(String dataDir) {
        this.dataDir = dataDir;
        Path dir = Paths.get(dataDir);
        ArchivoUtil.crearDirectorioSiNoExiste(dir);

        // Tarifas
        Map<String, Double> t = ArchivoUtil.leerTarifas(dir.resolve(FILE_TARIFAS));
        tarifas.clear();
        tarifas.putAll(t);
        if (tarifas.containsKey("capacidad.maxima")) {
            capacidadMaxima = tarifas.get("capacidad.maxima").intValue();
        }
        if (tarifas.isEmpty()) {
            setTarifasDefecto();
        }

        // Usuarios — si la lista queda vacía se crea admin por defecto
        List<Usuario> u = ArchivoUtil.leerUsuarios(dir.resolve(FILE_USUARIOS));
        usuarios.clear();
        usuarios.addAll(u);
        if (usuarios.isEmpty()) {
            usuarios.add(new Usuario("admin", "admin123", Usuario.Rol.ADMIN, "Administrador"));
            System.out.println("[ParkSmart] Advertencia: no se encontró usuarios.txt; se creó admin/admin123 por defecto.");
        }

        // Historial
        List<Vehiculo> hist = ArchivoUtil.leerHistorial(dir.resolve(FILE_HISTORIAL));
        historial.clear();
        historial.addAll(hist);

        // Vehículos activos → reconstruye la lista
        List<Vehiculo> activos = ArchivoUtil.leerVehiculos(dir.resolve(FILE_ACTIVOS));
        // resetear la lista
        while (!listaActivos.isEmpty()) listaActivos.eliminarInicio();
        for (Vehiculo v : activos) {
            listaActivos.insertarAlFinal(v);
        }

        // Calcular el mayor número de turno para continuar desde ahí
        for (Vehiculo v : activos) {
            if (v.getNumeroTurno() >= contadorTurno) contadorTurno = v.getNumeroTurno() + 1;
        }
        for (Vehiculo v : hist) {
            if (v.getNumeroTurno() >= contadorTurno) contadorTurno = v.getNumeroTurno() + 1;
        }
    }

    public void persistir() {
        if (dataDir == null) return;
        Path dir = Paths.get(dataDir);
        ArchivoUtil.guardarVehiculos(dir.resolve(FILE_ACTIVOS), listaActivos.listarAdelante());
        ArchivoUtil.guardarHistorial(dir.resolve(FILE_HISTORIAL), historial);
        ArchivoUtil.guardarTarifas(dir.resolve(FILE_TARIFAS), tarifas);
        ArchivoUtil.guardarUsuarios(dir.resolve(FILE_USUARIOS), usuarios);
    }

    // ─── RF1: Ingreso normal (insertarAlFinal) ───────────────────────────────

    public Vehiculo registrarIngresoNormal(String placa, Vehiculo.Tipo tipo,
                                           String propietario, String espacio) {
        validarIngreso(placa);
        Vehiculo v = new Vehiculo(placa, tipo, propietario, espacio, false, null);
        v.setNumeroTurno(contadorTurno++);
        listaActivos.insertarAlFinal(v);
        persistir();
        return v;
    }

    // ─── RF2: Ingreso prioritario (insertarAlInicio) ─────────────────────────

    public Vehiculo registrarIngresoPrioritario(String placa, Vehiculo.Tipo tipo,
                                                String propietario, String espacio,
                                                String motivo) {
        validarIngreso(placa);
        Vehiculo v = new Vehiculo(placa, tipo, propietario, espacio, true, motivo);
        v.setNumeroTurno(contadorTurno++);
        listaActivos.insertarAlInicio(v);
        persistir();
        return v;
    }

    // ─── RF3: Salida del primer vehículo (eliminarInicio) ────────────────────

    public Vehiculo registrarSalidaPrimero(String metodoPago) {
        if (listaActivos.isEmpty()) return null;
        Vehiculo v = listaActivos.eliminarInicio();
        finalizarSalida(v, metodoPago);
        return v;
    }

    // ─── RF4: Salida del último vehículo (eliminarFinal) ─────────────────────

    public Vehiculo registrarSalidaUltimo(String metodoPago) {
        if (listaActivos.isEmpty()) return null;
        Vehiculo v = listaActivos.eliminarFinal();
        finalizarSalida(v, metodoPago);
        return v;
    }

    private void finalizarSalida(Vehiculo v, String metodoPago) {
        v.setHoraSalida(LocalDateTime.now());
        v.setMetodoPago(metodoPago);
        v.setValorCobrado(calcularCobro(v));
        historial.add(v);
        persistir();
    }

    // ─── RF5: Listar activos (listarAdelante) ────────────────────────────────

    public List<Vehiculo> listarActivos() {
        return listaActivos.listarAdelante();
    }

    // ─── RF6: Listar historial reciente (listarAtras sobre historial) ─────────

    public List<Vehiculo> listarRecientes() {
        // El historial se acumula como lista normal; invertimos para mostrar más recientes primero
        List<Vehiculo> resultado = new ArrayList<>(historial);
        Collections.reverse(resultado);
        return resultado;
    }

    // ─── RF7: Buscar por placa ────────────────────────────────────────────────

    public Vehiculo buscarPorPlaca(String placa) {
        if (placa == null) return null;
        String p = placa.toUpperCase().trim();
        return listaActivos.buscar(v -> v.getPlaca().equals(p));
    }

    // ─── RF8: Tarifas ─────────────────────────────────────────────────────────

    public void actualizarTarifas(double tarifaCarro, double tarifaMoto, double tarifaCamioneta,
                                   double minCarro, double minMoto, double minCamioneta,
                                   int capacidad) {
        tarifas.put("tarifa.carro", tarifaCarro);
        tarifas.put("tarifa.moto", tarifaMoto);
        tarifas.put("tarifa.camioneta", tarifaCamioneta);
        tarifas.put("tarifa.minimo.carro", minCarro);
        tarifas.put("tarifa.minimo.moto", minMoto);
        tarifas.put("tarifa.minimo.camioneta", minCamioneta);
        tarifas.put("capacidad.maxima", (double) capacidad);
        this.capacidadMaxima = capacidad;
        persistir();
    }

    // ─── RF9: Reporte ─────────────────────────────────────────────────────────

    public List<Vehiculo> getHistorial() {
        return Collections.unmodifiableList(historial);
    }

    // ─── RF10: Autenticación ──────────────────────────────────────────────────

    public Usuario autenticar(String username, String password) {
        String user = username != null ? username.toLowerCase().trim() : "";
        for (Usuario u : usuarios) {
            if (u.getUsername().equals(user) && u.verificarPassword(password)) {
                return u;
            }
        }
        return null;
    }

    public List<Usuario> listarUsuarios() {
        return Collections.unmodifiableList(usuarios);
    }

    public boolean crearUsuario(String username, String password, Usuario.Rol rol, String nombre) {
        String user = username.toLowerCase().trim();
        for (Usuario u : usuarios) {
            if (u.getUsername().equals(user)) return false; // ya existe
        }
        usuarios.add(new Usuario(user, password, rol, nombre));
        persistir();
        return true;
    }

    public boolean eliminarUsuario(String username) {
        String user = username.toLowerCase().trim();
        return usuarios.removeIf(u -> u.getUsername().equals(user));
    }

    // ─── Cálculo de cobro ─────────────────────────────────────────────────────

    public double calcularCobro(Vehiculo v) {
        long horas = v.getHorasEstadia();
        String tipoKey = "tarifa." + v.getTipo().name().toLowerCase();
        String minKey  = "tarifa.minimo." + v.getTipo().name().toLowerCase();
        double tarifaHora = tarifas.getOrDefault(tipoKey, 3000.0);
        double tarifaMin  = tarifas.getOrDefault(minKey, 1500.0);
        double total = horas * tarifaHora;
        return Math.max(total, tarifaMin);
    }

    // ─── Getters de estado ────────────────────────────────────────────────────

    public int getVehiculosActivos() { return listaActivos.getTamanio(); }
    public int getCapacidadMaxima()  { return capacidadMaxima; }
    public Map<String, Double> getTarifas() { return Collections.unmodifiableMap(tarifas); }
    public Vehiculo getPrimero() { return listaActivos.verPrimero(); }
    public Vehiculo getUltimo()  { return listaActivos.verUltimo(); }
    public boolean hayEspacio()  { return listaActivos.getTamanio() < capacidadMaxima; }

    // ─── Privado ──────────────────────────────────────────────────────────────

    private void validarIngreso(String placa) {
        if (!hayEspacio()) {
            throw new IllegalStateException("El parqueadero está lleno (capacidad: " + capacidadMaxima + ")");
        }
        String p = placa.toUpperCase().trim();
        Vehiculo existe = listaActivos.buscar(v -> v.getPlaca().equals(p));
        if (existe != null) {
            throw new IllegalArgumentException("El vehículo con placa " + p + " ya está en el parqueadero.");
        }
    }

    private void setTarifasDefecto() {
        tarifas.put("tarifa.carro", 3000.0);
        tarifas.put("tarifa.moto", 1500.0);
        tarifas.put("tarifa.camioneta", 4000.0);
        tarifas.put("tarifa.minimo.carro", 1500.0);
        tarifas.put("tarifa.minimo.moto", 1000.0);
        tarifas.put("tarifa.minimo.camioneta", 2000.0);
        tarifas.put("capacidad.maxima", 50.0);
    }
}
