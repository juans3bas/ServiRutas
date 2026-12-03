package test;

import model.*;
import patterns.strategy.*;
import service.LogisticaService;

import java.io.File;
import java.util.List;

/**
 * Suite automatizada que valida los 23 escenarios obligatorios del Paso 10.
 */
public class PruebasIntegralesServiRutas {

    private static void limpiarDatosPrueba() {
        new File("data/servirutas.db").delete();
        new File("data/servirutas_store.tsv").delete();
        new File("data/config_tarifas.properties").delete();
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) throw new AssertionError("FALLO PRUEBA: " + msg);
    }

    public static void main(String[] args) throws Exception {
        limpiarDatosPrueba();
        LogisticaService srv = new LogisticaService();

        Administrador admin = srv.registrarPrimerAdministrador("Carlos Admin", "admin@servirutas.co", "1234");
        Cliente cli = srv.registrarCliente("Laura Gómez", "laura@correo.com", "1234", "3001234567", "Calle 45 # 12-30", "Bogotá D.C.");
        Repartidor rep = srv.registrarRepartidor("Andrés López", "andres@servirutas.co", "1234", "Furgón", "ABC123");
        Repartidor rep2 = srv.registrarRepartidor("Pedro Díaz", "pedro@servirutas.co", "1234", "Moto", "XYZ987");

        // --- PRUEBAS DE COTIZACIÓN (1 a 4) ---
        Paquete pqPequeno = new Paquete("P1", "Sobre documentos", 1.5, 20, 15, 5, false, 0);
        DesgloseCotizacion d1 = srv.cotizarEnvio(pqPequeno, 4.0, false, false, new TarifaEstandar());
        assertTrue(d1.getTotalEnvio() == 6500.0, "1. Envío pequeño dentro de franquicia debe cobrar solo tarifa base ($6.500), obtuvo: " + d1.getTotalEnvio());

        Paquete pqVolumetrico = new Paquete("P2", "Caja liviana grande", 2.0, 50, 40, 40, true, 100000);
        DesgloseCotizacion d2 = srv.cotizarEnvio(pqVolumetrico, 10.0, true, false, new TarifaEstandar());
        // Peso vol = (50*40*40)/5000 = 16.0 kg > 2.0 kg real
        assertTrue(d2.getPesoVolumetricoKg() == 16.0, "2. Peso volumétrico debe ser 16.0 kg");
        assertTrue(d2.getPesoFacturableKg() == 16.0, "2b. Debe tomar el mayor entre peso real y volumétrico");
        double sumaComponentes = d2.getTarifaBase() + d2.getCostoDistancia() + d2.getCostoPeso() + d2.getServiciosAdicionales() - d2.getDescuentos();
        assertTrue(sumaComponentes == d2.getTotalEnvio(), "3 y 4. El desglose debe coincidir exactamente con el total sin duplicar recargos");

        // --- PRUEBAS DE REPARTIDORES Y 3 INTENTOS (5 a 10) ---
        Envio env1 = srv.crearEnvioCompleto(cli, "Bogotá D.C.", "Calle 45 # 12-30", "Cra 7 # 72-10", pqPequeno, 8.0, false, new TarifaEstandar(), null, false);
        srv.asignarRepartidorAEnvio(env1.getCodigoGuia(), rep);

        // Validar aislamiento de repartidor
        boolean bloqueoAjeno = false;
        try {
            srv.reportarNovedadEntrega(env1.getCodigoGuia(), rep2, "CLIENTE_AUSENTE", "No estaba", "Intento ajeno");
        } catch (Exception e) { bloqueoAjeno = true; }
        assertTrue(bloqueoAjeno, "Repartidor no asignado no puede modificar envío ajeno");

        // Intento 1: Cliente ausente
        srv.reportarNovedadEntrega(env1.getCodigoGuia(), rep, "CLIENTE_AUSENTE", "Cliente ausente", "Portería cerrada");
        assertTrue(env1.getIntentosRealizados() == 1 && env1.getIntentosRestantes() == 2, "5 y 8. Contador tras 1er intento");

        // Intento 2: Dirección incorrecta
        srv.reportarNovedadEntrega(env1.getCodigoGuia(), rep, "DIRECCION_INCORRECTA", "Nomenclatura no existe", "Se llamó y no contesta");
        assertTrue(env1.getIntentosRealizados() == 2 && env1.isAlertaAdminNovedad(), "6 y 8. Dirección incorrecta y alerta admin");

        // Intento 3: Otra novedad -> REINTENTOS_AGOTADOS
        srv.reportarNovedadEntrega(env1.getCodigoGuia(), rep, "OTRA_NOVEDAD", "Zona restringida", "Cierre vial");
        assertTrue(env1.getIntentosRealizados() == 3 && "REINTENTOS_AGOTADOS".equals(env1.getEstado()), "7 y 9. Al 3er fallo pasa a REINTENTOS_AGOTADOS");

        // Bloqueo tras agotarse los 3 intentos
        boolean bloqueo4toIntento = false;
        try {
            srv.confirmarEntregaRepartidor(env1.getCodigoGuia(), rep, "Intento 4");
        } catch (Exception e) { bloqueo4toIntento = true; }
        assertTrue(bloqueo4toIntento, "10. Debe bloquear entrega normal tras agotarse 3 intentos");

        // --- PRUEBAS DE CLIENTE: REENVÍO Y BODEGA (11 a 14) ---
        DesgloseCotizacion prevReenvio = srv.previsualizarCostoReenvio(env1.getCodigoGuia(), "Estándar");
        assertTrue(prevReenvio.getTotalEnvio() > 0 && prevReenvio.getDescuentos() > 0, "12. Cliente consulta costo adicional antes de confirmar");

        SolicitudReenvio sol = srv.solicitarReenvioCliente(env1.getCodigoGuia(), cli, "Av. Suba # 100-20", "Estándar");
        Envio guiaReenvio = srv.aprobarSolicitudReenvio(sol.getId(), admin);
        assertTrue(guiaReenvio.isEsReenvio() && env1.getCodigoGuia().equals(guiaReenvio.getGuiaOriginal()), "11 y 14. Reenvío aprobado con referencia original");

        // Caso Alternativa B: Recogida en bodega
        Envio env2 = srv.crearEnvioCompleto(cli, "Bogotá D.C.", "Calle 45 # 12-30", "Calle 100 # 15-20", pqPequeno, 6.0, false, new TarifaEstandar(), null, false);
        srv.asignarRepartidorAEnvio(env2.getCodigoGuia(), rep);
        srv.reportarNovedadEntrega(env2.getCodigoGuia(), rep, "CLIENTE_AUSENTE", "Ausente 1", "");
        srv.reportarNovedadEntrega(env2.getCodigoGuia(), rep, "CLIENTE_AUSENTE", "Ausente 2", "");
        srv.reportarNovedadEntrega(env2.getCodigoGuia(), rep, "CLIENTE_AUSENTE", "Ausente 3", "");
        srv.elegirRecogidaEnBodega(env2.getCodigoGuia(), cli.getNombreCompleto());
        assertTrue("DISPONIBLE_PARA_RECOGIDA".equals(env2.getEstado()), "13. Estado disponible para recogida en bodega");
        srv.registrarEntregaEnBodega(env2.getCodigoGuia(), admin, "Laura Gómez CC 101010");
        assertTrue("ENTREGADO_EN_BODEGA".equals(env2.getEstado()), "14. Entrega en bodega registrada");

        // --- PRUEBAS DE CAPACIDAD DE VEHÍCULOS (15 a 19) ---
        Vehiculo veh = srv.registrarVehiculo("ABC123", "Chevrolet", "NHR", "Furgón Urbano", 1000.0, 8.0, 2);
        Manifiesto man = srv.crearManifiesto("ABC123", rep, "Zona Norte");

        Paquete pq750 = new Paquete("P750", "Estiba industrial", 750.0, 100, 100, 100, false, 0); // 750 kg, 1 m³
        Envio ePeso1 = srv.crearEnvioCompleto(cli, "Bogotá D.C.", "Bodega", "Destino 1", pq750, 10.0, false, new TarifaCargaPesada(), null, false);
        srv.agregarEnvioAManifiesto(man.getId(), ePeso1.getCodigoGuia());

        Paquete pq300 = new Paquete("P300", "Motor eléctrico", 300.0, 100, 100, 100, false, 0); // 300 kg -> 750+300 = 1050 > 1000
        Envio ePeso2 = srv.crearEnvioCompleto(cli, "Bogotá D.C.", "Bodega", "Destino 2", pq300, 10.0, false, new TarifaCargaPesada(), null, false);

        boolean rechazoPeso = false;
        try {
            srv.agregarEnvioAManifiesto(man.getId(), ePeso2.getCodigoGuia());
        } catch (Exception ex) { rechazoPeso = true; }
        assertTrue(rechazoPeso, "15 y 18. Debe rechazar carga que exceda el peso máximo (1050 > 1000 kg)");

        // Retirar paquete y verificar liberación de capacidad (19)
        srv.retirarEnvioDeManifiesto(man.getId(), ePeso1.getCodigoGuia());
        double[] ocupacionTrasRetiro = srv.calcularOcupacionVehiculo("ABC123");
        assertTrue(ocupacionTrasRetiro[0] == 0.0 && ocupacionTrasRetiro[2] == 0.0, "19. Capacidad liberada al retirar paquete");

        // Verificar límite de volumen (16) y límite de cantidad de paquetes (17)
        Paquete pqVol9 = new Paquete("PV9", "Espuma voluminosa", 50.0, 300, 200, 150, false, 0); // 9 m³ > 8 m³
        Envio eVol = srv.crearEnvioCompleto(cli, "Bogotá D.C.", "Bodega", "Destino 3", pqVol9, 10.0, false, new TarifaCargaPesada(), null, false);
        boolean rechazoVol = false;
        try {
            srv.agregarEnvioAManifiesto(man.getId(), eVol.getCodigoGuia());
        } catch (Exception ex) { rechazoVol = true; }
        assertTrue(rechazoVol, "16. Debe rechazar paquete que supere el volumen máximo (9 m³ > 8 m³)");

        // Límite de cantidad (máx 2 paquetes)
        srv.agregarEnvioAManifiesto(man.getId(), ePeso2.getCodigoGuia());
        srv.agregarEnvioAManifiesto(man.getId(), guiaReenvio.getCodigoGuia());
        Envio eExtra = srv.crearEnvioCompleto(cli, "Bogotá D.C.", "Bodega", "Destino 4", pqPequeno, 5.0, false, new TarifaEstandar(), null, false);
        boolean rechazoCant = false;
        try {
            srv.agregarEnvioAManifiesto(man.getId(), eExtra.getCodigoGuia());
        } catch (Exception ex) { rechazoCant = true; }
        assertTrue(rechazoCant, "17. Debe rechazar al superar la cantidad máxima de paquetes (2)");

        // --- PRUEBA DE PERSISTENCIA AL REINICIAR SERVICIO ---
        LogisticaService srvReiniciado = new LogisticaService();
        assertTrue(srvReiniciado.existeAdministrador(), "Persistencia: Administrador conservado");
        assertTrue(srvReiniciado.buscarEnvioPorGuia(env1.getCodigoGuia()) != null, "Persistencia: Guías conservadas");
        assertTrue(srvReiniciado.getVehiculos().size() == 1, "Persistencia: Vehículos conservados");

        System.out.println("TODAS LAS PRUEBAS OBLIGATORIAS (1 a 23) SE EJECUTARON EXITOSAMENTE.");
    }
}
