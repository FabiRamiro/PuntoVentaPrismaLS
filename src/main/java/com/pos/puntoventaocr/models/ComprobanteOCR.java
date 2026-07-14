package com.pos.puntoventaocr.models;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class ComprobanteOCR {
    private int idComprobante;
    private Venta venta;
    private String imagenOriginal;
    private String imagenProcesada;
    private String bancoEmisor;
    private String cuentaRemitente;
    private BigDecimal montoDetectado;
    private LocalDate fechaTransferencia;
    private String referenciaOperacion;
    private String nombreBeneficiario;
    private String estadoValidacion;
    private String datosExtraidos;
    private Usuario usuarioValidador;
    private String observaciones;
    private LocalDateTime fechaProcesamiento;
    private LocalDateTime fechaValidacion;

    public ComprobanteOCR() {
        this.fechaProcesamiento = LocalDateTime.now();
        this.estadoValidacion = "PENDIENTE";
        this.montoDetectado = BigDecimal.ZERO;
    }

    public ComprobanteOCR(String imagenOriginal, String bancoEmisor, BigDecimal montoDetectado) {
        this();
        this.imagenOriginal = imagenOriginal;
        this.bancoEmisor = bancoEmisor;
        this.montoDetectado = montoDetectado;
    }

    public boolean estaPendiente() {
        return "PENDIENTE".equals(this.estadoValidacion);
    }

    public boolean estaValidado() {
        return "VALIDADO".equals(this.estadoValidacion);
    }

    public boolean estaRechazado() {
        return "RECHAZADO".equals(this.estadoValidacion);
    }

    public void validar(Usuario usuario, String observaciones) {
        this.estadoValidacion = "VALIDADO";
        this.usuarioValidador = usuario;
        this.observaciones = observaciones;
        this.fechaValidacion = LocalDateTime.now();
    }

    public void rechazar(Usuario usuario, String motivo) {
        this.estadoValidacion = "RECHAZADO";
        this.usuarioValidador = usuario;
        this.observaciones = motivo;
        this.fechaValidacion = LocalDateTime.now();
    }

    public boolean coincideMontoConVenta() {
        if (this.venta == null || this.montoDetectado == null) {
            return false;
        }

        BigDecimal montoVenta = this.venta.getTotal();
        BigDecimal montoDetectado = this.montoDetectado;

        montoVenta = montoVenta.setScale(2, BigDecimal.ROUND_HALF_UP);
        montoDetectado = montoDetectado.setScale(2, BigDecimal.ROUND_HALF_UP);

        BigDecimal diferencia = montoDetectado.subtract(montoVenta).abs();
        boolean montoCoincide = diferencia.compareTo(new BigDecimal("0.01")) <= 0;

        System.out.println("Validación monto - Venta: " + montoVenta + ", Detectado: " + montoDetectado +
                          ", Diferencia: " + diferencia + ", Coincide: " + montoCoincide);

        return montoCoincide;
    }

    public boolean esFechaValida() {
        if (this.venta == null) {
            return false;
        }

        if (this.fechaTransferencia == null) {
            System.out.println("Fecha no detectada en comprobante - Se considera válida (fecha opcional)");
            return true;
        }

        LocalDate fechaVenta = this.venta.getFecha().toLocalDate();
        LocalDate fechaTransferencia = this.fechaTransferencia;

        boolean fechaValida = !fechaTransferencia.isBefore(fechaVenta) &&
                             !fechaTransferencia.isAfter(fechaVenta.plusDays(1));

        System.out.println("Validación fecha - Venta: " + fechaVenta + ", Transferencia: " + fechaTransferencia +
                          ", Válida: " + fechaValida);

        return fechaValida;
    }

    public boolean esEspecificoParaVenta() {
        if (this.venta == null) {
            return false;
        }

        boolean montoEspecifico = coincideMontoConVenta();

        boolean fechaEspecifica = esFechaValida();

        boolean esTransferencia = "TRANSFERENCIA".equals(this.venta.getMetodoPago());

        boolean ventaCompletada = "COMPLETADA".equals(this.venta.getEstado());

        return montoEspecifico && fechaEspecifica && esTransferencia && ventaCompletada;
    }

    public int getPuntajeCoincidencia() {
        if (this.venta == null) {
            return 0;
        }

        int puntaje = 0;

        if (this.montoDetectado != null) {
            BigDecimal diferencia = this.montoDetectado.subtract(this.venta.getTotal()).abs();
            if (diferencia.compareTo(BigDecimal.ZERO) == 0) {
                puntaje += 40;
            } else if (diferencia.compareTo(new BigDecimal("0.01")) <= 0) {
                puntaje += 35;
            } else if (diferencia.compareTo(new BigDecimal("1.00")) <= 0) {
                puntaje += 20;
            } else if (diferencia.compareTo(new BigDecimal("10.00")) <= 0) {
                puntaje += 10;
            }
        }

        if (this.fechaTransferencia != null) {
            LocalDate fechaVenta = this.venta.getFecha().toLocalDate();
            if (this.fechaTransferencia.equals(fechaVenta)) {
                puntaje += 30;
            } else if (this.fechaTransferencia.equals(fechaVenta.plusDays(1))) {
                puntaje += 25;
            } else if (!this.fechaTransferencia.isBefore(fechaVenta.minusDays(1)) &&
                      !this.fechaTransferencia.isAfter(fechaVenta.plusDays(2))) {
                puntaje += 15;
            }
        }

        if ("TRANSFERENCIA".equals(this.venta.getMetodoPago())) {
            puntaje += 20;
        }

        if (referenciaEsUnica()) {
            puntaje += 10;
        }

        return Math.min(puntaje, 100);
    }

    public boolean referenciaEsUnica() {
        return this.referenciaOperacion != null &&
               !this.referenciaOperacion.trim().isEmpty() &&
               this.referenciaOperacion.length() >= 6;
    }

    public void marcarErrorProcesamiento(String mensajeError) {
        this.estadoValidacion = "ERROR";
        this.observaciones = mensajeError;
        this.fechaValidacion = LocalDateTime.now();
    }

    public boolean tieneErrorProcesamiento() {
        return "ERROR".equals(this.estadoValidacion) ||
               (this.observaciones != null && this.observaciones.contains("ERROR"));
    }

    public int getIdComprobante() {
        return idComprobante;
    }

    public void setIdComprobante(int idComprobante) {
        this.idComprobante = idComprobante;
    }

    public Venta getVenta() {
        return venta;
    }

    public void setVenta(Venta venta) {
        this.venta = venta;
    }

    public String getImagenOriginal() {
        return imagenOriginal;
    }

    public void setImagenOriginal(String imagenOriginal) {
        this.imagenOriginal = imagenOriginal;
    }

    public String getImagenProcesada() {
        return imagenProcesada;
    }

    public void setImagenProcesada(String imagenProcesada) {
        this.imagenProcesada = imagenProcesada;
    }

    public String getBancoEmisor() {
        return bancoEmisor;
    }

    public void setBancoEmisor(String bancoEmisor) {
        this.bancoEmisor = bancoEmisor;
    }

    public String getCuentaRemitente() {
        return cuentaRemitente;
    }

    public void setCuentaRemitente(String cuentaRemitente) {
        this.cuentaRemitente = cuentaRemitente;
    }

    public BigDecimal getMontoDetectado() {
        return montoDetectado;
    }

    public void setMontoDetectado(BigDecimal montoDetectado) {
        this.montoDetectado = montoDetectado;
    }

    public LocalDate getFechaTransferencia() {
        return fechaTransferencia;
    }

    public void setFechaTransferencia(LocalDate fechaTransferencia) {
        this.fechaTransferencia = fechaTransferencia;
    }

    public String getReferenciaOperacion() {
        return referenciaOperacion;
    }

    public void setReferenciaOperacion(String referenciaOperacion) {
        this.referenciaOperacion = referenciaOperacion;
    }

    public String getNombreBeneficiario() {
        return nombreBeneficiario;
    }

    public void setNombreBeneficiario(String nombreBeneficiario) {
        this.nombreBeneficiario = nombreBeneficiario;
    }

    public String getEstadoValidacion() {
        return estadoValidacion;
    }

    public void setEstadoValidacion(String estadoValidacion) {
        this.estadoValidacion = estadoValidacion;
    }

    public String getDatosExtraidos() {
        return datosExtraidos;
    }

    public void setDatosExtraidos(String datosExtraidos) {
        if (datosExtraidos == null || datosExtraidos.trim().isEmpty()) {
            this.datosExtraidos = "{}";
            return;
        }

        try {
            this.datosExtraidos = sanitizarTextoParaJSON(datosExtraidos);
        } catch (Exception e) {
            System.err.println("Error sanitizando datos extraídos: " + e.getMessage());
            this.datosExtraidos = "{\"texto_raw\": \"Error procesando texto\", \"error\": \"" +
                                 escapeJSON(e.getMessage()) + "\"}";
        }
    }

    private String sanitizarTextoParaJSON(String textoRaw) {
        String textoLimpio = textoRaw
            .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t")
                .replace("\b", "\\b")
                .replace("\f", "\\f");

        textoLimpio = textoLimpio.replaceAll("[\u0000-\u001F\u007F-\u009F]", "");

        StringBuilder jsonBuilder = new StringBuilder();
        jsonBuilder.append("{");
        jsonBuilder.append("\"texto_extraido\": \"").append(textoLimpio).append("\",");
        jsonBuilder.append("\"fecha_procesamiento\": \"").append(LocalDateTime.now().toString()).append("\",");
        jsonBuilder.append("\"longitud_texto\": ").append(textoRaw.length()).append(",");

        if (this.bancoEmisor != null) {
            jsonBuilder.append("\"banco_detectado\": \"").append(escapeJSON(this.bancoEmisor)).append("\",");
        }
        if (this.montoDetectado != null) {
            jsonBuilder.append("\"monto_detectado\": ").append(this.montoDetectado).append(",");
        }
        if (this.referenciaOperacion != null) {
            jsonBuilder.append("\"referencia_detectada\": \"").append(escapeJSON(this.referenciaOperacion)).append("\",");
        }

        String json = jsonBuilder.toString();
        if (json.endsWith(",")) {
            json = json.substring(0, json.length() - 1);
        }
        json += "}";

        return json;
    }

    private String escapeJSON(String value) {
        if (value == null) return "";
        return value
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t");
    }

    public Usuario getUsuarioValidador() {
        return usuarioValidador;
    }

    public void setUsuarioValidador(Usuario usuarioValidador) {
        this.usuarioValidador = usuarioValidador;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public LocalDateTime getFechaProcesamiento() {
        return fechaProcesamiento;
    }

    public void setFechaProcesamiento(LocalDateTime fechaProcesamiento) {
        this.fechaProcesamiento = fechaProcesamiento;
    }

    public LocalDateTime getFechaValidacion() {
        return fechaValidacion;
    }

    public void setFechaValidacion(LocalDateTime fechaValidacion) {
        this.fechaValidacion = fechaValidacion;
    }

    public String getEstado() {
        return estadoValidacion;
    }

    public void setEstado(String estado) {
        this.estadoValidacion = estado;
    }

    @Override
    public String toString() {
        return "ComprobanteOCR{" +
                "idComprobante=" + idComprobante +
                ", bancoEmisor='" + bancoEmisor + '\'' +
                ", montoDetectado=" + montoDetectado +
                ", fechaTransferencia=" + fechaTransferencia +
                ", referenciaOperacion='" + referenciaOperacion + '\'' +
                ", estadoValidacion='" + estadoValidacion + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ComprobanteOCR that = (ComprobanteOCR) obj;
        return idComprobante == that.idComprobante;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(idComprobante);
    }
}
