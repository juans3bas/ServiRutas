package model;

public class Vehiculo {
    private String placa;
    private String marca;
    private String modelo;
    private String tipoVehiculo;
    private double capacidadMaximaPesoKg;
    private double capacidadMaximaVolumenM3;
    private int capacidadMaximaPaquetes;
    private boolean activo;

    public Vehiculo(String placa, String marca, String modelo, String tipoVehiculo,
                    double capacidadMaximaPesoKg, double capacidadMaximaVolumenM3, int capacidadMaximaPaquetes) {
        this.placa = placa.trim().toUpperCase();
        this.marca = marca.trim();
        this.modelo = modelo.trim();
        this.tipoVehiculo = tipoVehiculo.trim();
        this.capacidadMaximaPesoKg = capacidadMaximaPesoKg;
        this.capacidadMaximaVolumenM3 = capacidadMaximaVolumenM3;
        this.capacidadMaximaPaquetes = capacidadMaximaPaquetes;
        this.activo = true;
    }

    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public String getTipoVehiculo() { return tipoVehiculo; }
    public void setTipoVehiculo(String tipoVehiculo) { this.tipoVehiculo = tipoVehiculo; }
    public double getCapacidadMaximaPesoKg() { return capacidadMaximaPesoKg; }
    public void setCapacidadMaximaPesoKg(double capacidadMaximaPesoKg) { this.capacidadMaximaPesoKg = capacidadMaximaPesoKg; }
    public double getCapacidadMaximaVolumenM3() { return capacidadMaximaVolumenM3; }
    public void setCapacidadMaximaVolumenM3(double capacidadMaximaVolumenM3) { this.capacidadMaximaVolumenM3 = capacidadMaximaVolumenM3; }
    public int getCapacidadMaximaPaquetes() { return capacidadMaximaPaquetes; }
    public void setCapacidadMaximaPaquetes(int capacidadMaximaPaquetes) { this.capacidadMaximaPaquetes = capacidadMaximaPaquetes; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    @Override
    public String toString() {
        return placa + " - " + marca + " " + modelo + " (" + tipoVehiculo + ")";
    }
}
