package patterns.state;

import model.Envio;

public final class EstadoEnvioFactory {
    private EstadoEnvioFactory() {}

    public static EstadoEnvioState obtenerEstado(String estado) {
        if (estado == null) return new EstadoOperativo("PENDIENTE");
        switch (estado) {
            case "ENTREGADO":
                return new EstadoFinal("ENTREGADO", "El envío ya fue entregado satisfactoriamente.");
            case "ENTREGADO_EN_BODEGA":
                return new EstadoFinal("ENTREGADO_EN_BODEGA", "El envío ya fue reclamado en bodega.");
            case "REINTENTOS_AGOTADOS":
                return new EstadoReintentosAgotados();
            case "DISPONIBLE_PARA_RECOGIDA":
                return new EstadoDisponibleBodega();
            case "REENVIO_SOLICITADO":
                return new EstadoFinal("REENVIO_SOLICITADO", "El envío tiene una solicitud de reenvío en curso.");
            case "REENVIO_GENERADO":
                return new EstadoFinal("REENVIO_GENERADO", "Este envío fue cerrado tras aprobarse su reenvío.");
            default:
                return new EstadoOperativo(estado);
        }
    }

    private static class EstadoOperativo implements EstadoEnvioState {
        private final String nombre;
        EstadoOperativo(String nombre) { this.nombre = nombre; }

        @Override public String getNombreEstado() { return nombre; }

        @Override
        public void iniciarRuta(Envio envio) throws Exception {
            if (!envio.puedeIntentarEntregaNormal()) {
                throw new Exception("El envío en estado " + nombre + " no puede ponerse en camino.");
            }
            envio.setEstado("EN_CAMINO");
        }

        @Override
        public void confirmarEntrega(Envio envio) throws Exception {
            if (!envio.puedeIntentarEntregaNormal()) {
                throw new Exception("No se puede confirmar entrega en el estado actual: " + nombre);
            }
            envio.setIntentosRealizados(envio.getIntentosRealizados() + 1);
            envio.setEstado("ENTREGADO");
        }

        @Override
        public void registrarIntentoFallido(Envio envio) throws Exception {
            if (!envio.puedeIntentarEntregaNormal()) {
                throw new Exception("El envío ya agotó los 3 intentos o no admite más intentos normales.");
            }
            int nuevoIntento = envio.getIntentosRealizados() + 1;
            envio.setIntentosRealizados(nuevoIntento);
            if (nuevoIntento >= Envio.MAX_INTENTOS) {
                envio.setEstado("REINTENTOS_AGOTADOS");
            } else {
                envio.setEstado("NOVEDAD_INTENTO_" + nuevoIntento);
            }
        }

        @Override
        public void solicitarReenvio(Envio envio) throws Exception {
            throw new Exception("Solo se puede solicitar reenvío cuando el paquete tiene REINTENTOS AGOTADOS.");
        }

        @Override
        public void habilitarRecogidaBodega(Envio envio, String infoBodega, String fecha) throws Exception {
            throw new Exception("Solo se puede pasar a recogida en bodega cuando el paquete tiene REINTENTOS AGOTADOS.");
        }

        @Override
        public void entregarEnBodega(Envio envio, String adminNombre, String fecha) throws Exception {
            throw new Exception("El paquete aún no está disponible para recogida en bodega.");
        }
    }

    private static class EstadoReintentosAgotados implements EstadoEnvioState {
        @Override public String getNombreEstado() { return "REINTENTOS_AGOTADOS"; }

        @Override
        public void iniciarRuta(Envio envio) throws Exception {
            throw new Exception("BLOQUEADO: Se agotaron los 3 intentos de entrega. El cliente debe elegir reenvío o recogida en bodega.");
        }

        @Override
        public void confirmarEntrega(Envio envio) throws Exception {
            throw new Exception("BLOQUEADO: Se agotaron los 3 intentos de entrega. No se permiten entregas normales.");
        }

        @Override
        public void registrarIntentoFallido(Envio envio) throws Exception {
            throw new Exception("BLOQUEADO: El paquete ya alcanzó el máximo de 3 intentos fallidos.");
        }

        @Override
        public void solicitarReenvio(Envio envio) {
            envio.setEstado("REENVIO_SOLICITADO");
        }

        @Override
        public void habilitarRecogidaBodega(Envio envio, String infoBodega, String fecha) {
            envio.setInfoBodega(infoBodega);
            envio.setFechaDisponibleBodega(fecha);
            envio.setEstado("DISPONIBLE_PARA_RECOGIDA");
        }

        @Override
        public void entregarEnBodega(Envio envio, String adminNombre, String fecha) throws Exception {
            throw new Exception("Primero debe habilitarse el envío como DISPONIBLE PARA RECOGIDA en bodega.");
        }
    }

    private static class EstadoDisponibleBodega implements EstadoEnvioState {
        @Override public String getNombreEstado() { return "DISPONIBLE_PARA_RECOGIDA"; }

        @Override
        public void iniciarRuta(Envio envio) throws Exception {
            throw new Exception("El paquete está asignado a recogida en bodega, no a ruta de reparto.");
        }

        @Override
        public void confirmarEntrega(Envio envio) throws Exception {
            throw new Exception("La entrega debe registrarse desde el módulo de Recogida en Bodega.");
        }

        @Override
        public void registrarIntentoFallido(Envio envio) throws Exception {
            throw new Exception("El paquete se encuentra en bodega esperando al cliente.");
        }

        @Override
        public void solicitarReenvio(Envio envio) throws Exception {
            throw new Exception("El paquete ya fue programado para recogida en bodega.");
        }

        @Override
        public void habilitarRecogidaBodega(Envio envio, String infoBodega, String fecha) throws Exception {
            throw new Exception("El paquete ya está disponible en bodega.");
        }

        @Override
        public void entregarEnBodega(Envio envio, String adminNombre, String fecha) {
            envio.setEntregadoBodegaPor(adminNombre);
            envio.setFechaEntregaBodega(fecha);
            envio.setEstado("ENTREGADO_EN_BODEGA");
        }
    }

    private static class EstadoFinal implements EstadoEnvioState {
        private final String nombre;
        private final String mensajeBloqueo;
        EstadoFinal(String nombre, String mensajeBloqueo) {
            this.nombre = nombre;
            this.mensajeBloqueo = mensajeBloqueo;
        }
        @Override public String getNombreEstado() { return nombre; }
        @Override public void iniciarRuta(Envio envio) throws Exception { throw new Exception(mensajeBloqueo); }
        @Override public void confirmarEntrega(Envio envio) throws Exception { throw new Exception(mensajeBloqueo); }
        @Override public void registrarIntentoFallido(Envio envio) throws Exception { throw new Exception(mensajeBloqueo); }
        @Override public void solicitarReenvio(Envio envio) throws Exception { throw new Exception(mensajeBloqueo); }
        @Override public void habilitarRecogidaBodega(Envio envio, String b, String f) throws Exception { throw new Exception(mensajeBloqueo); }
        @Override public void entregarEnBodega(Envio envio, String a, String f) throws Exception { throw new Exception(mensajeBloqueo); }
    }
}
