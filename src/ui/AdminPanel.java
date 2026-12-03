package ui;

import model.*;
import service.LogisticaService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class AdminPanel extends JPanel {
    private final ServiRutasApp app;
    private final LogisticaService logisticaService;
    private final Administrador adminActual;

    private final CardLayout contentLayout;
    private final JPanel contentPanel;

    // Dashboard KPIs
    private JPanel gridKpis;

    // Envíos y control administrativo
    private DefaultTableModel modeloEnvios;
    private JTable tablaEnvios;
    private TableRowSorter<DefaultTableModel> sorterEnvios;
    private JComboBox<String> comboFiltroEstado;
    private JTextField txtBuscarEnvio;
    private JComboBox<Repartidor> comboRepartidores;

    // Vehículos
    private DefaultTableModel modeloVehiculos;
    private JTable tablaVehiculos;

    // Manifiestos y capacidad
    private JComboBox<Manifiesto> comboManifiestos;
    private JComboBox<String> comboEnviosPendientesManifiesto;
    private DefaultTableModel modeloEnviosManifiesto;
    private JTable tablaEnviosManifiesto;
    private JLabel lblTituloCapacidad;
    private JProgressBar barPeso;
    private JProgressBar barVolumen;
    private JProgressBar barPaquetes;
    private JLabel lblAlertaCapacidad;

    // Reenvíos y Bodega
    private DefaultTableModel modeloReenvios;
    private JTable tablaReenvios;
    private DefaultTableModel modeloBodega;
    private JTable tablaBodega;

    // Repartidores
    private DefaultTableModel modeloRepartidores;

    public AdminPanel(ServiRutasApp app, LogisticaService logisticaService, Administrador adminActual) {
        this.app = app;
        this.logisticaService = logisticaService;
        this.adminActual = adminActual;

        setLayout(new BorderLayout());
        setBackground(UIStyles.GRIS_CLARO);

        // Barra superior
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UIStyles.AZUL_NAVAL);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, UIStyles.AMBAR_LOGISTICO),
                new EmptyBorder(12, 22, 12, 22)
        ));

        JLabel lblTitulo = new JLabel("SERVIRUTAS COLOMBIA S.A.S. | Centro de Control Administrativo — " + adminActual.getNombreCompleto());
        lblTitulo.setForeground(UIStyles.COLOR_BLANCO);
        lblTitulo.setFont(UIStyles.FUENTE_SUBTITULO);

        JButton btnSalir = UIStyles.crearBotonSecundario("Cerrar Sesión");
        btnSalir.addActionListener(e -> app.volverInicio());

        topBar.add(lblTitulo, BorderLayout.WEST);
        topBar.add(btnSalir, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // Menú lateral moderno
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UIStyles.AZUL_NAVAL);
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBorder(new EmptyBorder(14, 8, 14, 8));

        JButton btnMenuDash = UIStyles.crearBotonMenuLateral("1. Dashboard Ejecutivo");
        JButton btnMenuEnvios = UIStyles.crearBotonMenuLateral("2. Guías y Control Intentos");
        JButton btnMenuVehiculos = UIStyles.crearBotonMenuLateral("3. Flota y Capacidades");
        JButton btnMenuManifiestos = UIStyles.crearBotonMenuLateral("4. Manifiestos y Carga");
        JButton btnMenuReenvios = UIStyles.crearBotonMenuLateral("5. Reenvíos y Bodega");
        JButton btnMenuRepartidores = UIStyles.crearBotonMenuLateral("6. Repartidores");
        JButton btnMenuTarifas = UIStyles.crearBotonMenuLateral("7. Parámetros de Tarifas");

        sidebar.add(btnMenuDash);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(btnMenuEnvios);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(btnMenuVehiculos);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(btnMenuManifiestos);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(btnMenuReenvios);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(btnMenuRepartidores);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(btnMenuTarifas);
        sidebar.add(Box.createVerticalGlue());

        add(sidebar, BorderLayout.WEST);

        contentLayout = new CardLayout();
        contentPanel = new JPanel(contentLayout);
        contentPanel.setBackground(UIStyles.GRIS_CLARO);
        contentPanel.setBorder(new EmptyBorder(14, 14, 14, 14));

        contentPanel.add(crearVistaDashboard(), "DASH");
        contentPanel.add(crearVistaEnvios(), "ENVIOS");
        contentPanel.add(crearVistaVehiculos(), "VEHICULOS");
        contentPanel.add(crearVistaManifiestos(), "MANIFIESTOS");
        contentPanel.add(crearVistaReenviosYBodega(), "REENVIOS");
        contentPanel.add(crearVistaRepartidores(), "REPARTIDORES");
        contentPanel.add(crearVistaConfigTarifas(), "TARIFAS");

        add(contentPanel, BorderLayout.CENTER);

        btnMenuDash.addActionListener(e -> { refrescarTodo(); contentLayout.show(contentPanel, "DASH"); });
        btnMenuEnvios.addActionListener(e -> { refrescarTodo(); contentLayout.show(contentPanel, "ENVIOS"); });
        btnMenuVehiculos.addActionListener(e -> { refrescarTodo(); contentLayout.show(contentPanel, "VEHICULOS"); });
        btnMenuManifiestos.addActionListener(e -> { refrescarTodo(); contentLayout.show(contentPanel, "MANIFIESTOS"); });
        btnMenuReenvios.addActionListener(e -> { refrescarTodo(); contentLayout.show(contentPanel, "REENVIOS"); });
        btnMenuRepartidores.addActionListener(e -> { refrescarTodo(); contentLayout.show(contentPanel, "REPARTIDORES"); });
        btnMenuTarifas.addActionListener(e -> contentLayout.show(contentPanel, "TARIFAS"));

        refrescarTodo();
        contentLayout.show(contentPanel, "DASH");
    }

    // ==================== 1. DASHBOARD ====================
    private JPanel crearVistaDashboard() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setOpaque(false);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel lbl = new JLabel("Indicadores Operativos en Tiempo Real");
        lbl.setFont(UIStyles.FUENTE_TITULO);
        lbl.setForeground(UIStyles.AZUL_NAVAL);
        JButton btnRef = UIStyles.crearBotonPrimario("Actualizar Indicadores");
        btnRef.addActionListener(e -> refrescarTodo());
        top.add(lbl, BorderLayout.WEST);
        top.add(btnRef, BorderLayout.EAST);

        gridKpis = new JPanel(new GridLayout(2, 5, 12, 12));
        gridKpis.setOpaque(false);

        panel.add(top, BorderLayout.NORTH);
        panel.add(gridKpis, BorderLayout.CENTER);
        return panel;
    }

    private void actualizarDashboard() {
        gridKpis.removeAll();
        Map<String, Integer> s = logisticaService.obtenerEstadisticasDashboard();
        gridKpis.add(crearTarjetaKpi("Total de Guías", s.get("TOTAL_GUIAS"), UIStyles.AZUL_NAVAL));
        gridKpis.add(crearTarjetaKpi("Envíos Pendientes", s.get("PENDIENTES"), UIStyles.AZUL_CORPORATIVO));
        gridKpis.add(crearTarjetaKpi("Envíos en Reparto", s.get("EN_REPARTO"), UIStyles.AMBAR_LOGISTICO));
        gridKpis.add(crearTarjetaKpi("Entregas Completadas", s.get("ENTREGADOS"), UIStyles.COLOR_EXITO));
        gridKpis.add(crearTarjetaKpi("Novedades Reportadas", s.get("NOVEDADES"), UIStyles.COLOR_ALERTA));
        gridKpis.add(crearTarjetaKpi("Reintentos Agotados", s.get("REINTENTOS_AGOTADOS"), UIStyles.COLOR_PELIGRO));
        gridKpis.add(crearTarjetaKpi("Solicitudes Reenvío", s.get("SOLICITUDES_REENVIO"), UIStyles.AMBAR_OSCURO));
        gridKpis.add(crearTarjetaKpi("Pendientes en Bodega", s.get("PENDIENTES_BODEGA"), UIStyles.AZUL_CORPORATIVO));
        gridKpis.add(crearTarjetaKpi("Vehículos Disponibles", s.get("VEHICULOS_DISPONIBLES"), UIStyles.COLOR_EXITO));
        gridKpis.add(crearTarjetaKpi("Vehículos Capacidad Llena", s.get("VEHICULOS_COMPLETOS"), UIStyles.COLOR_PELIGRO));
        gridKpis.revalidate();
        gridKpis.repaint();
    }

    private JPanel crearTarjetaKpi(String titulo, int valor, Color acento) {
        JPanel card = new JPanel(new BorderLayout(6, 6));
        card.setBackground(UIStyles.COLOR_BLANCO);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 1, 1, 1, acento),
                new EmptyBorder(14, 14, 14, 14)
        ));
        JLabel lblTit = new JLabel(titulo);
        lblTit.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTit.setForeground(UIStyles.COLOR_TEXTO_SUAVE);

        JLabel lblVal = new JLabel(String.valueOf(valor));
        lblVal.setFont(UIStyles.FUENTE_KPI);
        lblVal.setForeground(acento);

        card.add(lblTit, BorderLayout.NORTH);
        card.add(lblVal, BorderLayout.CENTER);
        return card;
    }

    // ==================== 2. GUÍAS Y CONTROL ADMINISTRATIVO DE INTENTOS ====================
    private JPanel crearVistaEnvios() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UIStyles.COLOR_BLANCO);
        panel.setBorder(UIStyles.crearBordeTarjeta("Control Administrativo de Guías, Intentos y Novedades"));

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filtros.setOpaque(false);

        txtBuscarEnvio = new JTextField(16);
        comboFiltroEstado = new JComboBox<>(new String[]{
            "TODOS",
            "PENDIENTE",
            "ASIGNADO",
            "EN_CAMINO",
            "1 INTENTO FALLIDO",
            "2 INTENTOS FALLIDOS",
            "3 INTENTOS FALLIDOS",
            "REINTENTOS_AGOTADOS",
            "PENDIENTES DECISIÓN CLIENTE",
            "SOLICITUD REENVÍO",
            "DISPONIBLE_PARA_RECOGIDA",
            "ENTREGADO",
            "ENTREGADO_EN_BODEGA",
            "ALERTA DIRECCIÓN INCORRECTA"
        });

        JButton btnAplicarFiltro = UIStyles.crearBotonPrimario("Filtrar");
        btnAplicarFiltro.addActionListener(e -> aplicarFiltroEnvios());

        filtros.add(new JLabel("Buscar:"));
        filtros.add(txtBuscarEnvio);
        filtros.add(new JLabel("Filtro Administrativo:"));
        filtros.add(comboFiltroEstado);
        filtros.add(btnAplicarFiltro);
        panel.add(filtros, BorderLayout.NORTH);

        String[] cols = {"Guía", "Cliente", "Destino", "Paquete", "Costo", "Intentos", "Estado", "Repartidor", "Alerta"};
        modeloEnvios = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaEnvios = new JTable(modeloEnvios);
        sorterEnvios = new TableRowSorter<>(modeloEnvios);
        tablaEnvios.setRowSorter(sorterEnvios);
        UIStyles.estilarTabla(tablaEnvios, 6);
        panel.add(new JScrollPane(tablaEnvios), BorderLayout.CENTER);

        JPanel panelInferior = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panelInferior.setBackground(UIStyles.GRIS_CLARO);

        comboRepartidores = new JComboBox<>();
        comboRepartidores.setPreferredSize(new Dimension(250, 30));
        JButton btnAsignar = UIStyles.crearBotonExito("Asignar Repartidor");
        JButton btnVerDesglose = UIStyles.crearBotonPrimario("Ver Desglose y Trazabilidad");
        JButton btnRefrescar = UIStyles.crearBotonSecundario("Refrescar");

        panelInferior.add(new JLabel("Repartidor:"));
        panelInferior.add(comboRepartidores);
        panelInferior.add(btnAsignar);
        panelInferior.add(btnVerDesglose);
        panelInferior.add(btnRefrescar);

        btnAsignar.addActionListener(e -> {
            Envio sel = obtenerEnvioSeleccionadoTabla();
            if (sel == null) return;
            Repartidor rep = (Repartidor) comboRepartidores.getSelectedItem();
            try {
                logisticaService.asignarRepartidorAEnvio(sel.getCodigoGuia(), rep);
                JOptionPane.showMessageDialog(this, "Envío " + sel.getCodigoGuia() + " asignado a " + rep.getNombreCompleto());
                refrescarTodo();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnVerDesglose.addActionListener(e -> {
            Envio sel = obtenerEnvioSeleccionadoTabla();
            if (sel == null) return;
            StringBuilder sb = new StringBuilder();
            sb.append(sel.getDesgloseCotizacion().formatearDetalle()).append("\n\n");
            sb.append("=== INTENTOS DE ENTREGA ===\n");
            for (IntentoEntrega it : logisticaService.getIntentosPorGuia(sel.getCodigoGuia())) {
                sb.append(String.format("Intento #%d [%s] %s - %s (Obs: %s) por %s%n",
                        it.getNumeroIntento(), it.getFechaHora(), it.getTipoResultado(),
                        it.getDescripcionSituacion(), it.getObservacion(), it.getRepartidorNombre()));
            }
            sb.append("\n=== TRAZABILIDAD ===\n");
            for (RegistroTrazabilidad t : logisticaService.getTrazabilidadPorGuia(sel.getCodigoGuia())) {
                sb.append("[").append(t.getFechaHora()).append("] ").append(t.getEvento())
                  .append(": ").append(t.getDetalle()).append("\n");
            }
            JTextArea area = new JTextArea(sb.toString(), 18, 62);
            area.setEditable(false);
            area.setFont(UIStyles.FUENTE_MONO);
            JOptionPane.showMessageDialog(this, new JScrollPane(area), "Detalle Guía " + sel.getCodigoGuia(), JOptionPane.INFORMATION_MESSAGE);
        });

        btnRefrescar.addActionListener(e -> refrescarTodo());
        panel.add(panelInferior, BorderLayout.SOUTH);
        return panel;
    }

    private Envio obtenerEnvioSeleccionadoTabla() {
        int row = tablaEnvios.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona primero una guía de la tabla.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int modelRow = tablaEnvios.convertRowIndexToModel(row);
        String guia = modeloEnvios.getValueAt(modelRow, 0).toString();
        return logisticaService.buscarEnvioPorGuia(guia);
    }

    private void aplicarFiltroEnvios() {
        String texto = txtBuscarEnvio.getText().trim().toLowerCase();
        String filtro = (String) comboFiltroEstado.getSelectedItem();

        sorterEnvios.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                String guia = entry.getStringValue(0);
                Envio e = logisticaService.buscarEnvioPorGuia(guia);
                if (e == null) return false;

                boolean matchTexto = texto.isEmpty()
                        || guia.toLowerCase().contains(texto)
                        || e.getCliente().getNombreCompleto().toLowerCase().contains(texto)
                        || e.getDestino().toLowerCase().contains(texto);
                if (!matchTexto) return false;

                if ("TODOS".equals(filtro)) return true;
                if ("1 INTENTO FALLIDO".equals(filtro)) return e.getIntentosRealizados() == 1 && !"ENTREGADO".equals(e.getEstado());
                if ("2 INTENTOS FALLIDOS".equals(filtro)) return e.getIntentosRealizados() == 2 && !"ENTREGADO".equals(e.getEstado());
                if ("3 INTENTOS FALLIDOS".equals(filtro)) return e.getIntentosRealizados() >= 3 && !"ENTREGADO".equals(e.getEstado());
                if ("PENDIENTES DECISIÓN CLIENTE".equals(filtro)) return "REINTENTOS_AGOTADOS".equals(e.getEstado());
                if ("SOLICITUD REENVÍO".equals(filtro)) return "REENVIO_SOLICITADO".equals(e.getEstado()) || e.isEsReenvio();
                if ("ALERTA DIRECCIÓN INCORRECTA".equals(filtro)) return e.isAlertaAdminNovedad();
                return e.getEstado().equals(filtro);
            }
        });
    }

    // ==================== 3. VEHÍCULOS Y CAPACIDADES ====================
    private JPanel crearVistaVehiculos() {
        JPanel panel = new JPanel(new BorderLayout(14, 14));
        panel.setOpaque(false);

        JPanel form = new JPanel(new GridLayout(8, 2, 8, 8));
        form.setBackground(UIStyles.COLOR_BLANCO);
        form.setBorder(UIStyles.crearBordeTarjeta("Registrar Vehículo y Capacidades"));

        JTextField txtPlaca = new JTextField(12);
        JTextField txtMarca = new JTextField(12);
        JTextField txtModelo = new JTextField(12);
        JComboBox<String> comboTipo = new JComboBox<>(new String[]{"Moto", "Furgón Urbano", "Camioneta Panel", "Camión Sencillo"});
        JTextField txtCapPeso = new JTextField("1000", 12);
        JTextField txtCapVol = new JTextField("8.0", 12);
        JTextField txtCapPaq = new JTextField("100", 12);
        JButton btnGuardar = UIStyles.crearBotonPrimario("Registrar Vehículo");

        form.add(new JLabel("Placa:")); form.add(txtPlaca);
        form.add(new JLabel("Marca:")); form.add(txtMarca);
        form.add(new JLabel("Modelo:")); form.add(txtModelo);
        form.add(new JLabel("Tipo de Vehículo:")); form.add(comboTipo);
        form.add(new JLabel("Capacidad Máx. Peso (kg):")); form.add(txtCapPeso);
        form.add(new JLabel("Capacidad Máx. Volumen (m³):")); form.add(txtCapVol);
        form.add(new JLabel("Capacidad Máx. Paquetes:")); form.add(txtCapPaq);
        form.add(new JLabel("")); form.add(btnGuardar);

        btnGuardar.addActionListener(e -> {
            try {
                Vehiculo v = logisticaService.registrarVehiculo(
                        txtPlaca.getText(), txtMarca.getText(), txtModelo.getText(),
                        (String) comboTipo.getSelectedItem(),
                        Double.parseDouble(txtCapPeso.getText().trim()),
                        Double.parseDouble(txtCapVol.getText().trim()),
                        Integer.parseInt(txtCapPaq.getText().trim())
                );
                JOptionPane.showMessageDialog(this, "Vehículo " + v.getPlaca() + " registrado con éxito.");
                txtPlaca.setText("");
                txtMarca.setText("");
                txtModelo.setText("");
                refrescarTodo();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Verifica que peso, volumen y cantidad sean numéricos.", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
            }
        });

        String[] cols = {"Placa", "Marca / Modelo", "Tipo", "Peso Ocupado / Máx (kg)", "Volumen Ocupado / Máx (m³)", "Paquetes Ocupados / Máx", "Estado Flota"};
        modeloVehiculos = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaVehiculos = new JTable(modeloVehiculos);
        UIStyles.estilarTabla(tablaVehiculos, 6);

        JPanel tablaCard = new JPanel(new BorderLayout());
        tablaCard.setBackground(UIStyles.COLOR_BLANCO);
        tablaCard.setBorder(UIStyles.crearBordeTarjeta("Flota Registrada y Ocupación Actual"));
        tablaCard.add(new JScrollPane(tablaVehiculos), BorderLayout.CENTER);

        panel.add(form, BorderLayout.WEST);
        panel.add(tablaCard, BorderLayout.CENTER);
        return panel;
    }

    // ==================== 4. MANIFIESTOS Y VALIDACIÓN AUTOMÁTICA DE CAPACIDAD ====================
    private JPanel crearVistaManifiestos() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setOpaque(false);

        // Panel superior: Crear manifiesto o seleccionar activo
        JPanel top = new JPanel(new GridLayout(1, 2, 12, 12));
        top.setOpaque(false);

        JPanel crearCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        crearCard.setBackground(UIStyles.COLOR_BLANCO);
        crearCard.setBorder(UIStyles.crearBordeTarjeta("Crear Nuevo Manifiesto de Carga"));
        JTextField txtPlacaMan = new JTextField(8);
        JTextField txtZonaMan = new JTextField("Zona Norte", 12);
        JButton btnCrearMan = UIStyles.crearBotonPrimario("Crear Manifiesto");
        crearCard.add(new JLabel("Placa Vehículo:"));
        crearCard.add(txtPlacaMan);
        crearCard.add(new JLabel("Zona:"));
        crearCard.add(txtZonaMan);
        crearCard.add(btnCrearMan);

        btnCrearMan.addActionListener(e -> {
            try {
                Repartidor rep = (Repartidor) comboRepartidores.getSelectedItem();
                Manifiesto m = logisticaService.crearManifiesto(txtPlacaMan.getText(), rep, txtZonaMan.getText());
                JOptionPane.showMessageDialog(this, "Manifiesto creado: " + m.getId());
                refrescarTodo();
                comboManifiestos.setSelectedItem(m);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.WARNING_MESSAGE);
            }
        });

        // Indicadores visuales de capacidad con barras de progreso
        JPanel capCard = new JPanel(new GridLayout(5, 1, 4, 4));
        capCard.setBackground(UIStyles.COLOR_BLANCO);
        capCard.setBorder(UIStyles.crearBordeTarjeta("Ocupación Visual del Vehículo en Tiempo Real"));

        lblTituloCapacidad = new JLabel("VEHÍCULO: Seleccione un manifiesto");
        lblTituloCapacidad.setFont(UIStyles.FUENTE_SUBTITULO);
        lblTituloCapacidad.setForeground(UIStyles.AZUL_NAVAL);

        barPeso = crearBarraCapacidad();
        barVolumen = crearBarraCapacidad();
        barPaquetes = crearBarraCapacidad();

        lblAlertaCapacidad = new JLabel("Estado: Disponible para asignación.");
        lblAlertaCapacidad.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblAlertaCapacidad.setForeground(UIStyles.COLOR_EXITO);

        capCard.add(lblTituloCapacidad);
        capCard.add(barPeso);
        capCard.add(barVolumen);
        capCard.add(barPaquetes);
        capCard.add(lblAlertaCapacidad);

        top.add(crearCard);
        top.add(capCard);
        panel.add(top, BorderLayout.NORTH);

        // Centro: Selección de manifiesto, agregar/retirar paquetes
        JPanel centro = new JPanel(new BorderLayout(8, 8));
        centro.setBackground(UIStyles.COLOR_BLANCO);
        centro.setBorder(UIStyles.crearBordeTarjeta("Asignación de Paquetes al Manifiesto (Validación Automática de 3 Límites)"));

        JPanel barraControl = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        barraControl.setOpaque(false);
        comboManifiestos = new JComboBox<>();
        comboEnviosPendientesManifiesto = new JComboBox<>();
        JButton btnAgregarPaq = UIStyles.crearBotonExito("Agregar Paquete al Manifiesto");
        JButton btnRetirarPaq = UIStyles.crearBotonPeligro("Retirar Paquete Seleccionado");

        barraControl.add(new JLabel("Manifiesto:"));
        barraControl.add(comboManifiestos);
        barraControl.add(new JLabel("Guía Disponible:"));
        barraControl.add(comboEnviosPendientesManifiesto);
        barraControl.add(btnAgregarPaq);
        barraControl.add(btnRetirarPaq);

        comboManifiestos.addActionListener(e -> actualizarDetalleManifiestoSeleccionado());

        btnAgregarPaq.addActionListener(e -> {
            Manifiesto m = (Manifiesto) comboManifiestos.getSelectedItem();
            String guia = (String) comboEnviosPendientesManifiesto.getSelectedItem();
            if (m == null || guia == null) return;
            try {
                logisticaService.agregarEnvioAManifiesto(m.getId(), guia);
                refrescarTodo();
                comboManifiestos.setSelectedItem(m);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación de Capacidad Rechazada", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnRetirarPaq.addActionListener(e -> {
            Manifiesto m = (Manifiesto) comboManifiestos.getSelectedItem();
            int row = tablaEnviosManifiesto.getSelectedRow();
            if (m == null || row == -1) {
                JOptionPane.showMessageDialog(this, "Seleccione un paquete de la tabla del manifiesto para retirarlo.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String guia = modeloEnviosManifiesto.getValueAt(row, 0).toString();
            try {
                logisticaService.retirarEnvioDeManifiesto(m.getId(), guia);
                refrescarTodo();
                comboManifiestos.setSelectedItem(m);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        String[] cols = {"Guía", "Paquete", "Peso (kg)", "Volumen (m³)", "Destino", "Estado"};
        modeloEnviosManifiesto = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaEnviosManifiesto = new JTable(modeloEnviosManifiesto);
        UIStyles.estilarTabla(tablaEnviosManifiesto, 5);

        centro.add(barraControl, BorderLayout.NORTH);
        centro.add(new JScrollPane(tablaEnviosManifiesto), BorderLayout.CENTER);
        panel.add(centro, BorderLayout.CENTER);
        return panel;
    }

    private JProgressBar crearBarraCapacidad() {
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setStringPainted(true);
        bar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        bar.setForeground(UIStyles.AZUL_CORPORATIVO);
        return bar;
    }

    private void actualizarDetalleManifiestoSeleccionado() {
        modeloEnviosManifiesto.setRowCount(0);
        Manifiesto m = (Manifiesto) comboManifiestos.getSelectedItem();
        if (m == null) return;

        Vehiculo v = logisticaService.buscarVehiculoPorPlaca(m.getPlacaVehiculo());
        List<Envio> list = logisticaService.getEnviosDeManifiesto(m.getId());
        double peso = 0;
        double vol = 0;
        int cant = list.size();

        for (Envio e : list) {
            peso += e.getPaquete().getPesoRealKg();
            vol += e.getPaquete().calcularVolumenM3();
            modeloEnviosManifiesto.addRow(new Object[]{
                    e.getCodigoGuia(),
                    e.getDescripcionPaquete(),
                    String.format("%.2f", e.getPaquete().getPesoRealKg()),
                    String.format("%.3f", e.getPaquete().calcularVolumenM3()),
                    e.getDestino(),
                    e.getEstado()
            });
        }

        if (v != null) {
            lblTituloCapacidad.setText("VEHÍCULO: " + v.getPlaca() + " (" + v.getMarca() + " " + v.getModelo() + ")");
            int pctPeso = (int) Math.min(100, Math.round((peso / v.getCapacidadMaximaPesoKg()) * 100));
            int pctVol = (int) Math.min(100, Math.round((vol / v.getCapacidadMaximaVolumenM3()) * 100));
            int pctPaq = (int) Math.min(100, Math.round(((double) cant / v.getCapacidadMaximaPaquetes()) * 100));

            barPeso.setValue(pctPeso);
            barPeso.setString(String.format("Peso: %.2f / %.2f kg (%d%%)", peso, v.getCapacidadMaximaPesoKg(), pctPeso));

            barVolumen.setValue(pctVol);
            barVolumen.setString(String.format("Volumen: %.3f / %.3f m³ (%d%%)", vol, v.getCapacidadMaximaVolumenM3(), pctVol));

            barPaquetes.setValue(pctPaq);
            barPaquetes.setString(String.format("Paquetes: %d / %d (%d%%)", cant, v.getCapacidadMaximaPaquetes(), pctPaq));

            int maxPct = Math.max(pctPeso, Math.max(pctVol, pctPaq));
            if (maxPct >= 100) {
                lblAlertaCapacidad.setText("CAPACIDAD MÁXIMA ALCANZADA: Bloqueadas nuevas asignaciones que superen el límite.");
                lblAlertaCapacidad.setForeground(UIStyles.COLOR_PELIGRO);
                barPeso.setForeground(pctPeso >= 100 ? UIStyles.COLOR_PELIGRO : UIStyles.AZUL_CORPORATIVO);
                barVolumen.setForeground(pctVol >= 100 ? UIStyles.COLOR_PELIGRO : UIStyles.AZUL_CORPORATIVO);
                barPaquetes.setForeground(pctPaq >= 100 ? UIStyles.COLOR_PELIGRO : UIStyles.AZUL_CORPORATIVO);
            } else if (maxPct >= 80) {
                lblAlertaCapacidad.setText("ADVERTENCIA: El vehículo supera el 80% de su capacidad operativa.");
                lblAlertaCapacidad.setForeground(UIStyles.COLOR_ALERTA);
                barPeso.setForeground(pctPeso >= 80 ? UIStyles.AMBAR_LOGISTICO : UIStyles.AZUL_CORPORATIVO);
                barVolumen.setForeground(pctVol >= 80 ? UIStyles.AMBAR_LOGISTICO : UIStyles.AZUL_CORPORATIVO);
                barPaquetes.setForeground(pctPaq >= 80 ? UIStyles.AMBAR_LOGISTICO : UIStyles.AZUL_CORPORATIVO);
            } else {
                lblAlertaCapacidad.setText("Estado: Capacidad disponible dentro de parámetros normales.");
                lblAlertaCapacidad.setForeground(UIStyles.COLOR_EXITO);
                barPeso.setForeground(UIStyles.AZUL_CORPORATIVO);
                barVolumen.setForeground(UIStyles.AZUL_CORPORATIVO);
                barPaquetes.setForeground(UIStyles.AZUL_CORPORATIVO);
            }
        }
    }

    // ==================== 5. REENVÍOS Y RECOGIDA EN BODEGA ====================
    private JPanel crearVistaReenviosYBodega() {
        JPanel split = new JPanel(new GridLayout(2, 1, 12, 12));
        split.setOpaque(false);

        // Panel superior: Solicitudes de reenvío
        JPanel pReenvios = new JPanel(new BorderLayout(8, 8));
        pReenvios.setBackground(UIStyles.COLOR_BLANCO);
        pReenvios.setBorder(UIStyles.crearBordeTarjeta("Solicitudes de Reenvío (Alternativa A tras 3 Intentos)"));

        String[] colsR = {"ID Solicitud", "Guía Original", "Cliente", "Nueva Dirección", "Costo Adicional", "Estado", "Nueva Guía"};
        modeloReenvios = new DefaultTableModel(colsR, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaReenvios = new JTable(modeloReenvios);
        UIStyles.estilarTabla(tablaReenvios, 5);

        JButton btnAprobarReenvio = UIStyles.crearBotonExito("Aprobar Solicitud y Generar Nueva Guía");
        btnAprobarReenvio.addActionListener(e -> {
            int row = tablaReenvios.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Seleccione una solicitud de reenvío.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String solId = modeloReenvios.getValueAt(row, 0).toString();
            try {
                Envio nueva = logisticaService.aprobarSolicitudReenvio(solId, adminActual);
                JOptionPane.showMessageDialog(this,
                        "Reenvío aprobado. Nueva guía generada: " + nueva.getCodigoGuia() +
                        "\nReferencia guía original: " + nueva.getGuiaOriginal(),
                        "Reenvío Generado", JOptionPane.INFORMATION_MESSAGE);
                refrescarTodo();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        pReenvios.add(new JScrollPane(tablaReenvios), BorderLayout.CENTER);
        pReenvios.add(btnAprobarReenvio, BorderLayout.SOUTH);

        // Panel inferior: Paquetes en bodega
        JPanel pBodega = new JPanel(new BorderLayout(8, 8));
        pBodega.setBackground(UIStyles.COLOR_BLANCO);
        pBodega.setBorder(UIStyles.crearBordeTarjeta("Paquetes Pendientes de Recogida en Bodega (Alternativa B)"));

        String[] colsB = {"Guía", "Cliente", "Bodega Destino", "Disponible Desde", "Estado", "Entrega en Bodega"};
        modeloBodega = new DefaultTableModel(colsB, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaBodega = new JTable(modeloBodega);
        UIStyles.estilarTabla(tablaBodega, 4);

        JButton btnEntregarBodega = UIStyles.crearBotonPrimario("Registrar Entrega Presencial en Bodega");
        btnEntregarBodega.addActionListener(e -> {
            int row = tablaBodega.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Seleccione una guía disponible en bodega.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String guia = modeloBodega.getValueAt(row, 0).toString();
            String reclamante = JOptionPane.showInputDialog(this,
                    "Ingrese nombre completo y cédula de quien reclama en bodega:");
            if (reclamante == null) return;
            try {
                logisticaService.registrarEntregaEnBodega(guia, adminActual, reclamante);
                JOptionPane.showMessageDialog(this, "Paquete marcado como ENTREGADO_EN_BODEGA.");
                refrescarTodo();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        pBodega.add(new JScrollPane(tablaBodega), BorderLayout.CENTER);
        pBodega.add(btnEntregarBodega, BorderLayout.SOUTH);

        split.add(pReenvios);
        split.add(pBodega);
        return split;
    }

    // ==================== 6. REPARTIDORES ====================
    private JPanel crearVistaRepartidores() {
        JPanel panel = new JPanel(new BorderLayout(14, 14));
        panel.setOpaque(false);

        JPanel form = new JPanel(new GridLayout(6, 2, 10, 10));
        form.setBackground(UIStyles.COLOR_BLANCO);
        form.setBorder(UIStyles.crearBordeTarjeta("Registrar Nuevo Repartidor"));

        JTextField txtNombre = new JTextField(15);
        JTextField txtCorreo = new JTextField(15);
        JPasswordField txtPass = new JPasswordField(15);
        JTextField txtVehiculo = new JTextField("Furgón Urbano", 15);
        JTextField txtPlaca = new JTextField(15);
        JButton btnCrearRep = UIStyles.crearBotonPrimario("Guardar Repartidor");

        form.add(new JLabel("Nombre Completo:")); form.add(txtNombre);
        form.add(new JLabel("Correo Acceso:")); form.add(txtCorreo);
        form.add(new JLabel("Contraseña:")); form.add(txtPass);
        form.add(new JLabel("Vehículo:")); form.add(txtVehiculo);
        form.add(new JLabel("Placa:")); form.add(txtPlaca);
        form.add(new JLabel("")); form.add(btnCrearRep);

        btnCrearRep.addActionListener(e -> {
            try {
                Repartidor r = logisticaService.registrarRepartidor(
                        txtNombre.getText(), txtCorreo.getText(),
                        new String(txtPass.getPassword()), txtVehiculo.getText(), txtPlaca.getText());
                JOptionPane.showMessageDialog(this, "Repartidor registrado: " + r.getNombreCompleto());
                txtNombre.setText(""); txtCorreo.setText(""); txtPass.setText(""); txtPlaca.setText("");
                refrescarTodo();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.WARNING_MESSAGE);
            }
        });

        String[] cols = {"ID", "Nombre", "Correo", "Vehículo", "Placa"};
        modeloRepartidores = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tablaRep = new JTable(modeloRepartidores);
        UIStyles.estilarTabla(tablaRep, -1);

        JPanel cardTabla = new JPanel(new BorderLayout());
        cardTabla.setBackground(UIStyles.COLOR_BLANCO);
        cardTabla.setBorder(UIStyles.crearBordeTarjeta("Equipo de Repartidores Activos"));
        cardTabla.add(new JScrollPane(tablaRep), BorderLayout.CENTER);

        panel.add(form, BorderLayout.WEST);
        panel.add(cardTabla, BorderLayout.CENTER);
        return panel;
    }

    // ==================== 7. PARÁMETROS CONFIGURABLES DE TARIFAS ====================
    private JPanel crearVistaConfigTarifas() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(UIStyles.COLOR_BLANCO);
        panel.setBorder(UIStyles.crearBordeTarjeta("Configuración Dinámica de Tarifas (Valores de Demostración Persistentes)"));

        TarifaConfig cfg = logisticaService.getTarifaConfig();
        JPanel grid = new JPanel(new GridLayout(8, 4, 10, 10));
        grid.setOpaque(false);

        JTextField tBaseEst = new JTextField(String.valueOf(cfg.getTarifaBaseEstandar()));
        JTextField tBaseExp = new JTextField(String.valueOf(cfg.getTarifaBaseExpres()));
        JTextField tBaseCar = new JTextField(String.valueOf(cfg.getTarifaBaseCargaPesada()));
        JTextField tKmInc = new JTextField(String.valueOf(cfg.getKmBaseIncluidos()));
        JTextField tPesoInc = new JTextField(String.valueOf(cfg.getPesoBaseIncluidoKg()));
        JTextField tKmEst = new JTextField(String.valueOf(cfg.getCostoKmAdicionalEstandar()));
        JTextField tKmExp = new JTextField(String.valueOf(cfg.getCostoKmAdicionalExpres()));
        JTextField tKmCar = new JTextField(String.valueOf(cfg.getCostoKmAdicionalCargaPesada()));
        JTextField tKgEst = new JTextField(String.valueOf(cfg.getCostoKgAdicionalEstandar()));
        JTextField tKgExp = new JTextField(String.valueOf(cfg.getCostoKgAdicionalExpres()));
        JTextField tKgCar = new JTextField(String.valueOf(cfg.getCostoKgAdicionalCargaPesada()));
        JTextField tDivVol = new JTextField(String.valueOf(cfg.getDivisorVolumetrico()));
        JTextField tFragil = new JTextField(String.valueOf(cfg.getRecargoFragil()));
        JTextField tContra = new JTextField(String.valueOf(cfg.getRecargoContraEntrega()));
        JTextField tSeguro = new JTextField(String.valueOf(cfg.getPorcentajeSeguroDeclarado()));
        JTextField tDescReenvio = new JTextField(String.valueOf(cfg.getPorcentajeDescuentoReenvio()));

        grid.add(new JLabel("Base Estándar ($):")); grid.add(tBaseEst);
        grid.add(new JLabel("Base Exprés ($):")); grid.add(tBaseExp);
        grid.add(new JLabel("Base Carga Pesada ($):")); grid.add(tBaseCar);
        grid.add(new JLabel("Km Incluidos en Base:")); grid.add(tKmInc);
        grid.add(new JLabel("Kg Incluidos en Base:")); grid.add(tPesoInc);
        grid.add(new JLabel("Divisor Volumétrico:")); grid.add(tDivVol);
        grid.add(new JLabel("$/km Exc. Estándar:")); grid.add(tKmEst);
        grid.add(new JLabel("$/km Exc. Exprés:")); grid.add(tKmExp);
        grid.add(new JLabel("$/km Exc. Carga:")); grid.add(tKmCar);
        grid.add(new JLabel("$/kg Exc. Estándar:")); grid.add(tKgEst);
        grid.add(new JLabel("$/kg Exc. Exprés:")); grid.add(tKgExp);
        grid.add(new JLabel("$/kg Exc. Carga:")); grid.add(tKgCar);
        grid.add(new JLabel("Recargo Frágil ($):")); grid.add(tFragil);
        grid.add(new JLabel("Recargo Contra Entrega ($):")); grid.add(tContra);
        grid.add(new JLabel("Factor Seguro Declarado:")); grid.add(tSeguro);
        grid.add(new JLabel("Desc. Reenvío (0.15=15%):")); grid.add(tDescReenvio);

        JButton btnGuardarCfg = UIStyles.crearBotonExito("Guardar Parámetros de Cotización");
        btnGuardarCfg.addActionListener(e -> {
            try {
                cfg.setTarifaBaseEstandar(Double.parseDouble(tBaseEst.getText().trim()));
                cfg.setTarifaBaseExpres(Double.parseDouble(tBaseExp.getText().trim()));
                cfg.setTarifaBaseCargaPesada(Double.parseDouble(tBaseCar.getText().trim()));
                cfg.setKmBaseIncluidos(Double.parseDouble(tKmInc.getText().trim()));
                cfg.setPesoBaseIncluidoKg(Double.parseDouble(tPesoInc.getText().trim()));
                cfg.setDivisorVolumetrico(Double.parseDouble(tDivVol.getText().trim()));
                cfg.setCostoKmAdicionalEstandar(Double.parseDouble(tKmEst.getText().trim()));
                cfg.setCostoKmAdicionalExpres(Double.parseDouble(tKmExp.getText().trim()));
                cfg.setCostoKmAdicionalCargaPesada(Double.parseDouble(tKmCar.getText().trim()));
                cfg.setCostoKgAdicionalEstandar(Double.parseDouble(tKgEst.getText().trim()));
                cfg.setCostoKgAdicionalExpres(Double.parseDouble(tKgExp.getText().trim()));
                cfg.setCostoKgAdicionalCargaPesada(Double.parseDouble(tKgCar.getText().trim()));
                cfg.setRecargoFragil(Double.parseDouble(tFragil.getText().trim()));
                cfg.setRecargoContraEntrega(Double.parseDouble(tContra.getText().trim()));
                cfg.setPorcentajeSeguroDeclarado(Double.parseDouble(tSeguro.getText().trim()));
                cfg.setPorcentajeDescuentoReenvio(Double.parseDouble(tDescReenvio.getText().trim()));
                logisticaService.actualizarConfiguracionTarifas();
                JOptionPane.showMessageDialog(this, "Parámetros actualizados en data/config_tarifas.properties sin modificar el código fuente.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error en formato numérico: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(grid, BorderLayout.CENTER);
        panel.add(btnGuardarCfg, BorderLayout.SOUTH);
        return panel;
    }

    public void refrescarTodo() {
        actualizarDashboard();

        // Envíos
        modeloEnvios.setRowCount(0);
        for (Envio e : logisticaService.getEnvios()) {
            String rep = (e.getRepartidorAsignado() != null)
                    ? e.getRepartidorAsignado().getNombreCompleto()
                    : "SIN ASIGNAR";
            String alerta = e.isAlertaAdminNovedad() ? "DIR. INCORRECTA" : (e.isEsReenvio() ? "REENVÍO (" + e.getGuiaOriginal() + ")" : "-");
            modeloEnvios.addRow(new Object[]{
                    e.getCodigoGuia(),
                    e.getCliente().getNombreCompleto(),
                    e.getDestino(),
                    e.getDescripcionPaquete(),
                    "$" + String.format("%,.0f", e.getCostoTotal()),
                    e.getIntentosRealizados() + " / 3",
                    e.getEstado(),
                    rep,
                    alerta
            });
        }

        // Repartidores
        comboRepartidores.removeAllItems();
        modeloRepartidores.setRowCount(0);
        for (Repartidor r : logisticaService.getRepartidores()) {
            comboRepartidores.addItem(r);
            modeloRepartidores.addRow(new Object[]{
                    r.getId(), r.getNombreCompleto(), r.getCorreo(), r.getVehiculo(), r.getPlaca()
            });
        }

        // Vehículos
        modeloVehiculos.setRowCount(0);
        for (Vehiculo v : logisticaService.getVehiculos()) {
            double[] oc = logisticaService.calcularOcupacionVehiculo(v.getPlaca());
            boolean lleno = oc[0] >= v.getCapacidadMaximaPesoKg() * 0.99
                    || oc[1] >= v.getCapacidadMaximaVolumenM3() * 0.99
                    || oc[2] >= v.getCapacidadMaximaPaquetes();
            modeloVehiculos.addRow(new Object[]{
                    v.getPlaca(),
                    v.getMarca() + " " + v.getModelo(),
                    v.getTipoVehiculo(),
                    String.format("%.2f / %.2f kg", oc[0], v.getCapacidadMaximaPesoKg()),
                    String.format("%.3f / %.3f m³", oc[1], v.getCapacidadMaximaVolumenM3()),
                    String.format("%d / %d", (int) oc[2], v.getCapacidadMaximaPaquetes()),
                    lleno ? "CAPACIDAD_COMPLETA" : "DISPONIBLE"
            });
        }

        // Manifiestos y envíos elegibles
        Manifiesto selActual = (Manifiesto) comboManifiestos.getSelectedItem();
        comboManifiestos.removeAllItems();
        for (Manifiesto m : logisticaService.getManifiestos()) {
            comboManifiestos.addItem(m);
        }
        if (selActual != null) comboManifiestos.setSelectedItem(selActual);

        comboEnviosPendientesManifiesto.removeAllItems();
        for (Envio e : logisticaService.getEnvios()) {
            if (e.puedeIntentarEntregaNormal() && e.getManifiestoId() == null) {
                comboEnviosPendientesManifiesto.addItem(e.getCodigoGuia());
            }
        }
        actualizarDetalleManifiestoSeleccionado();

        // Reenvíos
        modeloReenvios.setRowCount(0);
        for (SolicitudReenvio sr : logisticaService.getSolicitudesReenvio()) {
            modeloReenvios.addRow(new Object[]{
                    sr.getId(), sr.getGuiaOriginal(), sr.getClienteNombre(),
                    sr.getNuevaDireccion(), "$" + String.format("%,.0f", sr.getCostoAdicional()),
                    sr.getEstado(), sr.getNuevaGuia() != null ? sr.getNuevaGuia() : "-"
            });
        }

        // Bodega
        modeloBodega.setRowCount(0);
        for (Envio e : logisticaService.getEnvios()) {
            if ("DISPONIBLE_PARA_RECOGIDA".equals(e.getEstado()) || "ENTREGADO_EN_BODEGA".equals(e.getEstado())) {
                modeloBodega.addRow(new Object[]{
                        e.getCodigoGuia(),
                        e.getCliente().getNombreCompleto(),
                        e.getInfoBodega(),
                        e.getFechaDisponibleBodega(),
                        e.getEstado(),
                        e.getEntregadoBodegaPor() != null ? e.getEntregadoBodegaPor() + " (" + e.getFechaEntregaBodega() + ")" : "Pendiente"
                });
            }
        }
    }
}
