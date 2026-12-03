package persistence;

import java.io.File;
import java.sql.*;

/**
 * Administrador de conexión y esquema relacional SQLite para ServiRutas Colombia S.A.S.
 * Soporta transacciones ACID mediante Connection.setAutoCommit(false).
 * Si el driver JDBC sqlite-jdbc no está en el classpath en tiempo de ejecución,
 * informa de forma controlada para que el repositorio utilice su respaldo transaccional local.
 */
public class DatabaseManager {
    private static final String DB_FOLDER = "data";
    private static final String DB_URL = "jdbc:sqlite:data/servirutas.db";
    private boolean sqliteDisponible;

    public DatabaseManager() {
        File folder = new File(DB_FOLDER);
        if (!folder.exists()) {
            folder.mkdirs();
        }
        this.sqliteDisponible = verificarDriverSQLite();
        if (sqliteDisponible) {
            inicializarTablas();
        }
    }

    private boolean verificarDriverSQLite() {
        try {
            Class.forName("org.sqlite.JDBC");
            try (Connection conn = DriverManager.getConnection(DB_URL)) {
                return conn != null;
            }
        } catch (Throwable t) {
            return false;
        }
    }

    public boolean isSqliteDisponible() {
        return sqliteDisponible;
    }

    public Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(DB_URL);
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    private void inicializarTablas() {
        String[] ddl = {
            "CREATE TABLE IF NOT EXISTS usuarios (" +
            "  id TEXT PRIMARY KEY," +
            "  rol TEXT NOT NULL," +
            "  nombre_completo TEXT NOT NULL," +
            "  correo TEXT UNIQUE NOT NULL," +
            "  password TEXT NOT NULL," +
            "  telefono TEXT," +
            "  direccion TEXT," +
            "  ciudad TEXT," +
            "  vehiculo TEXT," +
            "  placa TEXT," +
            "  disponible INTEGER DEFAULT 1" +
            ");",

            "CREATE TABLE IF NOT EXISTS vehiculos (" +
            "  placa TEXT PRIMARY KEY," +
            "  marca TEXT NOT NULL," +
            "  modelo TEXT NOT NULL," +
            "  tipo_vehiculo TEXT NOT NULL," +
            "  cap_peso_kg REAL NOT NULL," +
            "  cap_volumen_m3 REAL NOT NULL," +
            "  cap_paquetes INTEGER NOT NULL," +
            "  activo INTEGER DEFAULT 1" +
            ");",

            "CREATE TABLE IF NOT EXISTS envios (" +
            "  codigo_guia TEXT PRIMARY KEY," +
            "  cliente_id TEXT NOT NULL," +
            "  repartidor_id TEXT," +
            "  ciudad_destino TEXT," +
            "  origen TEXT NOT NULL," +
            "  destino TEXT NOT NULL," +
            "  paquete_id TEXT," +
            "  descripcion_paquete TEXT NOT NULL," +
            "  peso_real_kg REAL NOT NULL," +
            "  largo_cm REAL NOT NULL," +
            "  ancho_cm REAL NOT NULL," +
            "  alto_cm REAL NOT NULL," +
            "  fragil INTEGER DEFAULT 0," +
            "  valor_declarado REAL DEFAULT 0," +
            "  distancia_km REAL NOT NULL," +
            "  tipo_tarifa TEXT NOT NULL," +
            "  contra_entrega INTEGER DEFAULT 0," +
            "  tarifa_base REAL," +
            "  costo_distancia REAL," +
            "  costo_peso REAL," +
            "  costo_fragil REAL," +
            "  costo_seguro REAL," +
            "  costo_contra_entrega REAL," +
            "  descuentos REAL," +
            "  costo_total REAL NOT NULL," +
            "  estado TEXT NOT NULL," +
            "  intentos_realizados INTEGER DEFAULT 0," +
            "  guia_original TEXT," +
            "  es_reenvio INTEGER DEFAULT 0," +
            "  manifiesto_id TEXT," +
            "  fecha_creacion TEXT," +
            "  fecha_disponible_bodega TEXT," +
            "  info_bodega TEXT," +
            "  entregado_bodega_por TEXT," +
            "  fecha_entrega_bodega TEXT," +
            "  alerta_admin_novedad INTEGER DEFAULT 0" +
            ");",

            "CREATE TABLE IF NOT EXISTS manifiestos (" +
            "  id TEXT PRIMARY KEY," +
            "  placa_vehiculo TEXT NOT NULL," +
            "  repartidor_id TEXT," +
            "  ruta_zona TEXT," +
            "  estado TEXT NOT NULL," +
            "  fecha_creacion TEXT" +
            ");",

            "CREATE TABLE IF NOT EXISTS manifiesto_asignaciones (" +
            "  manifiesto_id TEXT NOT NULL," +
            "  codigo_guia TEXT NOT NULL," +
            "  PRIMARY KEY (manifiesto_id, codigo_guia)" +
            ");",

            "CREATE TABLE IF NOT EXISTS intentos_entrega (" +
            "  id TEXT PRIMARY KEY," +
            "  codigo_guia TEXT NOT NULL," +
            "  numero_intento INTEGER NOT NULL," +
            "  tipo_resultado TEXT NOT NULL," +
            "  descripcion_situacion TEXT," +
            "  observacion TEXT," +
            "  repartidor_id TEXT," +
            "  repartidor_nombre TEXT," +
            "  fecha_hora TEXT NOT NULL" +
            ");",

            "CREATE TABLE IF NOT EXISTS solicitudes_reenvio (" +
            "  id TEXT PRIMARY KEY," +
            "  guia_original TEXT NOT NULL," +
            "  nueva_guia TEXT," +
            "  cliente_id TEXT NOT NULL," +
            "  cliente_nombre TEXT," +
            "  nueva_direccion TEXT NOT NULL," +
            "  costo_adicional REAL NOT NULL," +
            "  estado TEXT NOT NULL," +
            "  fecha_solicitud TEXT," +
            "  fecha_resolucion TEXT," +
            "  aprobado_por TEXT" +
            ");",

            "CREATE TABLE IF NOT EXISTS trazabilidad (" +
            "  id TEXT PRIMARY KEY," +
            "  codigo_guia TEXT NOT NULL," +
            "  evento TEXT NOT NULL," +
            "  detalle TEXT," +
            "  actor TEXT," +
            "  fecha_hora TEXT NOT NULL" +
            ");"
        };

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try (Statement st = conn.createStatement()) {
                for (String sql : ddl) {
                    st.execute(sql);
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException e) {
            System.err.println("Error inicializando tablas SQLite: " + e.getMessage());
        }
    }
}
