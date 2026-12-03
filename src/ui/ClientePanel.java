package ui;

import controller.LogisticaController;
import model.*;
import service.LogisticaService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

public class ClientePanel extends JPanel {
    private final ServiRutasApp app;
    private final LogisticaService logisticaService;
    private final LogisticaController controller;
    private final Cliente clienteActual;

    private JTextField txtCiudadDestino;
    private JTextField txtOrigen;
    private JTextField txtDestino;
    private JTextField txtDescripcion;
    private JTextField txtPeso;
    private JTextField txtLargo;
    private JTextField txtAncho;
    private JTextField txtAlto;
    private JTextField txtDistancia;
    private JTextField txtValorDeclarado;
    private JCheckBox chkFragil;
    private JCheckBox chkContraEntrega;
    private JComboBox<String> comboTarifa;
    private JTextArea areaDesgloseCotizacion;

    private DefaultTableModel modeloTablaEnvios;
    private JTable tablaEnvios;
    private TableRowSorter<DefaultTableModel> sorterEnvios;
    private JTextField txtBuscar;

    public ClientePanel(ServiRutasApp app, LogisticaService logisticaService, Cliente clienteActual) {
        this.app = app;
        this.logisticaService = logisticaService;
        this.controller = new LogisticaController(logisticaService);
        this.clienteActual = clienteActual;

        setLayout(new BorderLayout(12, 12));
        setBackground(UIStyles.GRIS_CLARO);

        // Barra superior corporativa
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UIStyles.AZUL_NAVAL);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, UIStyles.AMBAR_LOGISTICO),
                new EmptyBorder(14, 24, 14, 24)
        ));

        JLabel lblBienvenida = new JLabel("Portal Cliente — " + clienteActual.getNombreCompleto() + " (" + clienteActual.getId() + ")");
        lblBienvenida.setForeground(UIStyles.COLOR_BLANCO);
        lblBienvenida.setFont(UIStyles.FUENTE_SUBTITULO);

        JButton btnCerrarSesion = UIStyles.crearBotonSecundario("Cerrar Sesión");
        btnCerrarSesion.addActionListener(e -> app.volverInicio());

        topBar.add(lblBienvenida, BorderLayout.WEST);
        topBar.add(btnCerrarSesion, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                crearFormularioNuevoEnvio(), crearPanelMisEnvios());
        split.setDividerLocation(430);
        split.setBorder(new EmptyBorder(8, 16, 16, 16));
        add(split, BorderLayout.CENTER);

        actualizarTablaEnviosCliente();
    }

    private JPanel crearFormularioNuevoEnvio() {
        JPanel contenedor = new JPanel(new BorderLayout(8, 8));
        contenedor.setBackground(UIStyles.COLOR_BLANCO);
        contenedor.setBorder(UIStyles.crearBordeTarjeta("Cotizar y Solicitar Envío"));

        JPanel form = new JPanel(new GridLayout(12, 2, 8, 6));
        form.setOpaque(false);

        txtCiudadDestino = new JTextField(clienteActual.getCiudad());
        txtOrigen = new JTextField(clienteActual.getDireccionPrincipal());
        txtDestino = new JTextField();
        txtDescripcion = new JTextField();
        txtPeso = new JTextField("2.5");
        txtLargo = new JTextField("30");
        txtAncho = new JTextField("20");
        txtAlto = new JTextField("15");
        txtDistancia = new JTextField("12.0");
        txtValorDeclarado = new JTextField("0");
        chkFragil = new JCheckBox("Manejo Frágil");
        chkContraEntrega = new JCheckBox("Pago Contra Entrega");
        chkFragil.setOpaque(false);
        chkContraEntrega.setOpaque(false);
        comboTarifa = new JComboBox<>(new String[]{"Estándar", "Exprés Prioritaria", "Carga Pesada"});

        form.add(new JLabel("Ciudad Destino:")); form.add(txtCiudadDestino);
        form.add(new JLabel("Dirección Origen:")); form.add(txtOrigen);
        form.add(new JLabel("Dirección Destino:")); form.add(txtDestino);
        form.add(new JLabel("Descripción Paquete:")); form.add(txtDescripcion);
        form.add(new JLabel("Peso Real (kg):")); form.add(txtPeso);
        form.add(new JLabel("Largo (cm):")); form.add(txtLargo);
        form.add(new JLabel("Ancho (cm):")); form.add(txtAncho);
        form.add(new JLabel("Alto (cm):")); form.add(txtAlto);
        form.add(new JLabel("Distancia (km):")); form.add(txtDistancia);
        form.add(new JLabel("Valor Declarado ($):")); form.add(txtValorDeclarado);
        form.add(new JLabel("Modalidad Tarifa:")); form.add(comboTarifa);
        form.add(chkFragil); form.add(chkContraEntrega);

        areaDesgloseCotizacion = new JTextArea(6, 28);
        areaDesgloseCotizacion.setEditable(false);
        areaDesgloseCotizacion.setFont(UIStyles.FUENTE_MONO);
        areaDesgloseCotizacion.setBackground(UIStyles.GRIS_CLARO);
        areaDesgloseCotizacion.setText("Presione 'Calcular Cotización' para ver el desglose...");

        JPanel botones = new JPanel(new GridLayout(1, 2, 8, 8));
        botones.setOpaque(false);
        JButton btnCotizar = UIStyles.crearBotonPrimario("Calcular Cotización");
        JButton btnSolicitarEnvio = UIStyles.crearBotonExito("Confirmar Envío");
        botones.add(btnCotizar);
        botones.add(btnSolicitarEnvio);

        btnCotizar.addActionListener(e -> calcularVistaPreviaCotizacion());
        btnSolicitarEnvio.addActionListener(e -> procesarSolicitudEnvio());

        contenedor.add(form, BorderLayout.NORTH);
        contenedor.add(new JScrollPane(areaDesgloseCotizacion), BorderLayout.CENTER);
        contenedor.add(botones, BorderLayout.SOUTH);
        return contenedor;
    }

    private DesgloseCotizacion calcularVistaPreviaCotizacion() {
        try {
            DesgloseCotizacion d = controller.cotizar(
                    Double.parseDouble(txtPeso.getText().trim()),
                    Double.parseDouble(txtLargo.getText().trim()),
                    Double.parseDouble(txtAncho.getText().trim()),
                    Double.parseDouble(txtAlto.getText().trim()),
                    Double.parseDouble(txtDistancia.getText().trim()),
                    chkFragil.isSelected(),
                    Double.parseDouble(txtValorDeclarado.getText().trim()),
                    chkContraEntrega.isSelected(),
                    false,
                    (String) comboTarifa.getSelectedItem()
            );
            areaDesgloseCotizacion.setText(d.formatearDetalle());
            return d;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Verifica que peso, dimensiones, distancia y valor declarado sean numéricos.", "Formato inválido", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        }
        return null;
    }

    private void procesarSolicitudEnvio() {
        DesgloseCotizacion d = calcularVistaPreviaCotizacion();
        if (d == null) return;
        try {
            Envio creado = controller.crearEnvio(
                    clienteActual,
                    txtCiudadDestino.getText().trim(),
                    txtOrigen.getText().trim(),
                    txtDestino.getText().trim(),
                    txtDescripcion.getText().trim(),
                    Double.parseDouble(txtPeso.getText().trim()),
                    Double.parseDouble(txtLargo.getText().trim()),
                    Double.parseDouble(txtAncho.getText().trim()),
                    Double.parseDouble(txtAlto.getText().trim()),
                    Double.parseDouble(txtDistancia.getText().trim()),
                    chkFragil.isSelected(),
                    Double.parseDouble(txtValorDeclarado.getText().trim()),
                    chkContraEntrega.isSelected(),
                    (String) comboTarifa.getSelectedItem()
            );
            JOptionPane.showMessageDialog(this,
                    "¡Solicitud creada con éxito!\n" +
                    "Guía N°: " + creado.getCodigoGuia() + "\n" +
                    "Total del envío: $" + String.format("%,.0f", creado.getCostoTotal()),
                    "Envío Registrado", JOptionPane.INFORMATION_MESSAGE);
            txtDestino.setText("");
            txtDescripcion.setText("");
            actualizarTablaEnviosCliente();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        }
    }

    private JPanel crearPanelMisEnvios() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UIStyles.COLOR_BLANCO);
        panel.setBorder(UIStyles.crearBordeTarjeta("Mis Envíos, Trazabilidad y Gestión de Reintentos Agotados"));

        JPanel barraFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        barraFiltro.setOpaque(false);
        txtBuscar = new JTextField(18);
        JButton btnBuscar = UIStyles.crearBotonSecundario("Filtrar");
        btnBuscar.addActionListener(e -> {
            String q = txtBuscar.getText().trim();
            sorterEnvios.setRowFilter(q.isEmpty() ? null : RowFilter.regexFilter("(?i)" + q));
        });
        barraFiltro.add(new JLabel("Buscar guía / destino:"));
        barraFiltro.add(txtBuscar);
        barraFiltro.add(btnBuscar);

        String[] columnas = {"Guía", "Destino", "Paquete", "Tarifa", "Total", "Intentos", "Estado", "Observación / Bodega"};
        modeloTablaEnvios = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaEnvios = new JTable(modeloTablaEnvios);
        sorterEnvios = new TableRowSorter<>(modeloTablaEnvios);
        tablaEnvios.setRowSorter(sorterEnvios);
        UIStyles.estilarTabla(tablaEnvios, 6);

        panel.add(barraFiltro, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaEnvios), BorderLayout.CENTER);

        // Botones de acción del cliente (incluye Alternativa A: Reenvío y Alternativa B: Bodega)
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        acciones.setOpaque(false);

        JButton btnVerDetalle = UIStyles.crearBotonPrimario("Ver Desglose e Historial");
        JButton btnSolicitarReenvio = UIStyles.crearBotonAmbar("Alternativa A: Solicitar Reenvío");
        JButton btnRecogerBodega = UIStyles.crearBotonExito("Alternativa B: Recoger en Bodega");
        JButton btnRefrescar = UIStyles.crearBotonSecundario("Actualizar");

        acciones.add(btnVerDetalle);
        acciones.add(btnSolicitarReenvio);
        acciones.add(btnRecogerBodega);
        acciones.add(btnRefrescar);

        btnVerDetalle.addActionListener(e -> mostrarDetalleEnvioSeleccionado());
        btnSolicitarReenvio.addActionListener(e -> gestionarSolicitudReenvio());
        btnRecogerBodega.addActionListener(e -> gestionarRecogidaBodega());
        btnRefrescar.addActionListener(e -> actualizarTablaEnviosCliente());

        panel.add(acciones, BorderLayout.SOUTH);
        return panel;
    }

    private Envio obtenerEnvioSeleccionado() {
        int viewRow = tablaEnvios.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona primero una guía de la tabla.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int modelRow = tablaEnvios.convertRowIndexToModel(viewRow);
        String guia = modeloTablaEnvios.getValueAt(modelRow, 0).toString();
        return logisticaService.buscarEnvioPorGuia(guia);
    }

    private void mostrarDetalleEnvioSeleccionado() {
        Envio envio = obtenerEnvioSeleccionado();
        if (envio == null) return;
        StringBuilder sb = new StringBuilder();
        sb.append(envio.getDesgloseCotizacion().formatearDetalle()).append("\n\n");
        if (envio.getInfoBodega() != null) {
            sb.append("BODEGA: ").append(envio.getInfoBodega())
              .append(" (Disponible desde: ").append(envio.getFechaDisponibleBodega()).append(")\n\n");
        }
        sb.append("=== HISTORIAL DE INTENTOS Y TRAZABILIDAD ===\n");
        for (RegistroTrazabilidad t : logisticaService.getTrazabilidadPorGuia(envio.getCodigoGuia())) {
            sb.append("[").append(t.getFechaHora()).append("] ").append(t.getEvento())
              .append(": ").append(t.getDetalle()).append("\n");
        }
        JTextArea area = new JTextArea(sb.toString(), 18, 58);
        area.setEditable(false);
        area.setFont(UIStyles.FUENTE_MONO);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Detalle Guía " + envio.getCodigoGuia(), JOptionPane.INFORMATION_MESSAGE);
    }

    private void gestionarSolicitudReenvio() {
        Envio envio = obtenerEnvioSeleccionado();
        if (envio == null) return;
        if (!"REINTENTOS_AGOTADOS".equals(envio.getEstado())) {
            JOptionPane.showMessageDialog(this,
                    "Esta opción solo aplica cuando la guía está en estado REINTENTOS_AGOTADOS (3 intentos fallidos).",
                    "Estado no aplicable", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            String nuevaDir = JOptionPane.showInputDialog(this,
                    "Confirme o actualice la dirección de entrega para el reenvío:",
                    envio.getDestino());
            if (nuevaDir == null) return;

            DesgloseCotizacion cot = logisticaService.previsualizarCostoReenvio(envio.getCodigoGuia(), envio.getTipoTarifa());
            int conf = JOptionPane.showConfirmDialog(this,
                    "COSTO ADICIONAL DEL REENVÍO (con 15% descuento comercial aplicado):\n\n" +
                    cot.formatearDetalle() + "\n\n" +
                    "¿Desea confirmar la solicitud de reenvío para aprobación del Administrador?",
                    "Confirmar Costo de Reenvío", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

            if (conf == JOptionPane.YES_OPTION) {
                SolicitudReenvio sol = controller.solicitarReenvio(
                        envio.getCodigoGuia(), clienteActual, nuevaDir, envio.getTipoTarifa());
                JOptionPane.showMessageDialog(this,
                        "Solicitud de reenvío registrada: " + sol.getId() + "\n" +
                        "Guía original referenciada: " + sol.getGuiaOriginal() + "\n" +
                        "Queda pendiente de aprobación por el Administrador.",
                        "Reenvío Solicitado", JOptionPane.INFORMATION_MESSAGE);
                actualizarTablaEnviosCliente();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void gestionarRecogidaBodega() {
        Envio envio = obtenerEnvioSeleccionado();
        if (envio == null) return;
        if (!"REINTENTOS_AGOTADOS".equals(envio.getEstado())) {
            JOptionPane.showMessageDialog(this,
                    "Esta opción solo aplica cuando la guía está en estado REINTENTOS_AGOTADOS.",
                    "Estado no aplicable", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int conf = JOptionPane.showConfirmDialog(this,
                "¿Desea recoger personalmente el paquete en la Bodega Central de " + envio.getCiudadDestino() + "?\n" +
                "No genera costo adicional de reenvío.",
                "Confirmar Recogida en Bodega", JOptionPane.YES_NO_OPTION);
        if (conf == JOptionPane.YES_OPTION) {
            try {
                controller.elegirRecogidaBodega(envio.getCodigoGuia(), clienteActual.getNombreCompleto());
                Envio actualizado = logisticaService.buscarEnvioPorGuia(envio.getCodigoGuia());
                JOptionPane.showMessageDialog(this,
                        "Estado actualizado a DISPONIBLE_PARA_RECOGIDA.\n" +
                        "Ubicación: " + actualizado.getInfoBodega() + "\n" +
                        "Disponible desde: " + actualizado.getFechaDisponibleBodega(),
                        "Paquete Disponible en Bodega", JOptionPane.INFORMATION_MESSAGE);
                actualizarTablaEnviosCliente();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void actualizarTablaEnviosCliente() {
        modeloTablaEnvios.setRowCount(0);
        List<Envio> misEnvios = logisticaService.getEnviosPorCliente(clienteActual);
        for (Envio e : misEnvios) {
            String obs = "";
            if (e.isEsReenvio()) obs = "Reenvío de " + e.getGuiaOriginal();
            else if (e.getInfoBodega() != null) obs = e.getInfoBodega();
            else if (e.getRepartidorAsignado() != null) obs = "Repartidor: " + e.getRepartidorAsignado().getNombreCompleto();

            modeloTablaEnvios.addRow(new Object[]{
                    e.getCodigoGuia(),
                    e.getDestino() + " (" + e.getCiudadDestino() + ")",
                    e.getDescripcionPaquete(),
                    e.getTipoTarifa(),
                    "$" + String.format("%,.0f", e.getCostoTotal()),
                    e.getIntentosRealizados() + " / 3",
                    e.getEstado(),
                    obs
            });
        }
    }
}
