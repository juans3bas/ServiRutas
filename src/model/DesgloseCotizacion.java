package model;

public class DesgloseCotizacion {
    private String modalidad;
    private double tarifaBase;
    private double kmTotales;
    private double kmIncluidos;
    private double kmCobrados;
    private double costoDistancia;
    private double pesoRealKg;
    private double pesoVolumetricoKg;
    private double pesoFacturableKg;
    private double pesoIncluidoKg;
    private double pesoCobradoKg;
    private double costoPeso;
    private double costoFragil;
    private double costoSeguro;
    private double costoContraEntrega;
    private double serviciosAdicionales;
    private double descuentos;
    private double totalEnvio;

    public DesgloseCotizacion(String modalidad, double tarifaBase,
                              double kmTotales, double kmIncluidos, double kmCobrados, double costoDistancia,
                              double pesoRealKg, double pesoVolumetricoKg, double pesoFacturableKg,
                              double pesoIncluidoKg, double pesoCobradoKg, double costoPeso,
                              double costoFragil, double costoSeguro, double costoContraEntrega,
                              double descuentos) {
        this.modalidad = modalidad;
        this.tarifaBase = Math.round(tarifaBase);
        this.kmTotales = kmTotales;
        this.kmIncluidos = kmIncluidos;
        this.kmCobrados = kmCobrados;
        this.costoDistancia = Math.round(costoDistancia);
        this.pesoRealKg = pesoRealKg;
        this.pesoVolumetricoKg = Math.round(pesoVolumetricoKg * 100.0) / 100.0;
        this.pesoFacturableKg = Math.round(pesoFacturableKg * 100.0) / 100.0;
        this.pesoIncluidoKg = pesoIncluidoKg;
        this.pesoCobradoKg = Math.round(pesoCobradoKg * 100.0) / 100.0;
        this.costoPeso = Math.round(costoPeso);
        this.costoFragil = Math.round(costoFragil);
        this.costoSeguro = Math.round(costoSeguro);
        this.costoContraEntrega = Math.round(costoContraEntrega);
        this.serviciosAdicionales = this.costoFragil + this.costoSeguro + this.costoContraEntrega;
        this.descuentos = Math.round(descuentos);
        this.totalEnvio = Math.max(0, this.tarifaBase + this.costoDistancia + this.costoPeso + this.serviciosAdicionales - this.descuentos);
    }

    public String getModalidad() { return modalidad; }
    public double getTarifaBase() { return tarifaBase; }
    public double getKmTotales() { return kmTotales; }
    public double getKmIncluidos() { return kmIncluidos; }
    public double getKmCobrados() { return kmCobrados; }
    public double getCostoDistancia() { return costoDistancia; }
    public double getPesoRealKg() { return pesoRealKg; }
    public double getPesoVolumetricoKg() { return pesoVolumetricoKg; }
    public double getPesoFacturableKg() { return pesoFacturableKg; }
    public double getPesoIncluidoKg() { return pesoIncluidoKg; }
    public double getPesoCobradoKg() { return pesoCobradoKg; }
    public double getCostoPeso() { return costoPeso; }
    public double getCostoFragil() { return costoFragil; }
    public double getCostoSeguro() { return costoSeguro; }
    public double getCostoContraEntrega() { return costoContraEntrega; }
    public double getServiciosAdicionales() { return serviciosAdicionales; }
    public double getDescuentos() { return descuentos; }
    public double getTotalEnvio() { return totalEnvio; }

    public String formatearDetalle() {
        return String.format(
            "Modalidad: %s%n" +
            "• Tarifa base (incluye %.1f km y %.1f kg): $%,.0f%n" +
            "• Costo por distancia (%.1f km exc. de %.1f km): $%,.0f%n" +
            "• Costo por peso (Real: %.2f kg | Vol: %.2f kg -> Facturable: %.2f kg | Exc: %.2f kg): $%,.0f%n" +
            "• Servicios adicionales (Frágil: $%,.0f | Seguro: $%,.0f | Contra entrega: $%,.0f): $%,.0f%n" +
            "• Descuentos aplicados: -$%,.0f%n" +
            "----------------------------------------------------------%n" +
            "TOTAL DEL ENVÍO: $%,.0f",
            modalidad, kmIncluidos, pesoIncluidoKg, tarifaBase,
            kmCobrados, kmTotales, costoDistancia,
            pesoRealKg, pesoVolumetricoKg, pesoFacturableKg, pesoCobradoKg, costoPeso,
            costoFragil, costoSeguro, costoContraEntrega, serviciosAdicionales,
            descuentos, totalEnvio
        );
    }
}
