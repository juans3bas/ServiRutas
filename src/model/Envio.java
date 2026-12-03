package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Envio {
    public static final int MAX_INTENTOS = 3;

    private String codigoGuia;
    private Cliente cliente;
    private Repartidor repartidorAsignado;
    private String ciudadDestino;
    private String origen;
    private String destino;
    private Paquete paquete;
    private String tipoTarifa;
    private boolean contraEntrega;
    private DesgloseCotizacion desgloseCotizacion;
    private double costoTotal;
    private String estado;
    private int intentosRealizados;
    private String guiaOriginal;
    private boolean esReenvio;
    private String manifiestoId;
    private String fechaCreacion;
    private String fechaDisponibleBodega;
    private String infoBodega;
    private String entregadoBodegaPor;
    private String fechaEntregaBodega;
    private boolean alertaAdminNovedad;

    public Envio(String codigoGuia, Cliente cliente, String origen, String destino,
                 String descripcionPaquete, double pesoKg, double distanciaKm,
                 String tipoTarifa, double costoTotal) {
        this(codigoGuia, cliente, "Bogotá D.C.", origen, destino,
             new Paquete("PK-" + codigoGuia, descripcionPaquete, pesoKg, 20, 15, 10, false, 0),
             tipoTarifa, false,
             new DesgloseCotizacion(tipoTarifa, costoTotal, distanciaKm, 0, distanciaKm, 0, pesoKg, 0, pesoKg, 0, pesoKg, 0, 0, 0, 0, 0),
             null, false);
    }

    public Envio(String codigoGuia, Cliente cliente, String ciudadDestino, String origen, String destino,
                 Paquete paquete, String tipoTarifa, boolean contraEntrega,
                 DesgloseCotizacion desgloseCotizacion, String guiaOriginal, boolean esReenvio) {
        this.codigoGuia = codigoGuia;
        this.cliente = cliente;
        this.repartidorAsignado = null;
        this.ciudadDestino = (ciudadDestino == null || ciudadDestino.trim().isEmpty()) ? "Bogotá D.C." : ciudadDestino.trim();
        this.origen = origen;
        this.destino = destino;
        this.paquete = paquete;
        this.tipoTarifa = tipoTarifa;
        this.contraEntrega = contraEntrega;
        this.desgloseCotizacion = desgloseCotizacion;
        this.costoTotal = desgloseCotizacion.getTotalEnvio();
        this.estado = "PENDIENTE";
        this.intentosRealizados = 0;
        this.guiaOriginal = guiaOriginal;
        this.esReenvio = esReenvio;
        this.manifiestoId = null;
        this.fechaCreacion = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        this.alertaAdminNovedad = false;
    }

    public int getIntentosRestantes() {
        return Math.max(0, MAX_INTENTOS - intentosRealizados);
    }

    public boolean puedeIntentarEntregaNormal() {
        return intentosRealizados < MAX_INTENTOS
                && !"ENTREGADO".equals(estado)
                && !"REINTENTOS_AGOTADOS".equals(estado)
                && !"DISPONIBLE_PARA_RECOGIDA".equals(estado)
                && !"ENTREGADO_EN_BODEGA".equals(estado)
                && !"REENVIO_SOLICITADO".equals(estado)
                && !"REENVIO_GENERADO".equals(estado);
    }

    // Getters y setters
    public String getCodigoGuia() { return codigoGuia; }
    public Cliente getCliente() { return cliente; }
    public Repartidor getRepartidorAsignado() { return repartidorAsignado; }
    public void setRepartidorAsignado(Repartidor repartidorAsignado) { this.repartidorAsignado = repartidorAsignado; }
    public String getCiudadDestino() { return ciudadDestino; }
    public void setCiudadDestino(String ciudadDestino) { this.ciudadDestino = ciudadDestino; }
    public String getOrigen() { return origen; }
    public String getDestino() { return destino; }
    public Paquete getPaquete() { return paquete; }
    public String getDescripcionPaquete() { return paquete.getDescripcion(); }
    public double getPesoKg() { return paquete.getPesoRealKg(); }
    public double getDistanciaKm() { return desgloseCotizacion.getKmTotales(); }
    public String getTipoTarifa() { return tipoTarifa; }
    public boolean isContraEntrega() { return contraEntrega; }
    public DesgloseCotizacion getDesgloseCotizacion() { return desgloseCotizacion; }
    public void setDesgloseCotizacion(DesgloseCotizacion d) {
        this.desgloseCotizacion = d;
        this.costoTotal = d.getTotalEnvio();
    }
    public double getCostoTotal() { return costoTotal; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public int getIntentosRealizados() { return intentosRealizados; }
    public void setIntentosRealizados(int intentosRealizados) { this.intentosRealizados = intentosRealizados; }
    public String getGuiaOriginal() { return guiaOriginal; }
    public void setGuiaOriginal(String guiaOriginal) { this.guiaOriginal = guiaOriginal; }
    public boolean isEsReenvio() { return esReenvio; }
    public void setEsReenvio(boolean esReenvio) { this.esReenvio = esReenvio; }
    public String getManifiestoId() { return manifiestoId; }
    public void setManifiestoId(String manifiestoId) { this.manifiestoId = manifiestoId; }
    public String getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(String fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    public String getFechaDisponibleBodega() { return fechaDisponibleBodega; }
    public void setFechaDisponibleBodega(String fechaDisponibleBodega) { this.fechaDisponibleBodega = fechaDisponibleBodega; }
    public String getInfoBodega() { return infoBodega; }
    public void setInfoBodega(String infoBodega) { this.infoBodega = infoBodega; }
    public String getEntregadoBodegaPor() { return entregadoBodegaPor; }
    public void setEntregadoBodegaPor(String entregadoBodegaPor) { this.entregadoBodegaPor = entregadoBodegaPor; }
    public String getFechaEntregaBodega() { return fechaEntregaBodega; }
    public void setFechaEntregaBodega(String fechaEntregaBodega) { this.fechaEntregaBodega = fechaEntregaBodega; }
    public boolean isAlertaAdminNovedad() { return alertaAdminNovedad; }
    public void setAlertaAdminNovedad(boolean alertaAdminNovedad) { this.alertaAdminNovedad = alertaAdminNovedad; }
}
