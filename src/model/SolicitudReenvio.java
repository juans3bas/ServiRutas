package model;

public class SolicitudReenvio {
    private String id;
    private String guiaOriginal;
    private String nuevaGuia;
    private String clienteId;
    private String clienteNombre;
    private String nuevaDireccion;
    private double costoAdicional;
    private DesgloseCotizacion desglose;
    private String estado; // PENDIENTE_APROBACION, APROBADA, RECHAZADA
    private String fechaSolicitud;
    private String fechaResolucion;
    private String aprobadoPor;

    public SolicitudReenvio(String id, String guiaOriginal, String clienteId, String clienteNombre,
                            String nuevaDireccion, double costoAdicional, DesgloseCotizacion desglose,
                            String fechaSolicitud) {
        this.id = id;
        this.guiaOriginal = guiaOriginal;
        this.clienteId = clienteId;
        this.clienteNombre = clienteNombre;
        this.nuevaDireccion = nuevaDireccion;
        this.costoAdicional = costoAdicional;
        this.desglose = desglose;
        this.estado = "PENDIENTE_APROBACION";
        this.fechaSolicitud = fechaSolicitud;
    }

    public String getId() { return id; }
    public String getGuiaOriginal() { return guiaOriginal; }
    public String getNuevaGuia() { return nuevaGuia; }
    public void setNuevaGuia(String nuevaGuia) { this.nuevaGuia = nuevaGuia; }
    public String getClienteId() { return clienteId; }
    public String getClienteNombre() { return clienteNombre; }
    public String getNuevaDireccion() { return nuevaDireccion; }
    public double getCostoAdicional() { return costoAdicional; }
    public DesgloseCotizacion getDesglose() { return desglose; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getFechaSolicitud() { return fechaSolicitud; }
    public String getFechaResolucion() { return fechaResolucion; }
    public void setFechaResolucion(String fechaResolucion) { this.fechaResolucion = fechaResolucion; }
    public String getAprobadoPor() { return aprobadoPor; }
    public void setAprobadoPor(String aprobadoPor) { this.aprobadoPor = aprobadoPor; }
}
