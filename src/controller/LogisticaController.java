package controller;

import model.*;
import patterns.strategy.EstrategiaTarifa;
import service.LogisticaService;

import java.util.List;
import java.util.Map;

public class LogisticaController {
    private final LogisticaService service;

    public LogisticaController(LogisticaService service) {
        this.service = service;
    }

    public LogisticaService getService() { return service; }

    public DesgloseCotizacion cotizar(double pesoKg, double largoCm, double anchoCm, double altoCm,
                                      double distanciaKm, boolean fragil, double valorDeclarado,
                                      boolean contraEntrega, boolean esReenvio,
                                      String modalidad) throws Exception {
        Paquete p = new Paquete("COT", "Simulación", pesoKg, largoCm, anchoCm, altoCm, fragil, valorDeclarado);
        EstrategiaTarifa est = service.resolverEstrategiaPorNombre(modalidad);
        return service.cotizarEnvio(p, distanciaKm, contraEntrega, esReenvio, est);
    }

    public Envio crearEnvio(Cliente cliente, String ciudadDestino, String origen, String destino,
                            String descripcion, double pesoKg, double largoCm, double anchoCm, double altoCm,
                            double distanciaKm, boolean fragil, double valorDeclarado,
                            boolean contraEntrega, String modalidad) throws Exception {
        Paquete p = new Paquete("NEW", descripcion, pesoKg, largoCm, anchoCm, altoCm, fragil, valorDeclarado);
        EstrategiaTarifa est = service.resolverEstrategiaPorNombre(modalidad);
        return service.crearEnvioCompleto(cliente, ciudadDestino, origen, destino, p, distanciaKm, contraEntrega, est, null, false);
    }

    public void reportarNovedad(String codigoGuia, Repartidor repartidor, String tipoNovedad,
                                String descripcionSituacion, String observacion) throws Exception {
        service.reportarNovedadEntrega(codigoGuia, repartidor, tipoNovedad, descripcionSituacion, observacion);
    }

    public void confirmarEntrega(String codigoGuia, Repartidor repartidor, String observacion) throws Exception {
        service.confirmarEntregaRepartidor(codigoGuia, repartidor, observacion);
    }

    public SolicitudReenvio solicitarReenvio(String codigoGuia, Cliente cliente, String nuevaDir, String modalidad) throws Exception {
        return service.solicitarReenvioCliente(codigoGuia, cliente, nuevaDir, modalidad);
    }

    public void elegirRecogidaBodega(String codigoGuia, String actor) throws Exception {
        service.elegirRecogidaEnBodega(codigoGuia, actor);
    }

    public Map<String, Integer> getKpis() {
        return service.obtenerEstadisticasDashboard();
    }

    public List<Envio> listarEnvios() {
        return service.getEnvios();
    }
}
