package model;

public class Paquete {
    private String id;
    private String descripcion;
    private double pesoRealKg;
    private double largoCm;
    private double anchoCm;
    private double altoCm;
    private boolean fragil;
    private double valorDeclarado;

    public Paquete(String id, String descripcion, double pesoRealKg,
                   double largoCm, double anchoCm, double altoCm,
                   boolean fragil, double valorDeclarado) {
        this.id = id;
        this.descripcion = descripcion;
        this.pesoRealKg = pesoRealKg;
        this.largoCm = largoCm;
        this.anchoCm = anchoCm;
        this.altoCm = altoCm;
        this.fragil = fragil;
        this.valorDeclarado = valorDeclarado;
    }

    public double calcularPesoVolumetrico(double factorDivisor) {
        double divisor = (factorDivisor > 0) ? factorDivisor : 5000.0;
        return (largoCm * anchoCm * altoCm) / divisor;
    }

    public double calcularVolumenM3() {
        return (largoCm * anchoCm * altoCm) / 1_000_000.0;
    }

    public double getPesoFacturable(double factorDivisor) {
        return Math.max(pesoRealKg, calcularPesoVolumetrico(factorDivisor));
    }

    public String getId() { return id; }
    public String getDescripcion() { return descripcion; }
    public double getPesoRealKg() { return pesoRealKg; }
    public double getLargoCm() { return largoCm; }
    public double getAnchoCm() { return anchoCm; }
    public double getAltoCm() { return altoCm; }
    public boolean isFragil() { return fragil; }
    public double getValorDeclarado() { return valorDeclarado; }
}
