package com.pos.puntoventaocr.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Rol {
    private int idRol;
    private String nombreRol;
    private String descripcion;
    private List<String> permisos;
    private boolean estado;
    private LocalDateTime fechaCreacion;

    public Rol() {
        this.permisos = new ArrayList<>();
        this.estado = true;
        this.fechaCreacion = LocalDateTime.now();
    }

    public Rol(int idRol, String nombreRol, String descripcion) {
        this.idRol = idRol;
        this.nombreRol = nombreRol;
        this.descripcion = descripcion;
        this.permisos = new ArrayList<>();
        this.estado = true;
        this.fechaCreacion = LocalDateTime.now();
        inicializarPermisos();
    }

    private void inicializarPermisos() {
        permisos.clear();

        switch (nombreRol.toUpperCase()) {
            case "ADMINISTRADOR":
                permisos.add("GESTIONAR_USUARIOS");
                permisos.add("GESTIONAR_PRODUCTOS");
                permisos.add("GESTIONAR_CATEGORIAS");
                permisos.add("REALIZAR_VENTAS");
                permisos.add("ANULAR_VENTAS");
                permisos.add("VER_REPORTES");
                permisos.add("GESTIONAR_SISTEMA");
                permisos.add("VALIDAR_OCR");
                permisos.add("GESTIONAR_INVENTARIO");
                permisos.add("BACKUP_SISTEMA");
                break;

            case "GERENTE":
                permisos.add("GESTIONAR_PRODUCTOS");
                permisos.add("GESTIONAR_CATEGORIAS");
                permisos.add("REALIZAR_VENTAS");
                permisos.add("ANULAR_VENTAS");
                permisos.add("VER_REPORTES");
                permisos.add("VALIDAR_OCR");
                permisos.add("GESTIONAR_INVENTARIO");
                break;

            case "CAJERO":
                permisos.add("REALIZAR_VENTAS");
                permisos.add("CONSULTAR_PRODUCTOS");
                break;

            default:
                break;
        }
    }

    public boolean tienePermiso(String permiso) {
        return permisos.contains(permiso.toUpperCase());
    }

    public void agregarPermiso(String permiso) {
        if (!permisos.contains(permiso.toUpperCase())) {
            permisos.add(permiso.toUpperCase());
        }
    }

    public void removerPermiso(String permiso) {
        permisos.remove(permiso.toUpperCase());
    }

    public boolean isPermisoVentas() {
        return tienePermiso("REALIZAR_VENTAS");
    }

    public void setPermisoVentas(boolean permiso) {
        if (permiso) {
            agregarPermiso("REALIZAR_VENTAS");
        } else {
            removerPermiso("REALIZAR_VENTAS");
        }
    }

    public boolean isPermisoProductos() {
        return tienePermiso("GESTIONAR_PRODUCTOS");
    }

    public void setPermisoProductos(boolean permiso) {
        if (permiso) {
            agregarPermiso("GESTIONAR_PRODUCTOS");
        } else {
            removerPermiso("GESTIONAR_PRODUCTOS");
        }
    }

    public boolean isPermisoInventario() {
        return tienePermiso("GESTIONAR_INVENTARIO");
    }

    public void setPermisoInventario(boolean permiso) {
        if (permiso) {
            agregarPermiso("GESTIONAR_INVENTARIO");
        } else {
            removerPermiso("GESTIONAR_INVENTARIO");
        }
    }

    public boolean isPermisoReportes() {
        return tienePermiso("VER_REPORTES");
    }

    public void setPermisoReportes(boolean permiso) {
        if (permiso) {
            agregarPermiso("VER_REPORTES");
        } else {
            removerPermiso("VER_REPORTES");
        }
    }

    public boolean isPermisoUsuarios() {
        return tienePermiso("GESTIONAR_USUARIOS");
    }

    public void setPermisoUsuarios(boolean permiso) {
        if (permiso) {
            agregarPermiso("GESTIONAR_USUARIOS");
        } else {
            removerPermiso("GESTIONAR_USUARIOS");
        }
    }

    public boolean isPermisoConfiguracion() {
        return tienePermiso("GESTIONAR_SISTEMA");
    }

    public void setPermisoConfiguracion(boolean permiso) {
        if (permiso) {
            agregarPermiso("GESTIONAR_SISTEMA");
        } else {
            removerPermiso("GESTIONAR_SISTEMA");
        }
    }

    public boolean isPermisoOCR() {
        return tienePermiso("VALIDAR_OCR");
    }

    public void setPermisoOCR(boolean permiso) {
        if (permiso) {
            agregarPermiso("VALIDAR_OCR");
        } else {
            removerPermiso("VALIDAR_OCR");
        }
    }

    public boolean isPermisoDevoluciones() {
        return tienePermiso("ANULAR_VENTAS");
    }

    public void setPermisoDevoluciones(boolean permiso) {
        if (permiso) {
            agregarPermiso("ANULAR_VENTAS");
        } else {
            removerPermiso("ANULAR_VENTAS");
        }
    }

    public boolean isActivo() {
        return estado;
    }

    public void setActivo(boolean activo) {
        this.estado = activo;
    }

    public int getIdRol() {
        return idRol;
    }

    public void setIdRol(int idRol) {
        this.idRol = idRol;
    }

    public String getNombreRol() {
        return nombreRol;
    }

    public void setNombreRol(String nombreRol) {
        this.nombreRol = nombreRol;
        inicializarPermisos();
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public List<String> getPermisos() {
        return new ArrayList<>(permisos);
    }

    public void setPermisos(List<String> permisos) {
        this.permisos = new ArrayList<>(permisos);
    }

    public boolean isEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }


    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    @Override
    public String toString() {
        return nombreRol;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Rol rol = (Rol) obj;
        return idRol == rol.idRol;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(idRol);
    }
}