package com.nisacasa.parksmart.model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Representa un usuario del sistema con rol ADMIN u OPERADOR.
 */
public class Usuario {

    public enum Rol { ADMIN, OPERADOR }

    private String username;
    private String passwordHash;
    private Rol rol;
    private String nombre;

    public Usuario() {}

    public Usuario(String username, String passwordPlano, Rol rol, String nombre) {
        this.username = username.toLowerCase().trim();
        this.passwordHash = hashSHA256(passwordPlano);
        this.rol = rol;
        this.nombre = nombre;
    }

    /** Verifica si la contraseña en texto plano coincide con el hash almacenado. */
    public boolean verificarPassword(String passwordPlano) {
        return passwordHash.equals(hashSHA256(passwordPlano));
    }

    /** Serializa el usuario a una línea de texto. */
    public String toLine() {
        return username + "|" + passwordHash + "|" + rol.name() + "|" + (nombre != null ? nombre : "");
    }

    /** Deserializa un usuario desde una línea de texto. */
    public static Usuario fromLine(String linea) {
        if (linea == null || linea.trim().isEmpty() || linea.startsWith("#")) return null;
        String[] p = linea.split("\\|", -1);
        if (p.length < 4) return null;
        Usuario u = new Usuario();
        u.username = p[0].trim();
        u.passwordHash = p[1].trim();
        u.rol = Rol.valueOf(p[2].trim());
        u.nombre = p[3].trim();
        return u;
    }

    public static String hashSHA256(String texto) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(texto.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 no disponible", e);
        }
    }

    public boolean isAdmin() { return rol == Rol.ADMIN; }

    // ─── Getters y Setters ───────────────────────────────────────────────────

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getRolLabel() {
        return rol == Rol.ADMIN ? "Administrador" : "Operador";
    }
}
