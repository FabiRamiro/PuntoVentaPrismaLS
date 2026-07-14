package com.pos.puntoventaocr.utils;

import com.pos.puntoventaocr.models.Usuario;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SessionManager {

    private static SessionManager instance;
    private Usuario usuarioActual;
    private LocalDateTime inicioSesion;
    private String direccionIP;

    private SessionManager() {

    }

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void setUsuarioActual(Usuario usuario) {
        this.usuarioActual = usuario;
        this.inicioSesion = LocalDateTime.now();
        System.out.println("DEBUG: Sesión establecida para usuario: " +
            (usuario != null ? usuario.getNombreUsuario() : "null"));
    }

    public Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public void setDireccionIP(String ip) {
        this.direccionIP = ip;
    }

    public String getDireccionIP() {
        return direccionIP != null ? direccionIP : "127.0.0.1";
    }

    public LocalDateTime getInicioSesion() {
        return inicioSesion;
    }

    public boolean tieneSesionActiva() {
        return usuarioActual != null;
    }

    public boolean tieneRol(String rol) {
        if (usuarioActual == null || usuarioActual.getRol() == null) {
            return false;
        }
        return rol.equalsIgnoreCase(usuarioActual.getNombreRol());
    }

    public boolean esAdministrador() {
        return tieneRol("ADMINISTRADOR");
    }

    public boolean esGerente() {
        return tieneRol("GERENTE");
    }

    public boolean esCajero() {
        return tieneRol("CAJERO");
    }

    public String getNombreUsuarioActual() {
        if (usuarioActual != null) {
            return usuarioActual.getNombreCompleto();
        }
        return "Usuario desconocido";
    }

    public int getIdUsuarioActual() {
        if (usuarioActual != null) {
            return usuarioActual.getIdUsuario();
        }
        return 0;
    }

    public int getCurrentUserId() {
        return getIdUsuarioActual();
    }

    public void limpiarSesion() {
        System.out.println("DEBUG: Limpiando sesión de usuario: " +
            (usuarioActual != null ? usuarioActual.getNombreUsuario() : "sin usuario"));

        this.usuarioActual = null;
        this.inicioSesion = null;
        this.direccionIP = null;

        System.out.println("DEBUG: Sesión limpiada correctamente");
    }

    public void cerrarSesion() {
        limpiarSesion();
    }

    public String getInfoSesion() {
        if (usuarioActual == null) {
            return "Sin sesión activa";
        }

        String duracion = "";
        if (inicioSesion != null) {
            LocalDateTime ahora = LocalDateTime.now();
            long minutos = java.time.Duration.between(inicioSesion, ahora).toMinutes();

            if (minutos < 60) {
                duracion = minutos + " minutos";
            } else {
                long horas = minutos / 60;
                long minutosRestantes = minutos % 60;
                duracion = horas + " horas y " + minutosRestantes + " minutos";
            }
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        return String.format("Usuario: %s | Rol: %s | Inicio: %s | Duración: %s",
                usuarioActual.getNombreCompleto(),
                usuarioActual.getRol().getNombreRol(),
                inicioSesion != null ? inicioSesion.format(formatter) : "N/A",
                duracion);
    }

    public boolean tienePermiso(String accion) {
        if (usuarioActual == null) {
            return false;
        }

        String rol = usuarioActual.getNombreRol().toUpperCase();

        switch (accion.toUpperCase()) {
            case "ADMINISTRAR_USUARIOS":
            case "GESTIONAR_ROLES":
            case "CONFIGURAR_SISTEMA":
            case "RESPALDO_BD":
            case "BITACORA":
                return "ADMINISTRADOR".equals(rol) || "GERENTE".equals(rol);

            case "GESTIONAR_PRODUCTOS":
            case "REPORTES":
            case "OCR":
                return !"CAJERO".equals(rol);

            case "VENTAS":
            case "CONSULTAR_PRODUCTOS":
                return true;

            default:
                return "ADMINISTRADOR".equals(rol);
        }
    }
}