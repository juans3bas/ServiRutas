package model;

public class RegistroTrazabilidad {
    private String id;
    private String codigoGuia;
    private String evento;
    private String detalle;
    private String actor;
    private String fechaHora;

    public RegistroTrazabilidad(String id, String codigoGuia, String evento, String detalle, String actor, String fechaHora) {
        this.id = id;
        this.codigoGuia = codigoGuia;
        this.evento = evento;
        this.detalle = detalle;
        this.actor = actor;
        this.fechaHora = fechaHora;
    }

    public String getId() { return id; }
    public String getCodigoGuia() { return codigoGuia; }
    public String getEvento() { return evento; }
    public String getDetalle() { return detalle; }
    public String getActor() { return actor; }
    public String getFechaHora() { return fechaHora; }
}
