package ui;

import controller.LogisticaController;
import model.Envio;
import model.IntentoEntrega;
import model.RegistroTrazabilidad;
import model.Repartidor;
import service.LogisticaService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

public class RepartidorPanel extends JPanel {
    private final ServiRutasApp app;
    private final LogisticaService logisticaService;
    private final LogisticaController controller;
    private final Repartidor repartidorActual;

    private DefaultTableModel modeloEnvios;
    private JTable tablaEnvios;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField txtBuscar;

    public RepartidorPanel(ServiRutasApp app, LogisticaService logisticaService, Repartidor repartidorActual) {
        this.app = app;
        this.logisticaService = logisticaService;
        this.controller = new LogisticaController(logisticaService);
        this.repartidorActual = repartidorActual;

        setLayout(new BorderLayout(10, 10));
        setBackground(UIStyles.GRIS_CLARO);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UIStyles.AZUL_NAVAL);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, UIStyles.AMBAR_LOGISTICO),
                new EmptyBorder(14, 24, 14, 24)
        ));

        JLabel lblTitulo = new JLabel("Portal Repartidor — " + repartidorActual.getNombreCompleto() + " [" + repartidorActual.getPlaca() + "]");
        lblTitulo.setForeground(UIStyles.COLOR_BLANCO);
        lblTitulo.setFont(UIStyles.FUENTE_SUBTITULO);

        JButton btnSalir = UIStyles.crearBotonSecundario("Cerrar Sesión");
        btnSalir.addActionListener(e -> app.volverInicio());

        topBar.add(lblTitulo, BorderLayout.WEST);
        topBar.add(btnSalir, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(10, 10));
        centro.setBackground(UIStyles.COLOR_BLANCO);
        centro.setBorder(UIStyles.crearBordeTarjeta("Mis Entregas Asignadas y Gestión de Novedades (Máx. 3 Intentos)"));

        // Filtro superior
        JPanel barraBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        barraBusqueda.setOpaque(false);
        txtBuscar = new JTextField(20);
        JButton btnFiltrar = UIStyles.crearBotonSecundario("Buscar");
        JButton btnRefrescar = UIStyles.crearBotonSecundario("Refrescar Ruta");
        btnFiltrar.addActionListener(e -> {
            String q = txtBuscar.getText().trim();
            sorter.setRowFilter(q.isEmpty() ? null : RowFilter.regexFilter("(?i)" + q));
        });
        btnRefrescar.addActionListener(e -> cargarMisRutas());

        barraBusqueda.add(new JLabel("Buscar guía / destinatario / dirección:"));
        barraBusqueda.add(txtBuscar);
        barraBusqueda.add(btnFiltrar);
        barraBusqueda.add(btnRefrescar);
        centro.add(barraBusqueda, BorderLayout.NORTH);

        // Columnas solicitadas explícitamente en el Paso 4
        String[] cols = {
            "Código Guía", "Destinatario", "Dirección", "Ciudad",
            "Estado Actual", "Intentos Realizados", "Intentos Restantes", "Información del Paquete"
        };
        modeloEnvios = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaEnvios = new JTable(modeloEnvios);
        sorter = new TableRowSorter<>(modeloEnvios);
        tablaEnvios.setRowSorter(sorter);
        UIStyles.estilarTabla(tablaEnvios, 4);
        centro.add(new JScrollPane(tablaEnvios), BorderLayout.CENTER);

        // Botones requeridos en el Paso 4
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        acciones.setBackground(UIStyles.GRIS_CLARO);
        acciones.setBorder(BorderFactory.createLineBorder(UIStyles.GRIS_BORDE));

        JButton btnEnRuta = UIStyles.crearBotonPrimario("Iniciar Ruta (En Camino)");
        JButton btnConfirmar = UIStyles.crearBotonExito("Confirmar Entrega");
        JButton btnClienteAusente = UIStyles.crearBotonAmbar("Reportar Cliente Ausente");
        JButton btnDireccionIncorrecta = UIStyles.crearBotonPeligro("Reportar Dirección Incorrecta");
        JButton btnOtraNovedad = UIStyles.crearBotonSecundario("Reportar Otra Novedad");
        JButton btnHistorial = UIStyles.crearBotonPrimario("Consultar Historial");

        acciones.add(btnEnRuta);
        acciones.add(btnConfirmar);
        acciones.add(btnClienteAusente);
        acciones.add(btnDireccionIncorrecta);
        acciones.add(btnOtraNovedad);
        acciones.add(btnHistorial);

        btnEnRuta.addActionListener(e -> iniciarRutaSeleccionada());
        btnConfirmar.addActionListener(e -> confirmarEntregaSeleccionada());
        btnClienteAusente.addActionListener(e -> registrarNovedadSeleccionada("CLIENTE_AUSENTE", "Cliente ausente en domicilio"));
        btnDireccionIncorrecta.addActionListener(e -> registrarNovedadSeleccionada("DIRECCION_INCORRECTA", "Dirección incorrecta / ilocalizable"));
        btnOtraNovedad.addActionListener(e -> registrarNovedadSeleccionada("OTRA_NOVEDAD", "Otro inconveniente operativo"));
        btnHistorial.addActionListener(e -> mostrarHistorialSeleccionado());

        centro.add(acciones, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);

        cargarMisRutas();
    }

    private Envio obtenerEnvioSeleccionado() {
        int viewRow = tablaEnvios.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona una entrega de la tabla.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int modelRow = tablaEnvios.convertRowIndexToModel(viewRow);
        String guia = modeloEnvios.getValueAt(modelRow, 0).toString();
        return logisticaService.buscarEnvioPorGuia(guia);
    }

    private void iniciarRutaSeleccionada() {
        Envio envio = obtenerEnvioSeleccionado();
        if (envio == null) return;
        try {
            logisticaService.iniciarRutaRepartidor(envio.getCodigoGuia(), repartidorActual);
            cargarMisRutas();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Operación no permitida", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void confirmarEntregaSeleccionada() {
        Envio envio = obtenerEnvioSeleccionado();
        if (envio == null) return;
        if (!envio.puedeIntentarEntregaNormal()) {
            JOptionPane.showMessageDialog(this,
                    "Este envío está bloqueado para entrega normal (Estado: " + envio.getEstado() + ").",
                    "Entrega Bloqueada", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String obs = JOptionPane.showInputDialog(this,
                "Confirmar entrega de guía " + envio.getCodigoGuia() + ".\nIngrese observación o nombre de quien recibe:",
                "Recibido conforme por destinatario");
        if (obs == null) return;

        int conf = JOptionPane.showConfirmDialog(this,
                "¿Confirma que el paquete " + envio.getCodigoGuia() + " fue entregado satisfactoriamente?",
                "Confirmar Entrega", JOptionPane.YES_NO_OPTION);
        if (conf != JOptionPane.YES_OPTION) return;

        try {
            controller.confirmarEntrega(envio.getCodigoGuia(), repartidorActual, obs);
            JOptionPane.showMessageDialog(this, "Entrega registrada correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            cargarMisRutas();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void registrarNovedadSeleccionada(String tipoNovedad, String tituloNovedad) {
        Envio envio = obtenerEnvioSeleccionado();
        if (envio == null) return;
        if (!envio.puedeIntentarEntregaNormal()) {
            JOptionPane.showMessageDialog(this,
                    "BLOQUEADO: La guía " + envio.getCodigoGuia() + " ya agotó sus 3 intentos de entrega o está cerrada (" + envio.getEstado() + ").",
                    "Reintentos Agotados", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int proximoIntento = envio.getIntentosRealizados() + 1;
        JPanel panelDialogo = new JPanel(new GridLayout(4, 1, 6, 6));
        JTextField txtSituacion = new JTextField();
        JTextField txtObservacion = new JTextField();

        if ("CLIENTE_AUSENTE".equals(tipoNovedad)) {
            txtSituacion.setText("Destinatario no se encontraba en la dirección");
            txtSituacion.setEditable(false);
        }
        panelDialogo.add(new JLabel("Guía: " + envio.getCodigoGuia() + " | Intento #" + proximoIntento + " de 3 (" + tituloNovedad + ")"));
        panelDialogo.add(new JLabel("Descripción de la situación" + ("CLIENTE_AUSENTE".equals(tipoNovedad) ? ":" : " (Obligatorio):")));
        panelDialogo.add(txtSituacion);
        panelDialogo.add(new JLabel("Observaciones adicionales del repartidor:"));
        panelDialogo.add(txtObservacion);

        int res = JOptionPane.showConfirmDialog(this, panelDialogo,
                "Reportar Novedad — " + tituloNovedad, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        // Confirmación explícita requerida antes de guardar la novedad
        int confirmar = JOptionPane.showConfirmDialog(this,
                String.format("¿Confirma el registro de la novedad '%s' en la guía %s?\n" +
                        "Esto registrará el intento fallido #%d de 3 en la trazabilidad.",
                        tituloNovedad, envio.getCodigoGuia(), proximoIntento),
                "Confirmar Registro de Novedad", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirmar != JOptionPane.YES_OPTION) return;

        try {
            controller.reportarNovedad(envio.getCodigoGuia(), repartidorActual,
                    tipoNovedad, txtSituacion.getText(), txtObservacion.getText());
            Envio actualizado = logisticaService.buscarEnvioPorGuia(envio.getCodigoGuia());
            String msgExtra = "REINTENTOS_AGOTADOS".equals(actualizado.getEstado())
                    ? "\nATENCIÓN: Se alcanzaron los 3 intentos. El envío pasa a REINTENTOS_AGOTADOS y queda pendiente de decisión del cliente."
                    : "\nIntentos restantes: " + actualizado.getIntentosRestantes();
            JOptionPane.showMessageDialog(this,
                    "Novedad registrada correctamente por " + repartidorActual.getNombreCompleto() + "." + msgExtra,
                    "Novedad Guardada", JOptionPane.INFORMATION_MESSAGE);
            cargarMisRutas();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarHistorialSeleccionado() {
        Envio envio = obtenerEnvioSeleccionado();
        if (envio == null) return;
        StringBuilder sb = new StringBuilder();
        sb.append("HISTORIAL DE INTENTOS Y TRAZABILIDAD — GUÍA ").append(envio.getCodigoGuia()).append("\n");
        sb.append("Destinatario: ").append(envio.getCliente().getNombreCompleto())
          .append(" | Tel: ").append(envio.getCliente().getTelefono()).append("\n");
        sb.append("Intentos: ").append(envio.getIntentosRealizados()).append(" de 3 | Estado: ").append(envio.getEstado()).append("\n\n");

        sb.append("--- INTENTOS REGISTRADOS ---\n");
        List<IntentoEntrega> intentos = logisticaService.getIntentosPorGuia(envio.getCodigoGuia());
        if (intentos.isEmpty()) sb.append("Sin intentos registrados aún.\n");
        for (IntentoEntrega it : intentos) {
            sb.append(String.format("Intento #%d [%s] - %s | Situación: %s | Obs: %s | Repartidor: %s%n",
                    it.getNumeroIntento(), it.getFechaHora(), it.getTipoResultado(),
                    it.getDescripcionSituacion(), it.getObservacion(), it.getRepartidorNombre()));
        }

        sb.append("\n--- TRAZABILIDAD COMPLETA ---\n");
        for (RegistroTrazabilidad t : logisticaService.getTrazabilidadPorGuia(envio.getCodigoGuia())) {
            sb.append("[").append(t.getFechaHora()).append("] ").append(t.getEvento())
              .append(" -> ").append(t.getDetalle()).append("\n");
        }

        JTextArea area = new JTextArea(sb.toString(), 18, 62);
        area.setEditable(false);
        area.setFont(UIStyles.FUENTE_MONO);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Historial de Entrega", JOptionPane.INFORMATION_MESSAGE);
    }

    public void cargarMisRutas() {
        modeloEnvios.setRowCount(0);
        for (Envio e : logisticaService.getEnviosPorRepartidor(repartidorActual)) {
            String infoPaquete = String.format("%s (%.2f kg | %.3f m³%s)",
                    e.getDescripcionPaquete(),
                    e.getPaquete().getPesoRealKg(),
                    e.getPaquete().calcularVolumenM3(),
                    e.getPaquete().isFragil() ? " | FRÁGIL" : "");
            modeloEnvios.addRow(new Object[]{
                    e.getCodigoGuia(),
                    e.getCliente().getNombreCompleto() + " (" + e.getCliente().getTelefono() + ")",
                    e.getDestino(),
                    e.getCiudadDestino(),
                    e.getEstado(),
                    e.getIntentosRealizados(),
                    e.getIntentosRestantes(),
                    infoPaquete
            });
        }
    }
}
