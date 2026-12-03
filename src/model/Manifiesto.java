package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Manifiesto {
    private String id;
    private String placaVehiculo;
    private String repartidorId;
    private String rutaZona;
    private String estado; // ACTIVO, CERRADO
    private String fechaCreacion;
    private List<String> guiasAsignadas;

    public Manifiesto(String id, String placaVehiculo, String repartidorId, String rutaZona) {
        this.id = id;
        this.placaVehiculo = placaVehiculo;
        this.repartidorId = repartidorId;
        this.rutaZona = rutaZona;
        this.estado = "ACTIVO";
        this.fechaCreacion = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        this.guiasAsignadas = new ArrayList<>();
    }

    public String getId() { return id; }
    public String getPlacaVehiculo() { return placaVehiculo; }
    public String getRepartidorId() { return repartidorId; }
    public void setRepartidorId(String repartidorId) { this.repartidorId = repartidorId; }
    public String getRutaZona() { return rutaZona; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(String fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    public List<String> getGuiasAsignadas() { return guiasAsignadas; }

    @Override
    public String toString() {
        return id + " [" + placaVehiculo + " - " + rutaZona + " (" + estado + ")]";
    }
}
