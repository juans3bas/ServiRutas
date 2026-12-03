package model;

public class IntentoEntrega {
    private String id;
    private String codigoGuia;
    private int numeroIntento;
    private String tipoResultado; // ENTREGADO, CLIENTE_AUSENTE, DIRECCION_INCORRECTA, OTRA_NOVEDAD
    private String descripcionSituacion;
    private String observacion;
    private String repartidorId;
    private String repartidorNombre;
    private String fechaHora;

    public IntentoEntrega(String id, String codigoGuia, int numeroIntento, String tipoResultado,
                          String descripcionSituacion, String observacion,
                          String repartidorId, String repartidorNombre, String fechaHora) {
        this.id = id;
        this.codigoGuia = codigoGuia;
        this.numeroIntento = numeroIntento;
        this.tipoResultado = tipoResultado;
        this.descripcionSituacion = descripcionSituacion;
        this.observacion = observacion;
        this.repartidorId = repartidorId;
        this.repartidorNombre = repartidorNombre;
        this.fechaHora = fechaHora;
    }

    public String getId() { return id; }
    public String getCodigoGuia() { return codigoGuia; }
    public int getNumeroIntento() { return numeroIntento; }
    public String getTipoResultado() { return tipoResultado; }
    public String getDescripcionSituacion() { return descripcionSituacion; }
    public String getObservacion() { return observacion; }
    public String getRepartidorId() { return repartidorId; }
    public String getRepartidorNombre() { return repartidorNombre; }
    public String getFechaHora() { return fechaHora; }
}
