package com.nisacasa.parksmart.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Representa un vehículo dentro del sistema ParkSmart.
 * Contiene la información de ingreso, estadía y salida.
 */
public class Vehiculo {

    public enum Tipo { CARRO, MOTO, CAMIONETA }

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private String placa;
    private Tipo tipo;
    private String propietario;
    private String espacioAsignado;
    private LocalDateTime horaIngreso;
    private boolean esPrioritario;
    private String motivoPrioridad;
    private int numeroTurno;
    private String metodoPago;
    private LocalDateTime horaSalida;
    private double valorCobrado;

    public Vehiculo() {}

    public Vehiculo(String placa, Tipo tipo, String propietario, String espacioAsignado,
                    boolean esPrioritario, String motivoPrioridad) {
        this.placa = placa.toUpperCase().trim();
        this.tipo = tipo;
        this.propietario = propietario;
        this.espacioAsignado = espacioAsignado;
        this.esPrioritario = esPrioritario;
        this.motivoPrioridad = motivoPrioridad;
        this.horaIngreso = LocalDateTime.now();
    }

    /** Serializa el vehículo a una línea CSV. */
    public String toCSV() {
        return String.join("|",
                placa,
                tipo.name(),
                safe(propietario),
                safe(espacioAsignado),
                horaIngreso != null ? horaIngreso.format(FMT) : "",
                String.valueOf(esPrioritario),
                safe(motivoPrioridad),
                String.valueOf(numeroTurno),
                safe(metodoPago),
                horaSalida != null ? horaSalida.format(FMT) : "",
                String.valueOf(valorCobrado)
        );
    }

    /** Deserializa un vehículo desde una línea CSV. */
    public static Vehiculo fromCSV(String linea) {
        if (linea == null || linea.trim().isEmpty()) return null;
        String[] p = linea.split("\\|", -1);
        if (p.length < 11) return null;
        Vehiculo v = new Vehiculo();
        v.placa = p[0];
        v.tipo = Tipo.valueOf(p[1]);
        v.propietario = p[2];
        v.espacioAsignado = p[3];
        v.horaIngreso = p[4].isEmpty() ? null : LocalDateTime.parse(p[4], FMT);
        v.esPrioritario = Boolean.parseBoolean(p[5]);
        v.motivoPrioridad = p[6];
        v.numeroTurno = parseInt(p[7]);
        v.metodoPago = p[8];
        v.horaSalida = p[9].isEmpty() ? null : LocalDateTime.parse(p[9], FMT);
        v.valorCobrado = parseDouble(p[10]);
        return v;
    }

    /** Minutos de estadía desde el ingreso hasta ahora (o hasta la salida si ya salió). */
    public long getMinutosEstadia() {
        LocalDateTime fin = horaSalida != null ? horaSalida : LocalDateTime.now();
        return java.time.Duration.between(horaIngreso, fin).toMinutes();
    }

    /** Horas de estadía (redondeado hacia arriba, mínimo 1). */
    public long getHorasEstadia() {
        long minutos = getMinutosEstadia();
        return Math.max(1, (long) Math.ceil(minutos / 60.0));
    }

    /** Representación legible para tiquetes/comprobantes. */
    public String getTipoLabel() {
        switch (tipo) {
            case CARRO: return "Carro";
            case MOTO: return "Moto";
            case CAMIONETA: return "Camioneta";
            default: return tipo.name();
        }
    }

    private static String safe(String s) { return s != null ? s : ""; }
    private static int parseInt(String s) {
        try { return Integer.parseInt(s); } catch (Exception e) { return 0; }
    }
    private static double parseDouble(String s) {
        try { return Double.parseDouble(s); } catch (Exception e) { return 0.0; }
    }

    // ─── Getters y Setters ───────────────────────────────────────────────────

    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa != null ? placa.toUpperCase().trim() : null; }

    public Tipo getTipo() { return tipo; }
    public void setTipo(Tipo tipo) { this.tipo = tipo; }

    public String getPropietario() { return propietario; }
    public void setPropietario(String propietario) { this.propietario = propietario; }

    public String getEspacioAsignado() { return espacioAsignado; }
    public void setEspacioAsignado(String espacioAsignado) { this.espacioAsignado = espacioAsignado; }

    public LocalDateTime getHoraIngreso() { return horaIngreso; }
    public void setHoraIngreso(LocalDateTime horaIngreso) { this.horaIngreso = horaIngreso; }

    public String getHoraIngresoFormateada() {
        return horaIngreso != null ? horaIngreso.format(FMT) : "-";
    }

    public boolean isEsPrioritario() { return esPrioritario; }
    public void setEsPrioritario(boolean esPrioritario) { this.esPrioritario = esPrioritario; }

    public String getMotivoPrioridad() { return motivoPrioridad; }
    public void setMotivoPrioridad(String motivoPrioridad) { this.motivoPrioridad = motivoPrioridad; }

    public int getNumeroTurno() { return numeroTurno; }
    public void setNumeroTurno(int numeroTurno) { this.numeroTurno = numeroTurno; }

    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }

    public LocalDateTime getHoraSalida() { return horaSalida; }
    public void setHoraSalida(LocalDateTime horaSalida) { this.horaSalida = horaSalida; }

    public String getHoraSalidaFormateada() {
        return horaSalida != null ? horaSalida.format(FMT) : "-";
    }

    public double getValorCobrado() { return valorCobrado; }
    public void setValorCobrado(double valorCobrado) { this.valorCobrado = valorCobrado; }
}
