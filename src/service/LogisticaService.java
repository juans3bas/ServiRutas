package service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import model.*;
import patterns.state.EstadoEnvioFactory;
import patterns.strategy.*;
import repository.LogisticaRepository;
import validation.CapacidadValidator;

public class LogisticaService {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final LogisticaRepository repository;
    private final TarifaConfig tarifaConfig;
    private final CapacidadValidator capacidadValidator;

    public LogisticaService() {
        this.repository = new LogisticaRepository();
        this.tarifaConfig = new TarifaConfig();
        this.capacidadValidator = new CapacidadValidator();
    }

    public TarifaConfig getTarifaConfig() { return tarifaConfig; }
    public boolean isSqliteActivo() { return repository.isSqliteActivo(); }

    public void actualizarConfiguracionTarifas() {
        tarifaConfig.guardarEnArchivo();
    }

    private String ahora() {
        return LocalDateTime.now().format(FMT);
    }

    private void registrarTraza(String codigoGuia, String evento, String detalle, String actor) {
        String id = "TRZ-" + (repository.getTrazabilidad().size() + 1);
        repository.getTrazabilidad().add(new RegistroTrazabilidad(id, codigoGuia, evento, detalle, actor, ahora()));
    }

    // ==================== USUARIOS ====================
    public boolean existeAdministrador() {
        return repository.getAdministrador() != null;
    }

    public Administrador registrarPrimerAdministrador(String nombre, String correo, String password) throws Exception {
        if (nombre == null || nombre.trim().isEmpty()) throw new Exception("El nombre completo es obligatorio.");
        if (correo == null || !correo.contains("@")) throw new Exception("Ingrese un correo electrónico válido.");
        if (password == null || password.length() < 4) throw new Exception("La contraseña debe tener al menos 4 caracteres.");
        Administrador admin = new Administrador("ADM-01", nombre.trim(), correo.trim(), password);
        repository.setAdministrador(admin);
        repository.guardarTransaccion();
        return admin;
    }

    public Administrador autenticarAdministrador(String correo, String password) {
        Administrador admin = repository.getAdministrador();
        if (admin != null && admin.getCorreo().equalsIgnoreCase(correo.trim()) && admin.getPassword().equals(password)) {
            return admin;
        }
        return null;
    }

    public Repartidor registrarRepartidor(String nombre, String correo, String password, String vehiculo, String placa) throws Exception {
        if (nombre.trim().isEmpty() || correo.trim().isEmpty() || password.trim().isEmpty()
                || vehiculo.trim().isEmpty() || placa.trim().isEmpty()) {
            throw new Exception("Todos los campos del repartidor son obligatorios.");
        }
        for (Repartidor r : repository.getRepartidores()) {
            if (r.getCorreo().equalsIgnoreCase(correo.trim())) {
                throw new Exception("Ya existe un repartidor registrado con ese correo.");
            }
        }
        String id = "REP-" + String.format("%02d", repository.getRepartidores().size() + 1);
        Repartidor nuevo = new Repartidor(id, nombre.trim(), correo.trim(), password, vehiculo.trim(), placa.trim().toUpperCase());
        repository.getRepartidores().add(nuevo);
        repository.guardarTransaccion();
        return nuevo;
    }

    public Repartidor autenticarRepartidor(String correo, String password) {
        for (Repartidor r : repository.getRepartidores()) {
            if (r.getCorreo().equalsIgnoreCase(correo.trim()) && r.getPassword().equals(password)) {
                return r;
            }
        }
        return null;
    }

    public Cliente registrarCliente(String nombre, String correo, String password, String telefono, String direccion) throws Exception {
        return registrarCliente(nombre, correo, password, telefono, direccion, "Bogotá D.C.");
    }

    public Cliente registrarCliente(String nombre, String correo, String password, String telefono, String direccion, String ciudad) throws Exception {
        if (nombre.trim().isEmpty() || correo.trim().isEmpty() || password.trim().isEmpty()) {
            throw new Exception("Nombre, correo y contraseña del cliente son obligatorios.");
        }
        for (Cliente c : repository.getClientes()) {
            if (c.getCorreo().equalsIgnoreCase(correo.trim())) {
                throw new Exception("Ya existe una cuenta de cliente con ese correo.");
            }
        }
        String id = "CLI-" + String.format("%02d", repository.getClientes().size() + 1);
        Cliente nuevo = new Cliente(id, nombre.trim(), correo.trim(), password, telefono.trim(), direccion.trim(), ciudad);
        repository.getClientes().add(nuevo);
        repository.guardarTransaccion();
        return nuevo;
    }

    public Cliente autenticarCliente(String correo, String password) {
        for (Cliente c : repository.getClientes()) {
            if (c.getCorreo().equalsIgnoreCase(correo.trim()) && c.getPassword().equals(password)) {
                return c;
            }
        }
        return null;
    }

    // ==================== COTIZACIÓN Y ENVÍOS ====================
    public DesgloseCotizacion cotizarEnvio(Paquete paquete, double distanciaKm,
                                           boolean contraEntrega, boolean esReenvio,
                                           EstrategiaTarifa estrategia) throws Exception {
        if (paquete == null) throw new Exception("Datos de paquete inválidos.");
        if (paquete.getPesoRealKg() <= 0 || distanciaKm <= 0) {
            throw new Exception("El peso y la distancia deben ser mayores a 0.");
        }
        if (paquete.getLargoCm() <= 0 || paquete.getAnchoCm() <= 0 || paquete.getAltoCm() <= 0) {
            throw new Exception("Las dimensiones (largo, ancho y alto) deben ser mayores a 0 cm.");
        }
        return estrategia.calcularDesglose(paquete, distanciaKm, contraEntrega, esReenvio, tarifaConfig);
    }

    // Compatibilidad con firma anterior
    public Envio solicitarEnvioCliente(Cliente cliente, String origen, String destino,
                                       String descripcion, double pesoKg, double distanciaKm,
                                       EstrategiaTarifa estrategia) throws Exception {
        Paquete p = new Paquete("PK-TMP", descripcion, pesoKg, 20, 15, 10, false, 0);
        return solicitarEnvioCliente(cliente, "Bogotá D.C.", origen, destino, p, false, estrategia);
    }

    public Envio solicitarEnvioCliente(Cliente cliente, String ciudadDestino, String origen, String destino,
                                       Paquete paquete, boolean contraEntrega,
                                       EstrategiaTarifa estrategia) throws Exception {
        if (cliente == null) throw new Exception("Debe iniciar sesión como cliente para solicitar un envío.");
        if (origen.trim().isEmpty() || destino.trim().isEmpty() || paquete.getDescripcion().trim().isEmpty()) {
            throw new Exception("Origen, destino y descripción del paquete son obligatorios.");
        }
        DesgloseCotizacion desglose = cotizarEnvio(paquete, paquete.getPesoRealKg() > 0 ?
                (paquete.getLargoCm() > 0 ? 10.0 : 10.0) : 10.0, contraEntrega, false, estrategia);
        throw new Exception("Use la sobrecarga con distanciaKm explícita.");
    }

    public Envio crearEnvioCompleto(Cliente cliente, String ciudadDestino, String origen, String destino,
                                    Paquete paquete, double distanciaKm, boolean contraEntrega,
                                    EstrategiaTarifa estrategia, String guiaOriginal, boolean esReenvio) throws Exception {
        if (cliente == null) throw new Exception("Debe iniciar sesión como cliente para solicitar un envío.");
        if (origen.trim().isEmpty() || destino.trim().isEmpty() || paquete.getDescripcion().trim().isEmpty()) {
            throw new Exception("Origen, destino y descripción del paquete son obligatorios.");
        }
        DesgloseCotizacion desglose = cotizarEnvio(paquete, distanciaKm, contraEntrega, esReenvio, estrategia);
        String guia = generarSiguienteGuia();
        Paquete pkgFinal = new Paquete("PK-" + guia, paquete.getDescripcion().trim(),
                paquete.getPesoRealKg(), paquete.getLargoCm(), paquete.getAnchoCm(), paquete.getAltoCm(),
                paquete.isFragil(), paquete.getValorDeclarado());

        Envio envio = new Envio(guia, cliente, ciudadDestino, origen.trim(), destino.trim(),
                pkgFinal, estrategia.getNombreEstrategia(), contraEntrega, desglose, guiaOriginal, esReenvio);
        repository.getEnvios().add(envio);

        String msgTraza = esReenvio
                ? "Envío generado por aprobación de reenvío de guía original " + guiaOriginal + ". Total: $" + String.format("%,.0f", envio.getCostoTotal())
                : "Solicitud de envío creada por cliente. Total cotizado: $" + String.format("%,.0f", envio.getCostoTotal());
        registrarTraza(guia, "CREACION_GUIA", msgTraza, cliente.getNombreCompleto());
        repository.guardarTransaccion();
        return envio;
    }

    private String generarSiguienteGuia() {
        int max = 1000;
        for (Envio e : repository.getEnvios()) {
            String num = e.getCodigoGuia().replaceAll("[^0-9]", "");
            if (!num.isEmpty()) {
                max = Math.max(max, Integer.parseInt(num));
            }
        }
        return "SR-" + (max + 1);
    }

    public void asignarRepartidorAEnvio(String codigoGuia, Repartidor repartidor) throws Exception {
        Envio envio = buscarEnvioPorGuia(codigoGuia);
        if (envio == null) throw new Exception("No se encontró el envío con guía: " + codigoGuia);
        if (repartidor == null) throw new Exception("Debe seleccionar un repartidor válido.");
        if (!envio.puedeIntentarEntregaNormal()) {
            throw new Exception("La guía " + codigoGuia + " se encuentra en estado " + envio.getEstado() + " y no admite asignación normal.");
        }
        envio.setRepartidorAsignado(repartidor);
        if ("PENDIENTE".equals(envio.getEstado())) {
            envio.setEstado("ASIGNADO");
        }
        registrarTraza(codigoGuia, "ASIGNACION_REPARTIDOR",
                "Asignado al repartidor " + repartidor.getNombreCompleto() + " [" + repartidor.getPlaca() + "]",
                "Administrador");
        repository.guardarTransaccion();
    }

    // ==================== NOVEDADES Y SISTEMA DE 3 INTENTOS ====================
    public void iniciarRutaRepartidor(String codigoGuia, Repartidor repartidor) throws Exception {
        Envio envio = validarPropiedadRepartidor(codigoGuia, repartidor);
        EstadoEnvioFactory.obtenerEstado(envio.getEstado()).iniciarRuta(envio);
        registrarTraza(codigoGuia, "EN_CAMINO",
                "El repartidor inició el desplazamiento hacia destino (Intento #" + (envio.getIntentosRealizados() + 1) + " de 3).",
                repartidor.getNombreCompleto());
        repository.guardarTransaccion();
    }

    public void confirmarEntregaRepartidor(String codigoGuia, Repartidor repartidor, String observacion) throws Exception {
        Envio envio = validarPropiedadRepartidor(codigoGuia, repartidor);
        EstadoEnvioFactory.obtenerEstado(envio.getEstado()).confirmarEntrega(envio);

        int numIntento = envio.getIntentosRealizados();
        String idIntento = "INT-" + (repository.getIntentosEntrega().size() + 1);
        String obs = (observacion == null || observacion.trim().isEmpty()) ? "Entrega exitosa al destinatario." : observacion.trim();
        repository.getIntentosEntrega().add(new IntentoEntrega(
                idIntento, codigoGuia, numIntento, "ENTREGADO",
                "Entrega completada", obs, repartidor.getId(), repartidor.getNombreCompleto(), ahora()
        ));

        registrarTraza(codigoGuia, "ENTREGADO",
                "Paquete entregado en el intento #" + numIntento + ". Obs: " + obs,
                repartidor.getNombreCompleto());
        repository.guardarTransaccion();
    }

    public void reportarNovedadEntrega(String codigoGuia, Repartidor repartidor,
                                       String tipoNovedad, String descripcionSituacion,
                                       String observacion) throws Exception {
        Envio envio = validarPropiedadRepartidor(codigoGuia, repartidor);

        if ("DIRECCION_INCORRECTA".equals(tipoNovedad)
                && (descripcionSituacion == null || descripcionSituacion.trim().isEmpty())) {
            throw new Exception("Para 'Dirección incorrecta' debe registrar la descripción de la situación.");
        }
        if ("OTRA_NOVEDAD".equals(tipoNovedad)
                && (descripcionSituacion == null || descripcionSituacion.trim().isEmpty())) {
            throw new Exception("Para 'Otra novedad' debe escribir una descripción del problema.");
        }

        // Transición transaccional de intento fallido (bloquea automáticamente al llegar a 3)
        EstadoEnvioFactory.obtenerEstado(envio.getEstado()).registrarIntentoFallido(envio);

        int numIntento = envio.getIntentosRealizados();
        String idIntento = "INT-" + (repository.getIntentosEntrega().size() + 1);
        String descLimpia = (descripcionSituacion == null || descripcionSituacion.trim().isEmpty())
                ? obtenerEtiquetaNovedad(tipoNovedad)
                : descripcionSituacion.trim();
        String obsLimpia = (observacion == null) ? "" : observacion.trim();

        repository.getIntentosEntrega().add(new IntentoEntrega(
                idIntento, codigoGuia, numIntento, tipoNovedad,
                descLimpia, obsLimpia, repartidor.getId(), repartidor.getNombreCompleto(), ahora()
        ));

        if ("DIRECCION_INCORRECTA".equals(tipoNovedad)) {
            envio.setAlertaAdminNovedad(true);
            registrarTraza(codigoGuia, "ALERTA_ADMIN_DIRECCION",
                    "Notificación urgente al Administrador: Dirección incorrecta en intento #" + numIntento + " (" + descLimpia + ")",
                    repartidor.getNombreCompleto());
        }

        registrarTraza(codigoGuia, "NOVEDAD_" + tipoNovedad,
                String.format("Intento #%d fallido (%s). Situación: %s | Obs: %s | Estado resultante: %s",
                        numIntento, obtenerEtiquetaNovedad(tipoNovedad), descLimpia, obsLimpia, envio.getEstado()),
                repartidor.getNombreCompleto());

        if ("REINTENTOS_AGOTADOS".equals(envio.getEstado())) {
            registrarTraza(codigoGuia, "REINTENTOS_AGOTADOS",
                    "Se alcanzaron los 3 intentos fallidos. Entregas normales bloqueadas; pendiente decisión del cliente (Reenvío o Bodega).",
                    "Sistema");
        }

        repository.guardarTransaccion();
    }

    private String obtenerEtiquetaNovedad(String tipo) {
        switch (tipo) {
            case "CLIENTE_AUSENTE": return "Cliente ausente";
            case "DIRECCION_INCORRECTA": return "Dirección incorrecta";
            default: return "Otra novedad";
        }
    }

    private Envio validarPropiedadRepartidor(String codigoGuia, Repartidor repartidor) throws Exception {
        if (repartidor == null) throw new Exception("Repartidor no autenticado.");
        Envio envio = buscarEnvioPorGuia(codigoGuia);
        if (envio == null) throw new Exception("Guía no encontrada: " + codigoGuia);
        if (envio.getRepartidorAsignado() == null || !envio.getRepartidorAsignado().getId().equals(repartidor.getId())) {
            throw new Exception("Acceso denegado: Solo puede gestionar envíos asignados a su cuenta (" + repartidor.getNombreCompleto() + ").");
        }
        return envio;
    }

    // ==================== ALTERNATIVAS TRAS 3 INTENTOS AGOTADOS ====================
    public DesgloseCotizacion previsualizarCostoReenvio(String codigoGuiaOriginal, String modalidadNombre) throws Exception {
        Envio original = buscarEnvioPorGuia(codigoGuiaOriginal);
        if (original == null) throw new Exception("Guía original no encontrada.");
        EstrategiaTarifa estrategia = resolverEstrategiaPorNombre(modalidadNombre != null ? modalidadNombre : original.getTipoTarifa());
        return cotizarEnvio(original.getPaquete(), original.getDistanciaKm(), original.isContraEntrega(), true, estrategia);
    }

    public SolicitudReenvio solicitarReenvioCliente(String codigoGuiaOriginal, Cliente cliente,
                                                    String nuevaDireccion, String modalidadNombre) throws Exception {
        Envio original = buscarEnvioPorGuia(codigoGuiaOriginal);
        if (original == null) throw new Exception("Guía original no encontrada.");
        if (!original.getCliente().getId().equals(cliente.getId())) {
            throw new Exception("La guía no pertenece al cliente autenticado.");
        }
        if (!"REINTENTOS_AGOTADOS".equals(original.getEstado())) {
            throw new Exception("Solo puede solicitar reenvío cuando el estado sea REINTENTOS AGOTADOS.");
        }
        String dirFinal = (nuevaDireccion == null || nuevaDireccion.trim().isEmpty())
                ? original.getDestino() : nuevaDireccion.trim();
        DesgloseCotizacion desglose = previsualizarCostoReenvio(codigoGuiaOriginal, modalidadNombre);

        EstadoEnvioFactory.obtenerEstado(original.getEstado()).solicitarReenvio(original);

        String idSol = "REE-" + (repository.getSolicitudesReenvio().size() + 1);
        SolicitudReenvio sol = new SolicitudReenvio(
                idSol, codigoGuiaOriginal, cliente.getId(), cliente.getNombreCompleto(),
                dirFinal, desglose.getTotalEnvio(), desglose, ahora()
        );
        repository.getSolicitudesReenvio().add(sol);

        registrarTraza(codigoGuiaOriginal, "SOLICITUD_REENVIO",
                "Cliente solicitó reenvío (" + idSol + ") a dirección '" + dirFinal + "'. Costo adicional aceptado: $" + String.format("%,.0f", desglose.getTotalEnvio()),
                cliente.getNombreCompleto());
        repository.guardarTransaccion();
        return sol;
    }

    public Envio aprobarSolicitudReenvio(String solicitudId, Administrador admin) throws Exception {
        SolicitudReenvio sol = null;
        for (SolicitudReenvio s : repository.getSolicitudesReenvio()) {
            if (s.getId().equalsIgnoreCase(solicitudId.trim())) {
                sol = s;
                break;
            }
        }
        if (sol == null) throw new Exception("Solicitud de reenvío no encontrada.");
        if (!"PENDIENTE_APROBACION".equals(sol.getEstado())) {
            throw new Exception("La solicitud ya fue procesada (" + sol.getEstado() + ").");
        }
        Envio original = buscarEnvioPorGuia(sol.getGuiaOriginal());
        if (original == null) throw new Exception("No se encontró la guía original asociada.");

        EstrategiaTarifa estrategia = resolverEstrategiaPorNombre(
                sol.getDesglose() != null ? sol.getDesglose().getModalidad() : original.getTipoTarifa());

        Envio nuevoEnvio = crearEnvioCompleto(
                original.getCliente(), original.getCiudadDestino(),
                original.getOrigen(), sol.getNuevaDireccion(),
                original.getPaquete(), original.getDistanciaKm(),
                original.isContraEntrega(), estrategia,
                original.getCodigoGuia(), true
        );

        sol.setEstado("APROBADA");
        sol.setNuevaGuia(nuevoEnvio.getCodigoGuia());
        sol.setFechaResolucion(ahora());
        sol.setAprobadoPor(admin.getNombreCompleto());
        original.setEstado("REENVIO_GENERADO");

        registrarTraza(original.getCodigoGuia(), "REENVIO_APROBADO",
                "Administrador aprobó solicitud " + sol.getId() + ". Nueva guía generada: " + nuevoEnvio.getCodigoGuia(),
                admin.getNombreCompleto());
        repository.guardarTransaccion();
        return nuevoEnvio;
    }

    public void elegirRecogidaEnBodega(String codigoGuia, String actor) throws Exception {
        Envio envio = buscarEnvioPorGuia(codigoGuia);
        if (envio == null) throw new Exception("Guía no encontrada.");
        String bodega = "Bodega Central ServiRutas — " + envio.getCiudadDestino() + " (Cra. 30 # 45-18, Horario L-S 8:00 a 18:00)";
        String fecha = ahora();
        EstadoEnvioFactory.obtenerEstado(envio.getEstado()).habilitarRecogidaBodega(envio, bodega, fecha);

        registrarTraza(codigoGuia, "DISPONIBLE_BODEGA",
                "Cliente eligió recogida presencial. Disponible desde " + fecha + " en " + bodega,
                actor);
        repository.guardarTransaccion();
    }

    public void registrarEntregaEnBodega(String codigoGuia, Administrador admin, String personaReclama) throws Exception {
        Envio envio = buscarEnvioPorGuia(codigoGuia);
        if (envio == null) throw new Exception("Guía no encontrada.");
        if (personaReclama == null || personaReclama.trim().isEmpty()) {
            throw new Exception("Debe indicar el nombre/documento de quien reclama el paquete en bodega.");
        }
        String fecha = ahora();
        String responsable = admin.getNombreCompleto() + " (Reclamado por: " + personaReclama.trim() + ")";
        EstadoEnvioFactory.obtenerEstado(envio.getEstado()).entregarEnBodega(envio, responsable, fecha);

        registrarTraza(codigoGuia, "ENTREGADO_EN_BODEGA",
                "Paquete reclamado en bodega el " + fecha + ". Registrado por: " + responsable,
                admin.getNombreCompleto());
        repository.guardarTransaccion();
    }

    // ==================== VEHÍCULOS, MANIFIESTOS Y CONTROL DE CAPACIDAD ====================
    public Vehiculo registrarVehiculo(String placa, String marca, String modelo, String tipoVehiculo,
                                      double capPesoKg, double capVolumenM3, int capPaquetes) throws Exception {
        if (placa.trim().isEmpty() || marca.trim().isEmpty() || modelo.trim().isEmpty() || tipoVehiculo.trim().isEmpty()) {
            throw new Exception("Placa, marca, modelo y tipo de vehículo son obligatorios.");
        }
        if (capPesoKg <= 0 || capVolumenM3 <= 0 || capPaquetes <= 0) {
            throw new Exception("Las tres capacidades (peso, volumen y cantidad de paquetes) deben ser mayores a 0.");
        }
        if (repository.buscarVehiculoPorPlaca(placa) != null) {
            throw new Exception("Ya existe un vehículo registrado con la placa " + placa.toUpperCase());
        }
        Vehiculo v = new Vehiculo(placa, marca, modelo, tipoVehiculo, capPesoKg, capVolumenM3, capPaquetes);
        repository.getVehiculos().add(v);
        repository.guardarTransaccion();
        return v;
    }

    public Manifiesto crearManifiesto(String placaVehiculo, Repartidor repartidor, String rutaZona) throws Exception {
        Vehiculo v = repository.buscarVehiculoPorPlaca(placaVehiculo);
        if (v == null) throw new Exception("Debe seleccionar un vehículo registrado.");
        if (repartidor == null) throw new Exception("Debe seleccionar un repartidor para el manifiesto.");
        String id = "MAN-" + String.format("%03d", repository.getManifiestos().size() + 1);
        Manifiesto m = new Manifiesto(id, v.getPlaca(), repartidor.getId(),
                (rutaZona == null || rutaZona.trim().isEmpty()) ? "Ruta Urbana General" : rutaZona.trim());
        repository.getManifiestos().add(m);
        repository.guardarTransaccion();
        return m;
    }

    public void agregarEnvioAManifiesto(String manifiestoId, String codigoGuia) throws Exception {
        Manifiesto m = repository.buscarManifiestoPorId(manifiestoId);
        if (m == null) throw new Exception("Manifiesto no encontrado.");
        if (!"ACTIVO".equals(m.getEstado())) throw new Exception("El manifiesto no está activo.");

        Vehiculo v = repository.buscarVehiculoPorPlaca(m.getPlacaVehiculo());
        Envio envio = buscarEnvioPorGuia(codigoGuia);
        List<Envio> actuales = getEnviosDeManifiesto(manifiestoId);

        CapacidadValidator.ResultadoValidacion res = capacidadValidator.validarAsignacion(
                v, m, actuales, envio, repository.getManifiestos()
        );
        if (!res.valido) {
            throw new Exception(res.mensaje);
        }

        m.getGuiasAsignadas().add(envio.getCodigoGuia());
        envio.setManifiestoId(m.getId());

        Repartidor rep = repository.buscarRepartidorPorId(m.getRepartidorId());
        if (rep != null) {
            envio.setRepartidorAsignado(rep);
            if ("PENDIENTE".equals(envio.getEstado())) {
                envio.setEstado("ASIGNADO");
            }
        }

        registrarTraza(envio.getCodigoGuia(), "ASIGNADO_MANIFIESTO",
                "Agregado al manifiesto " + m.getId() + " (Vehículo " + v.getPlaca() + ").",
                "Administrador");
        repository.guardarTransaccion();
    }

    public void retirarEnvioDeManifiesto(String manifiestoId, String codigoGuia) throws Exception {
        Manifiesto m = repository.buscarManifiestoPorId(manifiestoId);
        if (m == null) throw new Exception("Manifiesto no encontrado.");
        if (!m.getGuiasAsignadas().remove(codigoGuia)) {
            throw new Exception("La guía " + codigoGuia + " no pertenece al manifiesto " + manifiestoId + ".");
        }
        Envio envio = buscarEnvioPorGuia(codigoGuia);
        if (envio != null) {
            envio.setManifiestoId(null);
            registrarTraza(codigoGuia, "RETIRADO_MANIFIESTO",
                    "Retirado del manifiesto " + m.getId() + ". Capacidad del vehículo liberada.",
                    "Administrador");
        }
        repository.guardarTransaccion();
    }

    public List<Envio> getEnviosDeManifiesto(String manifiestoId) {
        Manifiesto m = repository.buscarManifiestoPorId(manifiestoId);
        if (m == null) return Collections.emptyList();
        List<Envio> res = new ArrayList<>();
        for (String guia : m.getGuiasAsignadas()) {
            Envio e = buscarEnvioPorGuia(guia);
            if (e != null) res.add(e);
        }
        return res;
    }

    public double[] calcularOcupacionVehiculo(String placa) {
        double peso = 0.0;
        double vol = 0.0;
        int paquetes = 0;
        for (Manifiesto m : repository.getManifiestos()) {
            if ("ACTIVO".equals(m.getEstado()) && m.getPlacaVehiculo().equalsIgnoreCase(placa)) {
                for (String guia : m.getGuiasAsignadas()) {
                    Envio e = buscarEnvioPorGuia(guia);
                    if (e != null && !"ENTREGADO".equals(e.getEstado()) && !"ENTREGADO_EN_BODEGA".equals(e.getEstado())) {
                        peso += e.getPaquete().getPesoRealKg();
                        vol += e.getPaquete().calcularVolumenM3();
                        paquetes++;
                    }
                }
            }
        }
        return new double[]{peso, vol, paquetes};
    }

    public EstrategiaTarifa resolverEstrategiaPorNombre(String nombre) {
        if ("Exprés Prioritaria".equalsIgnoreCase(nombre)) return new TarifaExpres();
        if ("Carga Pesada".equalsIgnoreCase(nombre)) return new TarifaCargaPesada();
        return new TarifaEstandar();
    }

    // ==================== CONSULTAS Y MÉTRICAS ====================
    public Envio buscarEnvioPorGuia(String codigoGuia) {
        if (codigoGuia == null) return null;
        for (Envio e : repository.getEnvios()) {
            if (e.getCodigoGuia().equalsIgnoreCase(codigoGuia.trim())) return e;
        }
        return null;
    }

    public List<Envio> getEnvios() { return repository.getEnvios(); }
    public List<Repartidor> getRepartidores() { return repository.getRepartidores(); }
    public List<Cliente> getClientes() { return repository.getClientes(); }
    public List<Vehiculo> getVehiculos() { return repository.getVehiculos(); }
    public List<Manifiesto> getManifiestos() { return repository.getManifiestos(); }
    public List<SolicitudReenvio> getSolicitudesReenvio() { return repository.getSolicitudesReenvio(); }

    public List<Envio> getEnviosPorCliente(Cliente cliente) {
        return repository.getEnvios().stream()
                .filter(e -> e.getCliente().getId().equals(cliente.getId()))
                .collect(Collectors.toList());
    }

    public List<Envio> getEnviosPorRepartidor(Repartidor repartidor) {
        return repository.getEnvios().stream()
                .filter(e -> e.getRepartidorAsignado() != null
                        && e.getRepartidorAsignado().getId().equals(repartidor.getId()))
                .collect(Collectors.toList());
    }

    public List<IntentoEntrega> getIntentosPorGuia(String codigoGuia) {
        return repository.getIntentosEntrega().stream()
                .filter(i -> i.getCodigoGuia().equalsIgnoreCase(codigoGuia))
                .collect(Collectors.toList());
    }

    public List<RegistroTrazabilidad> getTrazabilidadPorGuia(String codigoGuia) {
        return repository.getTrazabilidad().stream()
                .filter(t -> t.getCodigoGuia().equalsIgnoreCase(codigoGuia))
                .collect(Collectors.toList());
    }

    public Map<String, Integer> obtenerEstadisticasDashboard() {
        Map<String, Integer> stats = new LinkedHashMap<>();
        List<Envio> todos = repository.getEnvios();
        stats.put("TOTAL_GUIAS", todos.size());
        stats.put("PENDIENTES", (int) todos.stream().filter(e -> "PENDIENTE".equals(e.getEstado()) || "ASIGNADO".equals(e.getEstado())).count());
        stats.put("EN_REPARTO", (int) todos.stream().filter(e -> "EN_CAMINO".equals(e.getEstado()) || e.getEstado().startsWith("NOVEDAD_INTENTO")).count());
        stats.put("ENTREGADOS", (int) todos.stream().filter(e -> "ENTREGADO".equals(e.getEstado()) || "ENTREGADO_EN_BODEGA".equals(e.getEstado())).count());
        stats.put("NOVEDADES", (int) repository.getIntentosEntrega().stream().filter(i -> !"ENTREGADO".equals(i.getTipoResultado())).count());
        stats.put("REINTENTOS_AGOTADOS", (int) todos.stream().filter(e -> "REINTENTOS_AGOTADOS".equals(e.getEstado())).count());
        stats.put("SOLICITUDES_REENVIO", (int) repository.getSolicitudesReenvio().stream().filter(s -> "PENDIENTE_APROBACION".equals(s.getEstado())).count());
        stats.put("PENDIENTES_BODEGA", (int) todos.stream().filter(e -> "DISPONIBLE_PARA_RECOGIDA".equals(e.getEstado())).count());

        int vehDisponibles = 0;
        int vehCompletos = 0;
        for (Vehiculo v : repository.getVehiculos()) {
            double[] oc = calcularOcupacionVehiculo(v.getPlaca());
            boolean lleno = oc[0] >= v.getCapacidadMaximaPesoKg() * 0.99
                    || oc[1] >= v.getCapacidadMaximaVolumenM3() * 0.99
                    || oc[2] >= v.getCapacidadMaximaPaquetes();
            if (lleno) vehCompletos++;
            else vehDisponibles++;
        }
        stats.put("VEHICULOS_DISPONIBLES", vehDisponibles);
        stats.put("VEHICULOS_COMPLETOS", vehCompletos);
        return stats;
    }

    public void actualizarEstadoEnvio(String codigoGuia, String nuevoEstado) throws Exception {
        Envio envio = buscarEnvioPorGuia(codigoGuia);
        if (envio == null) throw new Exception("Guía no encontrada: " + codigoGuia);
        envio.setEstado(nuevoEstado);
        repository.guardarTransaccion();
    }
    public Vehiculo buscarVehiculoPorPlaca(String placa) {
        return repository.buscarVehiculoPorPlaca(placa);
    }
}
