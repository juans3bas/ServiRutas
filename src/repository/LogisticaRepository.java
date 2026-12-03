package repository;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.sql.*;
import java.util.*;
import model.*;
import persistence.DatabaseManager;

/**
 * Repositorio unificado con persistencia transaccional en SQLite y respaldo
 * atómico en archivo local (data/servirutas_store.tsv) para garantizar que
 * nunca se pierda información al cerrar el programa incluso sin JARs externos.
 */
public class LogisticaRepository {
    private final DatabaseManager dbManager;
    private static final String BACKUP_FILE = "data/servirutas_store.tsv";

    private Administrador administrador;
    private final List<Repartidor> repartidores = new ArrayList<>();
    private final List<Cliente> clientes = new ArrayList<>();
    private final List<Vehiculo> vehiculos = new ArrayList<>();
    private final List<Envio> envios = new ArrayList<>();
    private final List<Manifiesto> manifiestos = new ArrayList<>();
    private final List<IntentoEntrega> intentosEntrega = new ArrayList<>();
    private final List<SolicitudReenvio> solicitudesReenvio = new ArrayList<>();
    private final List<RegistroTrazabilidad> trazabilidad = new ArrayList<>();

    public LogisticaRepository() {
        this.dbManager = new DatabaseManager();
        cargarTodo();
    }

    public boolean isSqliteActivo() {
        return dbManager.isSqliteDisponible();
    }

    public synchronized void guardarTransaccion() throws Exception {
        if (dbManager.isSqliteDisponible()) {
            guardarEnSQLiteTransaccional();
        }
        guardarEnRespaldoAtomico();
    }

    private void guardarEnSQLiteTransaccional() throws SQLException {
        try (Connection conn = dbManager.getConnection()) {
            conn.setAutoCommit(false);
            try (Statement st = conn.createStatement()) {
                st.executeUpdate("DELETE FROM trazabilidad");
                st.executeUpdate("DELETE FROM solicitudes_reenvio");
                st.executeUpdate("DELETE FROM intentos_entrega");
                st.executeUpdate("DELETE FROM manifiesto_asignaciones");
                st.executeUpdate("DELETE FROM manifiestos");
                st.executeUpdate("DELETE FROM envios");
                st.executeUpdate("DELETE FROM vehiculos");
                st.executeUpdate("DELETE FROM usuarios");

                // Usuarios
                String sqlUser = "INSERT INTO usuarios VALUES (?,?,?,?,?,?,?,?,?,?,?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlUser)) {
                    if (administrador != null) {
                        ps.setString(1, administrador.getId());
                        ps.setString(2, "ADMINISTRADOR");
                        ps.setString(3, administrador.getNombreCompleto());
                        ps.setString(4, administrador.getCorreo());
                        ps.setString(5, administrador.getPassword());
                        ps.setString(6, "");
                        ps.setString(7, "");
                        ps.setString(8, "");
                        ps.setString(9, "");
                        ps.setString(10, "");
                        ps.setInt(11, 1);
                        ps.addBatch();
                    }
                    for (Repartidor r : repartidores) {
                        ps.setString(1, r.getId());
                        ps.setString(2, "REPARTIDOR");
                        ps.setString(3, r.getNombreCompleto());
                        ps.setString(4, r.getCorreo());
                        ps.setString(5, r.getPassword());
                        ps.setString(6, "");
                        ps.setString(7, "");
                        ps.setString(8, "");
                        ps.setString(9, r.getVehiculo());
                        ps.setString(10, r.getPlaca());
                        ps.setInt(11, r.isDisponible() ? 1 : 0);
                        ps.addBatch();
                    }
                    for (Cliente c : clientes) {
                        ps.setString(1, c.getId());
                        ps.setString(2, "CLIENTE");
                        ps.setString(3, c.getNombreCompleto());
                        ps.setString(4, c.getCorreo());
                        ps.setString(5, c.getPassword());
                        ps.setString(6, c.getTelefono());
                        ps.setString(7, c.getDireccionPrincipal());
                        ps.setString(8, c.getCiudad());
                        ps.setString(9, "");
                        ps.setString(10, "");
                        ps.setInt(11, 1);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                // Vehículos
                String sqlVeh = "INSERT INTO vehiculos VALUES (?,?,?,?,?,?,?,?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlVeh)) {
                    for (Vehiculo v : vehiculos) {
                        ps.setString(1, v.getPlaca());
                        ps.setString(2, v.getMarca());
                        ps.setString(3, v.getModelo());
                        ps.setString(4, v.getTipoVehiculo());
                        ps.setDouble(5, v.getCapacidadMaximaPesoKg());
                        ps.setDouble(6, v.getCapacidadMaximaVolumenM3());
                        ps.setInt(7, v.getCapacidadMaximaPaquetes());
                        ps.setInt(8, v.isActivo() ? 1 : 0);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                // Envíos
                String sqlEnv = "INSERT INTO envios VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlEnv)) {
                    for (Envio e : envios) {
                        Paquete p = e.getPaquete();
                        DesgloseCotizacion d = e.getDesgloseCotizacion();
                        ps.setString(1, e.getCodigoGuia());
                        ps.setString(2, e.getCliente().getId());
                        ps.setString(3, e.getRepartidorAsignado() != null ? e.getRepartidorAsignado().getId() : null);
                        ps.setString(4, e.getCiudadDestino());
                        ps.setString(5, e.getOrigen());
                        ps.setString(6, e.getDestino());
                        ps.setString(7, p.getId());
                        ps.setString(8, p.getDescripcion());
                        ps.setDouble(9, p.getPesoRealKg());
                        ps.setDouble(10, p.getLargoCm());
                        ps.setDouble(11, p.getAnchoCm());
                        ps.setDouble(12, p.getAltoCm());
                        ps.setInt(13, p.isFragil() ? 1 : 0);
                        ps.setDouble(14, p.getValorDeclarado());
                        ps.setDouble(15, d.getKmTotales());
                        ps.setString(16, e.getTipoTarifa());
                        ps.setInt(17, e.isContraEntrega() ? 1 : 0);
                        ps.setDouble(18, d.getTarifaBase());
                        ps.setDouble(19, d.getCostoDistancia());
                        ps.setDouble(20, d.getCostoPeso());
                        ps.setDouble(21, d.getCostoFragil());
                        ps.setDouble(22, d.getCostoSeguro());
                        ps.setDouble(23, d.getCostoContraEntrega());
                        ps.setDouble(24, d.getDescuentos());
                        ps.setDouble(25, e.getCostoTotal());
                        ps.setString(26, e.getEstado());
                        ps.setInt(27, e.getIntentosRealizados());
                        ps.setString(28, e.getGuiaOriginal());
                        ps.setInt(29, e.isEsReenvio() ? 1 : 0);
                        ps.setString(30, e.getManifiestoId());
                        ps.setString(31, e.getFechaCreacion());
                        ps.setString(32, e.getFechaDisponibleBodega());
                        ps.setString(33, e.getInfoBodega());
                        ps.setString(34, e.getEntregadoBodegaPor());
                        ps.setString(35, e.getFechaEntregaBodega());
                        ps.setInt(36, e.isAlertaAdminNovedad() ? 1 : 0);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                // Manifiestos y asignaciones
                try (PreparedStatement psM = conn.prepareStatement("INSERT INTO manifiestos VALUES (?,?,?,?,?,?)");
                     PreparedStatement psA = conn.prepareStatement("INSERT INTO manifiesto_asignaciones VALUES (?,?)")) {
                    for (Manifiesto m : manifiestos) {
                        psM.setString(1, m.getId());
                        psM.setString(2, m.getPlacaVehiculo());
                        psM.setString(3, m.getRepartidorId());
                        psM.setString(4, m.getRutaZona());
                        psM.setString(5, m.getEstado());
                        psM.setString(6, m.getFechaCreacion());
                        psM.addBatch();
                        for (String g : m.getGuiasAsignadas()) {
                            psA.setString(1, m.getId());
                            psA.setString(2, g);
                            psA.addBatch();
                        }
                    }
                    psM.executeBatch();
                    psA.executeBatch();
                }

                // Intentos de entrega
                try (PreparedStatement ps = conn.prepareStatement("INSERT INTO intentos_entrega VALUES (?,?,?,?,?,?,?,?,?)")) {
                    for (IntentoEntrega it : intentosEntrega) {
                        ps.setString(1, it.getId());
                        ps.setString(2, it.getCodigoGuia());
                        ps.setInt(3, it.getNumeroIntento());
                        ps.setString(4, it.getTipoResultado());
                        ps.setString(5, it.getDescripcionSituacion());
                        ps.setString(6, it.getObservacion());
                        ps.setString(7, it.getRepartidorId());
                        ps.setString(8, it.getRepartidorNombre());
                        ps.setString(9, it.getFechaHora());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                // Solicitudes de reenvío
                try (PreparedStatement ps = conn.prepareStatement("INSERT INTO solicitudes_reenvio VALUES (?,?,?,?,?,?,?,?,?,?,?)")) {
                    for (SolicitudReenvio sr : solicitudesReenvio) {
                        ps.setString(1, sr.getId());
                        ps.setString(2, sr.getGuiaOriginal());
                        ps.setString(3, sr.getNuevaGuia());
                        ps.setString(4, sr.getClienteId());
                        ps.setString(5, sr.getClienteNombre());
                        ps.setString(6, sr.getNuevaDireccion());
                        ps.setDouble(7, sr.getCostoAdicional());
                        ps.setString(8, sr.getEstado());
                        ps.setString(9, sr.getFechaSolicitud());
                        ps.setString(10, sr.getFechaResolucion());
                        ps.setString(11, sr.getAprobadoPor());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                // Trazabilidad
                try (PreparedStatement ps = conn.prepareStatement("INSERT INTO trazabilidad VALUES (?,?,?,?,?,?)")) {
                    for (RegistroTrazabilidad tr : trazabilidad) {
                        ps.setString(1, tr.getId());
                        ps.setString(2, tr.getCodigoGuia());
                        ps.setString(3, tr.getEvento());
                        ps.setString(4, tr.getDetalle());
                        ps.setString(5, tr.getActor());
                        ps.setString(6, tr.getFechaHora());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    private String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\t", " ").replace("\n", "\\n").replace("\r", "");
    }

    private String unesc(String s) {
        if (s == null || s.isEmpty()) return null;
        return s.replace("\\n", "\n").replace("\\\\", "\\");
    }

    private void guardarEnRespaldoAtomico() throws IOException {
        File dir = new File("data");
        if (!dir.exists()) dir.mkdirs();
        Path tmp = Paths.get(BACKUP_FILE + ".tmp");
        Path target = Paths.get(BACKUP_FILE);

        List<String> lines = new ArrayList<>();
        if (administrador != null) {
            lines.add(String.join("\t", "ADMIN", esc(administrador.getId()), esc(administrador.getNombreCompleto()),
                    esc(administrador.getCorreo()), esc(administrador.getPassword())));
        }
        for (Repartidor r : repartidores) {
            lines.add(String.join("\t", "REP", esc(r.getId()), esc(r.getNombreCompleto()), esc(r.getCorreo()),
                    esc(r.getPassword()), esc(r.getVehiculo()), esc(r.getPlaca()), String.valueOf(r.isDisponible())));
        }
        for (Cliente c : clientes) {
            lines.add(String.join("\t", "CLI", esc(c.getId()), esc(c.getNombreCompleto()), esc(c.getCorreo()),
                    esc(c.getPassword()), esc(c.getTelefono()), esc(c.getDireccionPrincipal()), esc(c.getCiudad())));
        }
        for (Vehiculo v : vehiculos) {
            lines.add(String.join("\t", "VEH", esc(v.getPlaca()), esc(v.getMarca()), esc(v.getModelo()),
                    esc(v.getTipoVehiculo()), String.valueOf(v.getCapacidadMaximaPesoKg()),
                    String.valueOf(v.getCapacidadMaximaVolumenM3()), String.valueOf(v.getCapacidadMaximaPaquetes()),
                    String.valueOf(v.isActivo())));
        }
        for (Envio e : envios) {
            Paquete p = e.getPaquete();
            DesgloseCotizacion d = e.getDesgloseCotizacion();
            lines.add(String.join("\t", "ENV",
                    esc(e.getCodigoGuia()), esc(e.getCliente().getId()),
                    esc(e.getRepartidorAsignado() != null ? e.getRepartidorAsignado().getId() : ""),
                    esc(e.getCiudadDestino()), esc(e.getOrigen()), esc(e.getDestino()),
                    esc(p.getId()), esc(p.getDescripcion()),
                    String.valueOf(p.getPesoRealKg()), String.valueOf(p.getLargoCm()),
                    String.valueOf(p.getAnchoCm()), String.valueOf(p.getAltoCm()),
                    String.valueOf(p.isFragil()), String.valueOf(p.getValorDeclarado()),
                    String.valueOf(d.getKmTotales()), esc(e.getTipoTarifa()), String.valueOf(e.isContraEntrega()),
                    String.valueOf(d.getTarifaBase()), String.valueOf(d.getKmIncluidos()), String.valueOf(d.getKmCobrados()),
                    String.valueOf(d.getCostoDistancia()), String.valueOf(d.getPesoVolumetricoKg()),
                    String.valueOf(d.getPesoFacturableKg()), String.valueOf(d.getPesoIncluidoKg()),
                    String.valueOf(d.getPesoCobradoKg()), String.valueOf(d.getCostoPeso()),
                    String.valueOf(d.getCostoFragil()), String.valueOf(d.getCostoSeguro()),
                    String.valueOf(d.getCostoContraEntrega()), String.valueOf(d.getDescuentos()),
                    esc(e.getEstado()), String.valueOf(e.getIntentosRealizados()),
                    esc(e.getGuiaOriginal()), String.valueOf(e.isEsReenvio()),
                    esc(e.getManifiestoId()), esc(e.getFechaCreacion()),
                    esc(e.getFechaDisponibleBodega()), esc(e.getInfoBodega()),
                    esc(e.getEntregadoBodegaPor()), esc(e.getFechaEntregaBodega()),
                    String.valueOf(e.isAlertaAdminNovedad())
            ));
        }
        for (Manifiesto m : manifiestos) {
            lines.add(String.join("\t", "MAN", esc(m.getId()), esc(m.getPlacaVehiculo()),
                    esc(m.getRepartidorId()), esc(m.getRutaZona()), esc(m.getEstado()),
                    esc(m.getFechaCreacion()), esc(String.join(",", m.getGuiasAsignadas()))));
        }
        for (IntentoEntrega it : intentosEntrega) {
            lines.add(String.join("\t", "INT", esc(it.getId()), esc(it.getCodigoGuia()),
                    String.valueOf(it.getNumeroIntento()), esc(it.getTipoResultado()),
                    esc(it.getDescripcionSituacion()), esc(it.getObservacion()),
                    esc(it.getRepartidorId()), esc(it.getRepartidorNombre()), esc(it.getFechaHora())));
        }
        for (SolicitudReenvio sr : solicitudesReenvio) {
            lines.add(String.join("\t", "REE", esc(sr.getId()), esc(sr.getGuiaOriginal()),
                    esc(sr.getNuevaGuia()), esc(sr.getClienteId()), esc(sr.getClienteNombre()),
                    esc(sr.getNuevaDireccion()), String.valueOf(sr.getCostoAdicional()),
                    esc(sr.getEstado()), esc(sr.getFechaSolicitud()),
                    esc(sr.getFechaResolucion()), esc(sr.getAprobadoPor())));
        }
        for (RegistroTrazabilidad tr : trazabilidad) {
            lines.add(String.join("\t", "TRZ", esc(tr.getId()), esc(tr.getCodigoGuia()),
                    esc(tr.getEvento()), esc(tr.getDetalle()), esc(tr.getActor()), esc(tr.getFechaHora())));
        }

        Files.write(tmp, lines, StandardCharsets.UTF_8);
        Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }

    private void cargarTodo() {
        if (dbManager.isSqliteDisponible()) {
            cargarDesdeSQLite();
            if (administrador != null || !clientes.isEmpty() || !envios.isEmpty()) {
                return;
            }
        }
        cargarDesdeRespaldo();
    }

    private void cargarDesdeSQLite() {
        try (Connection conn = dbManager.getConnection(); Statement st = conn.createStatement()) {
            try (ResultSet rs = st.executeQuery("SELECT * FROM usuarios")) {
                while (rs.next()) {
                    String rol = rs.getString("rol");
                    if ("ADMINISTRADOR".equals(rol)) {
                        administrador = new Administrador(rs.getString("id"), rs.getString("nombre_completo"),
                                rs.getString("correo"), rs.getString("password"));
                    } else if ("REPARTIDOR".equals(rol)) {
                        Repartidor r = new Repartidor(rs.getString("id"), rs.getString("nombre_completo"),
                                rs.getString("correo"), rs.getString("password"),
                                rs.getString("vehiculo"), rs.getString("placa"));
                        r.setDisponible(rs.getInt("disponible") == 1);
                        repartidores.add(r);
                    } else if ("CLIENTE".equals(rol)) {
                        clientes.add(new Cliente(rs.getString("id"), rs.getString("nombre_completo"),
                                rs.getString("correo"), rs.getString("password"),
                                rs.getString("telefono"), rs.getString("direccion"), rs.getString("ciudad")));
                    }
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT * FROM vehiculos")) {
                while (rs.next()) {
                    Vehiculo v = new Vehiculo(rs.getString("placa"), rs.getString("marca"),
                            rs.getString("modelo"), rs.getString("tipo_vehiculo"),
                            rs.getDouble("cap_peso_kg"), rs.getDouble("cap_volumen_m3"),
                            rs.getInt("cap_paquetes"));
                    v.setActivo(rs.getInt("activo") == 1);
                    vehiculos.add(v);
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT * FROM envios")) {
                while (rs.next()) {
                    Cliente cli = buscarClientePorId(rs.getString("cliente_id"));
                    if (cli == null) continue;
                    Paquete p = new Paquete(rs.getString("paquete_id"), rs.getString("descripcion_paquete"),
                            rs.getDouble("peso_real_kg"), rs.getDouble("largo_cm"),
                            rs.getDouble("ancho_cm"), rs.getDouble("alto_cm"),
                            rs.getInt("fragil") == 1, rs.getDouble("valor_declarado"));
                    DesgloseCotizacion d = new DesgloseCotizacion(
                            rs.getString("tipo_tarifa"), rs.getDouble("tarifa_base"),
                            rs.getDouble("distancia_km"), 5.0, Math.max(0, rs.getDouble("distancia_km") - 5.0),
                            rs.getDouble("costo_distancia"),
                            p.getPesoRealKg(), p.calcularPesoVolumetrico(5000.0), p.getPesoFacturable(5000.0),
                            2.0, Math.max(0, p.getPesoFacturable(5000.0) - 2.0), rs.getDouble("costo_peso"),
                            rs.getDouble("costo_fragil"), rs.getDouble("costo_seguro"),
                            rs.getDouble("costo_contra_entrega"), rs.getDouble("descuentos")
                    );
                    Envio e = new Envio(rs.getString("codigo_guia"), cli, rs.getString("ciudad_destino"),
                            rs.getString("origen"), rs.getString("destino"), p,
                            rs.getString("tipo_tarifa"), rs.getInt("contra_entrega") == 1,
                            d, rs.getString("guia_original"), rs.getInt("es_reenvio") == 1);
                    String repId = rs.getString("repartidor_id");
                    if (repId != null) e.setRepartidorAsignado(buscarRepartidorPorId(repId));
                    e.setEstado(rs.getString("estado"));
                    e.setIntentosRealizados(rs.getInt("intentos_realizados"));
                    e.setManifiestoId(rs.getString("manifiesto_id"));
                    e.setFechaCreacion(rs.getString("fecha_creacion"));
                    e.setFechaDisponibleBodega(rs.getString("fecha_disponible_bodega"));
                    e.setInfoBodega(rs.getString("info_bodega"));
                    e.setEntregadoBodegaPor(rs.getString("entregado_bodega_por"));
                    e.setFechaEntregaBodega(rs.getString("fecha_entrega_bodega"));
                    e.setAlertaAdminNovedad(rs.getInt("alerta_admin_novedad") == 1);
                    envios.add(e);
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT * FROM manifiestos")) {
                while (rs.next()) {
                    Manifiesto m = new Manifiesto(rs.getString("id"), rs.getString("placa_vehiculo"),
                            rs.getString("repartidor_id"), rs.getString("ruta_zona"));
                    m.setEstado(rs.getString("estado"));
                    m.setFechaCreacion(rs.getString("fecha_creacion"));
                    manifiestos.add(m);
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT * FROM manifiesto_asignaciones")) {
                while (rs.next()) {
                    Manifiesto m = buscarManifiestoPorId(rs.getString("manifiesto_id"));
                    if (m != null) m.getGuiasAsignadas().add(rs.getString("codigo_guia"));
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT * FROM intentos_entrega")) {
                while (rs.next()) {
                    intentosEntrega.add(new IntentoEntrega(
                            rs.getString("id"), rs.getString("codigo_guia"), rs.getInt("numero_intento"),
                            rs.getString("tipo_resultado"), rs.getString("descripcion_situacion"),
                            rs.getString("observacion"), rs.getString("repartidor_id"),
                            rs.getString("repartidor_nombre"), rs.getString("fecha_hora")));
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT * FROM solicitudes_reenvio")) {
                while (rs.next()) {
                    SolicitudReenvio sr = new SolicitudReenvio(
                            rs.getString("id"), rs.getString("guia_original"),
                            rs.getString("cliente_id"), rs.getString("cliente_nombre"),
                            rs.getString("nueva_direccion"), rs.getDouble("costo_adicional"),
                            null, rs.getString("fecha_solicitud"));
                    sr.setNuevaGuia(rs.getString("nueva_guia"));
                    sr.setEstado(rs.getString("estado"));
                    sr.setFechaResolucion(rs.getString("fecha_resolucion"));
                    sr.setAprobadoPor(rs.getString("aprobado_por"));
                    solicitudesReenvio.add(sr);
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT * FROM trazabilidad")) {
                while (rs.next()) {
                    trazabilidad.add(new RegistroTrazabilidad(
                            rs.getString("id"), rs.getString("codigo_guia"),
                            rs.getString("evento"), rs.getString("detalle"),
                            rs.getString("actor"), rs.getString("fecha_hora")));
                }
            }
        } catch (SQLException e) {
            System.err.println("Aviso carga SQLite: " + e.getMessage());
        }
    }

    private void cargarDesdeRespaldo() {
        Path p = Paths.get(BACKUP_FILE);
        if (!Files.exists(p)) return;
        try {
            List<String> lines = Files.readAllLines(p, StandardCharsets.UTF_8);
            for (String line : lines) {
                String[] c = line.split("\t", -1);
                if (c.length == 0) continue;
                switch (c[0]) {
                    case "ADMIN":
                        administrador = new Administrador(unesc(c[1]), unesc(c[2]), unesc(c[3]), unesc(c[4]));
                        break;
                    case "REP":
                        Repartidor r = new Repartidor(unesc(c[1]), unesc(c[2]), unesc(c[3]), unesc(c[4]), unesc(c[5]), unesc(c[6]));
                        r.setDisponible(Boolean.parseBoolean(c[7]));
                        repartidores.add(r);
                        break;
                    case "CLI":
                        clientes.add(new Cliente(unesc(c[1]), unesc(c[2]), unesc(c[3]), unesc(c[4]), unesc(c[5]), unesc(c[6]), unesc(c[7])));
                        break;
                    case "VEH":
                        Vehiculo v = new Vehiculo(unesc(c[1]), unesc(c[2]), unesc(c[3]), unesc(c[4]),
                                Double.parseDouble(c[5]), Double.parseDouble(c[6]), Integer.parseInt(c[7]));
                        v.setActivo(Boolean.parseBoolean(c[8]));
                        vehiculos.add(v);
                        break;
                    case "ENV":
                        Cliente cli = buscarClientePorId(unesc(c[2]));
                        if (cli == null) break;
                        Paquete pkg = new Paquete(unesc(c[7]), unesc(c[8]), Double.parseDouble(c[9]),
                                Double.parseDouble(c[10]), Double.parseDouble(c[11]), Double.parseDouble(c[12]),
                                Boolean.parseBoolean(c[13]), Double.parseDouble(c[14]));
                        DesgloseCotizacion d = new DesgloseCotizacion(
                                unesc(c[16]), Double.parseDouble(c[18]),
                                Double.parseDouble(c[15]), Double.parseDouble(c[19]), Double.parseDouble(c[20]), Double.parseDouble(c[21]),
                                pkg.getPesoRealKg(), Double.parseDouble(c[22]), Double.parseDouble(c[23]),
                                Double.parseDouble(c[24]), Double.parseDouble(c[25]), Double.parseDouble(c[26]),
                                Double.parseDouble(c[27]), Double.parseDouble(c[28]), Double.parseDouble(c[29]),
                                Double.parseDouble(c[30])
                        );
                        Envio e = new Envio(unesc(c[1]), cli, unesc(c[4]), unesc(c[5]), unesc(c[6]),
                                pkg, unesc(c[16]), Boolean.parseBoolean(c[17]), d, unesc(c[33]), Boolean.parseBoolean(c[34]));
                        String repId = unesc(c[3]);
                        if (repId != null) e.setRepartidorAsignado(buscarRepartidorPorId(repId));
                        e.setEstado(unesc(c[31]));
                        e.setIntentosRealizados(Integer.parseInt(c[32]));
                        e.setManifiestoId(unesc(c[35]));
                        e.setFechaCreacion(unesc(c[36]));
                        e.setFechaDisponibleBodega(unesc(c[37]));
                        e.setInfoBodega(unesc(c[38]));
                        e.setEntregadoBodegaPor(unesc(c[39]));
                        e.setFechaEntregaBodega(unesc(c[40]));
                        e.setAlertaAdminNovedad(Boolean.parseBoolean(c[41]));
                        envios.add(e);
                        break;
                    case "MAN":
                        Manifiesto m = new Manifiesto(unesc(c[1]), unesc(c[2]), unesc(c[3]), unesc(c[4]));
                        m.setEstado(unesc(c[5]));
                        m.setFechaCreacion(unesc(c[6]));
                        String guias = unesc(c[7]);
                        if (guias != null && !guias.isEmpty()) {
                            for (String g : guias.split(",")) {
                                if (!g.trim().isEmpty()) m.getGuiasAsignadas().add(g.trim());
                            }
                        }
                        manifiestos.add(m);
                        break;
                    case "INT":
                        intentosEntrega.add(new IntentoEntrega(unesc(c[1]), unesc(c[2]), Integer.parseInt(c[3]),
                                unesc(c[4]), unesc(c[5]), unesc(c[6]), unesc(c[7]), unesc(c[8]), unesc(c[9])));
                        break;
                    case "REE":
                        SolicitudReenvio sr = new SolicitudReenvio(unesc(c[1]), unesc(c[2]), unesc(c[4]),
                                unesc(c[5]), unesc(c[6]), Double.parseDouble(c[7]), null, unesc(c[9]));
                        sr.setNuevaGuia(unesc(c[3]));
                        sr.setEstado(unesc(c[8]));
                        sr.setFechaResolucion(unesc(c[10]));
                        sr.setAprobadoPor(unesc(c[11]));
                        solicitudesReenvio.add(sr);
                        break;
                    case "TRZ":
                        trazabilidad.add(new RegistroTrazabilidad(unesc(c[1]), unesc(c[2]), unesc(c[3]),
                                unesc(c[4]), unesc(c[5]), unesc(c[6])));
                        break;
                }
            }
        } catch (Exception ex) {
            System.err.println("Aviso carga respaldo: " + ex.getMessage());
        }
    }

    public Administrador getAdministrador() { return administrador; }
    public void setAdministrador(Administrador administrador) { this.administrador = administrador; }
    public List<Repartidor> getRepartidores() { return repartidores; }
    public List<Cliente> getClientes() { return clientes; }
    public List<Vehiculo> getVehiculos() { return vehiculos; }
    public List<Envio> getEnvios() { return envios; }
    public List<Manifiesto> getManifiestos() { return manifiestos; }
    public List<IntentoEntrega> getIntentosEntrega() { return intentosEntrega; }
    public List<SolicitudReenvio> getSolicitudesReenvio() { return solicitudesReenvio; }
    public List<RegistroTrazabilidad> getTrazabilidad() { return trazabilidad; }

    public Cliente buscarClientePorId(String id) {
        for (Cliente c : clientes) if (c.getId().equals(id)) return c;
        return null;
    }

    public Repartidor buscarRepartidorPorId(String id) {
        for (Repartidor r : repartidores) if (r.getId().equals(id)) return r;
        return null;
    }

    public Vehiculo buscarVehiculoPorPlaca(String placa) {
        if (placa == null) return null;
        for (Vehiculo v : vehiculos) if (v.getPlaca().equalsIgnoreCase(placa.trim())) return v;
        return null;
    }

    public Manifiesto buscarManifiestoPorId(String id) {
        if (id == null) return null;
        for (Manifiesto m : manifiestos) if (m.getId().equalsIgnoreCase(id.trim())) return m;
        return null;
    }
}