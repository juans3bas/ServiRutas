package patterns.strategy;

import model.DesgloseCotizacion;
import model.Paquete;
import model.TarifaConfig;

public final class CalculadoraTarifaBase {
    private CalculadoraTarifaBase() {}

    public static DesgloseCotizacion calcular(String nombreModalidad,
                                              double tarifaBase,
                                              double costoKmAdicional,
                                              double costoKgAdicional,
                                              Paquete paquete,
                                              double distanciaKm,
                                              boolean contraEntrega,
                                              boolean esReenvio,
                                              TarifaConfig config) {
        double kmIncluidos = config.getKmBaseIncluidos();
        double pesoIncluido = config.getPesoBaseIncluidoKg();

        double kmExcedentes = Math.max(0.0, distanciaKm - kmIncluidos);
        double costoDistancia = kmExcedentes * costoKmAdicional;

        double pesoReal = paquete.getPesoRealKg();
        double pesoVol = paquete.calcularPesoVolumetrico(config.getDivisorVolumetrico());
        double pesoFacturable = Math.max(pesoReal, pesoVol);
        double pesoExcedente = Math.max(0.0, pesoFacturable - pesoIncluido);
        double costoPeso = pesoExcedente * costoKgAdicional;

        double costoFragil = paquete.isFragil() ? config.getRecargoFragil() : 0.0;
        double costoSeguro = (paquete.getValorDeclarado() > 0)
                ? paquete.getValorDeclarado() * config.getPorcentajeSeguroDeclarado()
                : 0.0;
        double costoContraEntrega = contraEntrega ? config.getRecargoContraEntrega() : 0.0;

        double subtotal = tarifaBase + costoDistancia + costoPeso + costoFragil + costoSeguro + costoContraEntrega;
        double descuento = esReenvio ? (subtotal * config.getPorcentajeDescuentoReenvio()) : 0.0;

        return new DesgloseCotizacion(
                nombreModalidad,
                tarifaBase,
                distanciaKm, kmIncluidos, kmExcedentes, costoDistancia,
                pesoReal, pesoVol, pesoFacturable, pesoIncluido, pesoExcedente, costoPeso,
                costoFragil, costoSeguro, costoContraEntrega,
                descuento
        );
    }
}
