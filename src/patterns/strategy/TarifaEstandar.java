package patterns.strategy;

import model.DesgloseCotizacion;
import model.Paquete;
import model.TarifaConfig;

public class TarifaEstandar implements EstrategiaTarifa {
    @Override
    public double calcularCosto(double pesoKg, double distanciaKm) {
        TarifaConfig cfg = new TarifaConfig();
        Paquete p = new Paquete("TMP", "Cotización rápida", pesoKg, 10, 10, 10, false, 0);
        return calcularDesglose(p, distanciaKm, false, false, cfg).getTotalEnvio();
    }

    @Override
    public DesgloseCotizacion calcularDesglose(Paquete paquete, double distanciaKm,
                                               boolean contraEntrega, boolean esReenvio,
                                               TarifaConfig config) {
        return CalculadoraTarifaBase.calcular(
                getNombreEstrategia(),
                config.getTarifaBaseEstandar(),
                config.getCostoKmAdicionalEstandar(),
                config.getCostoKgAdicionalEstandar(),
                paquete, distanciaKm, contraEntrega, esReenvio, config
        );
    }

    @Override
    public String getNombreEstrategia() {
        return "Estándar";
    }
}
