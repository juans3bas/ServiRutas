package model;

import java.io.*;
import java.util.Properties;

/**
 * Parámetros configurables de cotización para demostración logística.
 * Se persisten en config_tarifas.properties para que el administrador pueda
 * ajustarlos sin modificar ni recompilar el código fuente.
 */
public class TarifaConfig {
    private static final String CONFIG_FILE = "data/config_tarifas.properties";

    // Tarifas base por modalidad (incluyen primeros kmBaseIncluidos y pesoBaseIncluidoKg)
    private double tarifaBaseEstandar = 6500.0;
    private double tarifaBaseExpres = 10500.0;
    private double tarifaBaseCargaPesada = 18000.0;

    // Franquicia incluida en la tarifa base (evita doble cobro)
    private double kmBaseIncluidos = 5.0;
    private double pesoBaseIncluidoKg = 2.0;

    // Costos por km adicional (después de kmBaseIncluidos)
    private double costoKmAdicionalEstandar = 320.0;
    private double costoKmAdicionalExpres = 480.0;
    private double costoKmAdicionalCargaPesada = 650.0;

    // Costos por kg adicional facturable (después de pesoBaseIncluidoKg)
    private double costoKgAdicionalEstandar = 850.0;
    private double costoKgAdicionalExpres = 1250.0;
    private double costoKgAdicionalCargaPesada = 1600.0;

    // Divisor volumétrico estándar (cm³ / divisor = kg volumétricos)
    private double divisorVolumetrico = 5000.0;

    // Servicios adicionales opcionales y claramente justificados
    private double recargoFragil = 2500.0;
    private double porcentajeSeguroDeclarado = 0.01; // 1.0% sobre valor declarado
    private double recargoContraEntrega = 3000.0;
    private double porcentajeDescuentoReenvio = 0.15; // 15% descuento comercial en reenvío

    public TarifaConfig() {
        cargarDesdeArchivo();
    }

    public void cargarDesdeArchivo() {
        File f = new File(CONFIG_FILE);
        if (!f.exists()) {
            guardarEnArchivo();
            return;
        }
        Properties p = new Properties();
        try (FileInputStream fis = new FileInputStream(f)) {
            p.load(fis);
            tarifaBaseEstandar = Double.parseDouble(p.getProperty("tarifaBaseEstandar", String.valueOf(tarifaBaseEstandar)));
            tarifaBaseExpres = Double.parseDouble(p.getProperty("tarifaBaseExpres", String.valueOf(tarifaBaseExpres)));
            tarifaBaseCargaPesada = Double.parseDouble(p.getProperty("tarifaBaseCargaPesada", String.valueOf(tarifaBaseCargaPesada)));
            kmBaseIncluidos = Double.parseDouble(p.getProperty("kmBaseIncluidos", String.valueOf(kmBaseIncluidos)));
            pesoBaseIncluidoKg = Double.parseDouble(p.getProperty("pesoBaseIncluidoKg", String.valueOf(pesoBaseIncluidoKg)));
            costoKmAdicionalEstandar = Double.parseDouble(p.getProperty("costoKmAdicionalEstandar", String.valueOf(costoKmAdicionalEstandar)));
            costoKmAdicionalExpres = Double.parseDouble(p.getProperty("costoKmAdicionalExpres", String.valueOf(costoKmAdicionalExpres)));
            costoKmAdicionalCargaPesada = Double.parseDouble(p.getProperty("costoKmAdicionalCargaPesada", String.valueOf(costoKmAdicionalCargaPesada)));
            costoKgAdicionalEstandar = Double.parseDouble(p.getProperty("costoKgAdicionalEstandar", String.valueOf(costoKgAdicionalEstandar)));
            costoKgAdicionalExpres = Double.parseDouble(p.getProperty("costoKgAdicionalExpres", String.valueOf(costoKgAdicionalExpres)));
            costoKgAdicionalCargaPesada = Double.parseDouble(p.getProperty("costoKgAdicionalCargaPesada", String.valueOf(costoKgAdicionalCargaPesada)));
            divisorVolumetrico = Double.parseDouble(p.getProperty("divisorVolumetrico", String.valueOf(divisorVolumetrico)));
            recargoFragil = Double.parseDouble(p.getProperty("recargoFragil", String.valueOf(recargoFragil)));
            porcentajeSeguroDeclarado = Double.parseDouble(p.getProperty("porcentajeSeguroDeclarado", String.valueOf(porcentajeSeguroDeclarado)));
            recargoContraEntrega = Double.parseDouble(p.getProperty("recargoContraEntrega", String.valueOf(recargoContraEntrega)));
            porcentajeDescuentoReenvio = Double.parseDouble(p.getProperty("porcentajeDescuentoReenvio", String.valueOf(porcentajeDescuentoReenvio)));
        } catch (Exception ignored) {
        }
    }

    public void guardarEnArchivo() {
        File dir = new File("data");
        if (!dir.exists()) dir.mkdirs();
        Properties p = new Properties();
        p.setProperty("tarifaBaseEstandar", String.valueOf(tarifaBaseEstandar));
        p.setProperty("tarifaBaseExpres", String.valueOf(tarifaBaseExpres));
        p.setProperty("tarifaBaseCargaPesada", String.valueOf(tarifaBaseCargaPesada));
        p.setProperty("kmBaseIncluidos", String.valueOf(kmBaseIncluidos));
        p.setProperty("pesoBaseIncluidoKg", String.valueOf(pesoBaseIncluidoKg));
        p.setProperty("costoKmAdicionalEstandar", String.valueOf(costoKmAdicionalEstandar));
        p.setProperty("costoKmAdicionalExpres", String.valueOf(costoKmAdicionalExpres));
        p.setProperty("costoKmAdicionalCargaPesada", String.valueOf(costoKmAdicionalCargaPesada));
        p.setProperty("costoKgAdicionalEstandar", String.valueOf(costoKgAdicionalEstandar));
        p.setProperty("costoKgAdicionalExpres", String.valueOf(costoKgAdicionalExpres));
        p.setProperty("costoKgAdicionalCargaPesada", String.valueOf(costoKgAdicionalCargaPesada));
        p.setProperty("divisorVolumetrico", String.valueOf(divisorVolumetrico));
        p.setProperty("recargoFragil", String.valueOf(recargoFragil));
        p.setProperty("porcentajeSeguroDeclarado", String.valueOf(porcentajeSeguroDeclarado));
        p.setProperty("recargoContraEntrega", String.valueOf(recargoContraEntrega));
        p.setProperty("porcentajeDescuentoReenvio", String.valueOf(porcentajeDescuentoReenvio));
        try (FileOutputStream fos = new FileOutputStream(CONFIG_FILE)) {
            p.store(fos, "Configuracion de Tarifas ServiRutas Colombia S.A.S. (Valores de demostracion)");
        } catch (Exception ignored) {
        }
    }

    // Getters y Setters
    public double getTarifaBaseEstandar() { return tarifaBaseEstandar; }
    public void setTarifaBaseEstandar(double v) { this.tarifaBaseEstandar = v; }
    public double getTarifaBaseExpres() { return tarifaBaseExpres; }
    public void setTarifaBaseExpres(double v) { this.tarifaBaseExpres = v; }
    public double getTarifaBaseCargaPesada() { return tarifaBaseCargaPesada; }
    public void setTarifaBaseCargaPesada(double v) { this.tarifaBaseCargaPesada = v; }
    public double getKmBaseIncluidos() { return kmBaseIncluidos; }
    public void setKmBaseIncluidos(double v) { this.kmBaseIncluidos = v; }
    public double getPesoBaseIncluidoKg() { return pesoBaseIncluidoKg; }
    public void setPesoBaseIncluidoKg(double v) { this.pesoBaseIncluidoKg = v; }
    public double getCostoKmAdicionalEstandar() { return costoKmAdicionalEstandar; }
    public void setCostoKmAdicionalEstandar(double v) { this.costoKmAdicionalEstandar = v; }
    public double getCostoKmAdicionalExpres() { return costoKmAdicionalExpres; }
    public void setCostoKmAdicionalExpres(double v) { this.costoKmAdicionalExpres = v; }
    public double getCostoKmAdicionalCargaPesada() { return costoKmAdicionalCargaPesada; }
    public void setCostoKmAdicionalCargaPesada(double v) { this.costoKmAdicionalCargaPesada = v; }
    public double getCostoKgAdicionalEstandar() { return costoKgAdicionalEstandar; }
    public void setCostoKgAdicionalEstandar(double v) { this.costoKgAdicionalEstandar = v; }
    public double getCostoKgAdicionalExpres() { return costoKgAdicionalExpres; }
    public void setCostoKgAdicionalExpres(double v) { this.costoKgAdicionalExpres = v; }
    public double getCostoKgAdicionalCargaPesada() { return costoKgAdicionalCargaPesada; }
    public void setCostoKgAdicionalCargaPesada(double v) { this.costoKgAdicionalCargaPesada = v; }
    public double getDivisorVolumetrico() { return divisorVolumetrico; }
    public void setDivisorVolumetrico(double v) { this.divisorVolumetrico = v; }
    public double getRecargoFragil() { return recargoFragil; }
    public void setRecargoFragil(double v) { this.recargoFragil = v; }
    public double getPorcentajeSeguroDeclarado() { return porcentajeSeguroDeclarado; }
    public void setPorcentajeSeguroDeclarado(double v) { this.porcentajeSeguroDeclarado = v; }
    public double getRecargoContraEntrega() { return recargoContraEntrega; }
    public void setRecargoContraEntrega(double v) { this.recargoContraEntrega = v; }
    public double getPorcentajeDescuentoReenvio() { return porcentajeDescuentoReenvio; }
    public void setPorcentajeDescuentoReenvio(double v) { this.porcentajeDescuentoReenvio = v; }
}
