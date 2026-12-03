package patterns.strategy;

import model.DesgloseCotizacion;
import model.Paquete;
import model.TarifaConfig;

public interface EstrategiaTarifa {
    double calcularCosto(double pesoKg, double distanciaKm);
    DesgloseCotizacion calcularDesglose(Paquete paquete, double distanciaKm,
                                        boolean contraEntrega, boolean esReenvio,
                                        TarifaConfig config);
    String getNombreEstrategia();
}
