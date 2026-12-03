package validation;

import model.Envio;
import model.Manifiesto;
import model.Vehiculo;

import java.util.List;

public class CapacidadValidator {

    public static class ResultadoValidacion {
        public final boolean valido;
        public final String mensaje;
        public final double pesoActualKg;
        public final double volumenActualM3;
        public final int paquetesActuales;

        public ResultadoValidacion(boolean valido, String mensaje,
                                   double pesoActualKg, double volumenActualM3, int paquetesActuales) {
            this.valido = valido;
            this.mensaje = mensaje;
            this.pesoActualKg = pesoActualKg;
            this.volumenActualM3 = volumenActualM3;
            this.paquetesActuales = paquetesActuales;
        }
    }

    public ResultadoValidacion validarAsignacion(Vehiculo vehiculo, Manifiesto manifiesto,
                                                 List<Envio> enviosEnManifiesto, Envio nuevoEnvio,
                                                 List<Manifiesto> todosLosManifiestos) {
        if (vehiculo == null) {
            return new ResultadoValidacion(false, "El manifiesto no tiene un vehículo válido asociado.", 0, 0, 0);
        }
        if (nuevoEnvio == null) {
            return new ResultadoValidacion(false, "Debe seleccionar un envío válido.", 0, 0, 0);
        }
        if (!nuevoEnvio.puedeIntentarEntregaNormal()) {
            return new ResultadoValidacion(false,
                    "La guía " + nuevoEnvio.getCodigoGuia() + " está en estado " + nuevoEnvio.getEstado() + " y no puede asignarse a ruta.",
                    0, 0, 0);
        }

        // 1. Verificar duplicidad en el mismo manifiesto
        if (manifiesto.getGuiasAsignadas().contains(nuevoEnvio.getCodigoGuia())) {
            return new ResultadoValidacion(false,
                    "Asignación duplicada: la guía " + nuevoEnvio.getCodigoGuia() + " ya pertenece a este manifiesto.",
                    0, 0, 0);
        }

        // 2. Verificar si ya está asignada a otro manifiesto activo
        for (Manifiesto m : todosLosManifiestos) {
            if (!m.getId().equals(manifiesto.getId())
                    && "ACTIVO".equals(m.getEstado())
                    && m.getGuiasAsignadas().contains(nuevoEnvio.getCodigoGuia())) {
                return new ResultadoValidacion(false,
                        "La guía " + nuevoEnvio.getCodigoGuia() + " ya está asignada al manifiesto activo " + m.getId() + ".",
                        0, 0, 0);
            }
        }

        double pesoPaquete = nuevoEnvio.getPaquete().getPesoRealKg();
        double volPaquete = nuevoEnvio.getPaquete().calcularVolumenM3();

        // 3. Validar capacidad individual del paquete frente al vehículo
        if (pesoPaquete > vehiculo.getCapacidadMaximaPesoKg()) {
            return new ResultadoValidacion(false,
                    String.format("El paquete (%.2f kg) excede por sí solo la capacidad máxima de peso del vehículo %s (%.2f kg).",
                            pesoPaquete, vehiculo.getPlaca(), vehiculo.getCapacidadMaximaPesoKg()),
                    0, 0, 0);
        }
        if (volPaquete > vehiculo.getCapacidadMaximaVolumenM3()) {
            return new ResultadoValidacion(false,
                    String.format("El paquete (%.3f m³) excede por sí solo el volumen máximo del vehículo %s (%.3f m³).",
                            volPaquete, vehiculo.getPlaca(), vehiculo.getCapacidadMaximaVolumenM3()),
                    0, 0, 0);
        }
        if (1 > vehiculo.getCapacidadMaximaPaquetes()) {
            return new ResultadoValidacion(false,
                    "El vehículo " + vehiculo.getPlaca() + " tiene capacidad máxima de 0 paquetes.",
                    0, 0, 0);
        }

        // 4. Calcular carga actual acumulada
        double pesoActual = 0.0;
        double volActual = 0.0;
        int cantActual = enviosEnManifiesto.size();

        for (Envio e : enviosEnManifiesto) {
            pesoActual += e.getPaquete().getPesoRealKg();
            volActual += e.getPaquete().calcularVolumenM3();
        }

        double pesoProyectado = pesoActual + pesoPaquete;
        double volProyectado = volActual + volPaquete;
        int cantProyectada = cantActual + 1;

        if (pesoProyectado > vehiculo.getCapacidadMaximaPesoKg()) {
            return new ResultadoValidacion(false,
                    String.format("LÍMITE DE PESO SUPERADO en %s: actual %.2f kg + nuevo %.2f kg = %.2f kg (Máximo: %.2f kg).",
                            vehiculo.getPlaca(), pesoActual, pesoPaquete, pesoProyectado, vehiculo.getCapacidadMaximaPesoKg()),
                    pesoActual, volActual, cantActual);
        }

        if (volProyectado > vehiculo.getCapacidadMaximaVolumenM3()) {
            return new ResultadoValidacion(false,
                    String.format("LÍMITE DE VOLUMEN SUPERADO en %s: actual %.3f m³ + nuevo %.3f m³ = %.3f m³ (Máximo: %.3f m³).",
                            vehiculo.getPlaca(), volActual, volPaquete, volProyectado, vehiculo.getCapacidadMaximaVolumenM3()),
                    pesoActual, volActual, cantActual);
        }

        if (cantProyectada > vehiculo.getCapacidadMaximaPaquetes()) {
            return new ResultadoValidacion(false,
                    String.format("LÍMITE DE PAQUETES SUPERADO en %s: actual %d + 1 = %d paquetes (Máximo: %d).",
                            vehiculo.getPlaca(), cantActual, cantProyectada, vehiculo.getCapacidadMaximaPaquetes()),
                    pesoActual, volActual, cantActual);
        }

        return new ResultadoValidacion(true, "Capacidad verificada correctamente.",
                pesoProyectado, volProyectado, cantProyectada);
    }
}
