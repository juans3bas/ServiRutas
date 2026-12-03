package model;

public class Repartidor extends Usuario {
    private String vehiculo;
    private String placa;
    private boolean disponible;

    public Repartidor(String id, String nombreCompleto, String correo, String password, String vehiculo, String placa) {
        super(id, nombreCompleto, correo, password);
        this.vehiculo = vehiculo;
        this.placa = placa;
        this.disponible = true;
    }

    public String getVehiculo() { return vehiculo; }
    public void setVehiculo(String vehiculo) { this.vehiculo = vehiculo; }
    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }
    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

    @Override
    public String getRol() {
        return "REPARTIDOR";
    }

    @Override
    public String toString() {
        return nombreCompleto + " [" + placa + " - " + vehiculo + "]";
    }
}
