package ui;

import model.Administrador;
import model.Cliente;
import model.Envio;
import model.RegistroTrazabilidad;
import model.Repartidor;
import service.LogisticaService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class PantallaInicialPanel extends JPanel {
    private final ServiRutasApp app;
    private final LogisticaService logisticaService;
    private final CardLayout cardLayout;
    private final JPanel contenedorFormularios;

    public PantallaInicialPanel(ServiRutasApp app, LogisticaService logisticaService) {
        this.app = app;
        this.logisticaService = logisticaService;

        setLayout(new BorderLayout());
        setBackground(UIStyles.GRIS_CLARO);

        // Encabezado corporativo Azul Naval + Acento Ámbar
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIStyles.AZUL_NAVAL);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 4, 0, UIStyles.AMBAR_LOGISTICO));

        JPanel tituloBox = new JPanel(new GridLayout(2, 1, 2, 2));
        tituloBox.setOpaque(false);
        tituloBox.setBorder(new EmptyBorder(18, 28, 18, 28));

        JLabel lblTitulo = new JLabel("SERVIRUTAS COLOMBIA S.A.S.");
        lblTitulo.setForeground(UIStyles.COLOR_BLANCO);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JLabel lblSub = new JLabel("Plataforma Integral de Gestión Logística, Trazabilidad y Control de Flota");
        lblSub.setForeground(new Color(203, 213, 225));
        lblSub.setFont(UIStyles.FUENTE_NORMAL);

        tituloBox.add(lblTitulo);
        tituloBox.add(lblSub);

        String motorDb = logisticaService.isSqliteActivo() ? "Persistencia: SQLite ACID Activa" : "Persistencia: Almacenamiento Local Transaccional";
        JLabel lblBadge = new JLabel(motorDb + "   ");
        lblBadge.setForeground(UIStyles.AMBAR_LOGISTICO);
        lblBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));

        header.add(tituloBox, BorderLayout.WEST);
        header.add(lblBadge, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Barra de selección de rol
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 16));
        navPanel.setBackground(UIStyles.GRIS_CLARO);

        JButton btnRolAdmin = UIStyles.crearBotonPrimario("Acceso Administrador");
        JButton btnRolCliente = UIStyles.crearBotonExito("Portal Clientes");
        JButton btnRolRepartidor = UIStyles.crearBotonAmbar("Portal Repartidores");
        JButton btnRastreoPublico = UIStyles.crearBotonSecundario("Rastreo y Trazabilidad de Guía");

        navPanel.add(btnRolAdmin);
        navPanel.add(btnRolCliente);
        navPanel.add(btnRolRepartidor);
        navPanel.add(btnRastreoPublico);

        cardLayout = new CardLayout();
        contenedorFormularios = new JPanel(cardLayout);
        contenedorFormularios.setBackground(UIStyles.GRIS_CLARO);

        contenedorFormularios.add(crearPanelAdminInicial(), "ADMIN");
        contenedorFormularios.add(crearPanelClienteAcceso(), "CLIENTE");
        contenedorFormularios.add(crearPanelLoginRepartidor(), "REPARTIDOR");
        contenedorFormularios.add(crearPanelRastreoPublico(), "RASTREO");

        JPanel centro = new JPanel(new BorderLayout());
        centro.setBackground(UIStyles.GRIS_CLARO);
        centro.add(navPanel, BorderLayout.NORTH);
        centro.add(contenedorFormularios, BorderLayout.CENTER);

        add(centro, BorderLayout.CENTER);

        btnRolAdmin.addActionListener(e -> {
            contenedorFormularios.remove(0);
            contenedorFormularios.add(crearPanelAdminInicial(), "ADMIN", 0);
            cardLayout.show(contenedorFormularios, "ADMIN");
        });
        btnRolCliente.addActionListener(e -> cardLayout.show(contenedorFormularios, "CLIENTE"));
        btnRolRepartidor.addActionListener(e -> cardLayout.show(contenedorFormularios, "REPARTIDOR"));
        btnRastreoPublico.addActionListener(e -> cardLayout.show(contenedorFormularios, "RASTREO"));

        cardLayout.show(contenedorFormularios, "ADMIN");
    }

    private JPanel crearPanelAdminInicial() {
        if (!logisticaService.existeAdministrador()) {
            return crearPanelRegistroPrimerAdmin();
        }
        return crearPanelLoginAdmin();
    }

    private JPanel crearPanelRegistroPrimerAdmin() {
        JPanel wrapper = crearCardWrapper();
        JPanel form = new JPanel(new GridLayout(5, 2, 12, 12));
        form.setOpaque(false);

        JLabel lblInfo = new JLabel("Configuración Inicial — Registrar Administrador:");
        lblInfo.setFont(UIStyles.FUENTE_SUBTITULO);
        lblInfo.setForeground(UIStyles.AZUL_NAVAL);

        JTextField txtNombre = new JTextField(20);
        JTextField txtCorreo = new JTextField(20);
        JPasswordField txtPass = new JPasswordField(20);
        JButton btnRegistrar = UIStyles.crearBotonPrimario("Crear Cuenta Administrador");

        form.add(lblInfo); form.add(new JLabel(""));
        form.add(new JLabel("Nombre Completo:")); form.add(txtNombre);
        form.add(new JLabel("Correo Corporativo:")); form.add(txtCorreo);
        form.add(new JLabel("Contraseña:")); form.add(txtPass);
        form.add(new JLabel("")); form.add(btnRegistrar);

        btnRegistrar.addActionListener(e -> {
            try {
                Administrador admin = logisticaService.registrarPrimerAdministrador(
                        txtNombre.getText(), txtCorreo.getText(), new String(txtPass.getPassword()));
                JOptionPane.showMessageDialog(this,
                        "Cuenta de administrador creada y almacenada de forma persistente.\nBienvenido, " + admin.getNombreCompleto(),
                        "Configuración Completada", JOptionPane.INFORMATION_MESSAGE);
                app.abrirPanelAdministrador(admin);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
            }
        });

        wrapper.add(form);
        return wrapper;
    }

    private JPanel crearPanelLoginAdmin() {
        JPanel wrapper = crearCardWrapper();
        JPanel form = new JPanel(new GridLayout(4, 2, 12, 12));
        form.setOpaque(false);

        JLabel lblTitulo = new JLabel("Iniciar Sesión — Administrador");
        lblTitulo.setFont(UIStyles.FUENTE_SUBTITULO);
        lblTitulo.setForeground(UIStyles.AZUL_NAVAL);

        JTextField txtCorreo = new JTextField(20);
        JPasswordField txtPass = new JPasswordField(20);
        JButton btnLogin = UIStyles.crearBotonPrimario("Ingresar al Panel Admin");

        form.add(lblTitulo); form.add(new JLabel(""));
        form.add(new JLabel("Correo:")); form.add(txtCorreo);
        form.add(new JLabel("Contraseña:")); form.add(txtPass);
        form.add(new JLabel("")); form.add(btnLogin);

        btnLogin.addActionListener(e -> {
            Administrador admin = logisticaService.autenticarAdministrador(
                    txtCorreo.getText(), new String(txtPass.getPassword()));
            if (admin != null) {
                app.abrirPanelAdministrador(admin);
            } else {
                JOptionPane.showMessageDialog(this, "Credenciales de administrador incorrectas.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        wrapper.add(form);
        return wrapper;
    }

    private JPanel crearPanelClienteAcceso() {
        JPanel wrapper = crearCardWrapper();
        JPanel dual = new JPanel(new GridLayout(1, 2, 32, 10));
        dual.setOpaque(false);

        JPanel loginForm = new JPanel(new GridLayout(4, 2, 8, 10));
        loginForm.setOpaque(false);
        JLabel lblLogin = new JLabel("Cliente Registrado");
        lblLogin.setFont(UIStyles.FUENTE_SUBTITULO);
        lblLogin.setForeground(UIStyles.AZUL_NAVAL);

        JTextField txtCorreoLogin = new JTextField(16);
        JPasswordField txtPassLogin = new JPasswordField(16);
        JButton btnLoginCliente = UIStyles.crearBotonPrimario("Ingresar");

        loginForm.add(lblLogin); loginForm.add(new JLabel(""));
        loginForm.add(new JLabel("Correo:")); loginForm.add(txtCorreoLogin);
        loginForm.add(new JLabel("Contraseña:")); loginForm.add(txtPassLogin);
        loginForm.add(new JLabel("")); loginForm.add(btnLoginCliente);

        btnLoginCliente.addActionListener(e -> {
            Cliente c = logisticaService.autenticarCliente(
                    txtCorreoLogin.getText(), new String(txtPassLogin.getPassword()));
            if (c != null) {
                app.abrirPanelCliente(c);
            } else {
                JOptionPane.showMessageDialog(this, "Correo o contraseña incorrectos.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel regForm = new JPanel(new GridLayout(8, 2, 8, 8));
        regForm.setOpaque(false);
        JLabel lblReg = new JLabel("Nuevo Cliente — Registrarse");
        lblReg.setFont(UIStyles.FUENTE_SUBTITULO);
        lblReg.setForeground(UIStyles.COLOR_EXITO);

        JTextField txtNombre = new JTextField(16);
        JTextField txtCorreo = new JTextField(16);
        JPasswordField txtPass = new JPasswordField(16);
        JTextField txtTel = new JTextField(16);
        JTextField txtCiudad = new JTextField("Bogotá D.C.", 16);
        JTextField txtDir = new JTextField(16);
        JButton btnRegistrarCliente = UIStyles.crearBotonExito("Crear Cuenta y Entrar");

        regForm.add(lblReg); regForm.add(new JLabel(""));
        regForm.add(new JLabel("Nombre Completo:")); regForm.add(txtNombre);
        regForm.add(new JLabel("Correo:")); regForm.add(txtCorreo);
        regForm.add(new JLabel("Contraseña:")); regForm.add(txtPass);
        regForm.add(new JLabel("Teléfono:")); regForm.add(txtTel);
        regForm.add(new JLabel("Ciudad:")); regForm.add(txtCiudad);
        regForm.add(new JLabel("Dirección Principal:")); regForm.add(txtDir);
        regForm.add(new JLabel("")); regForm.add(btnRegistrarCliente);

        btnRegistrarCliente.addActionListener(e -> {
            try {
                Cliente c = logisticaService.registrarCliente(
                        txtNombre.getText(), txtCorreo.getText(),
                        new String(txtPass.getPassword()), txtTel.getText(),
                        txtDir.getText(), txtCiudad.getText());
                JOptionPane.showMessageDialog(this, "Registro exitoso. Bienvenido " + c.getNombreCompleto());
                app.abrirPanelCliente(c);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.WARNING_MESSAGE);
            }
        });

        dual.add(loginForm);
        dual.add(regForm);
        wrapper.add(dual);
        return wrapper;
    }

    private JPanel crearPanelLoginRepartidor() {
        JPanel wrapper = crearCardWrapper();
        JPanel form = new JPanel(new GridLayout(4, 2, 12, 12));
        form.setOpaque(false);

        JLabel lblTitulo = new JLabel("Iniciar Sesión — Repartidor");
        lblTitulo.setFont(UIStyles.FUENTE_SUBTITULO);
        lblTitulo.setForeground(UIStyles.AZUL_NAVAL);

        JTextField txtCorreo = new JTextField(20);
        JPasswordField txtPass = new JPasswordField(20);
        JButton btnLogin = UIStyles.crearBotonAmbar("Ingresar como Repartidor");

        form.add(lblTitulo); form.add(new JLabel(""));
        form.add(new JLabel("Correo Repartidor:")); form.add(txtCorreo);
        form.add(new JLabel("Contraseña:")); form.add(txtPass);
        form.add(new JLabel("")); form.add(btnLogin);

        btnLogin.addActionListener(e -> {
            Repartidor r = logisticaService.autenticarRepartidor(
                    txtCorreo.getText(), new String(txtPass.getPassword()));
            if (r != null) {
                app.abrirPanelRepartidor(r);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Credenciales inválidas o repartidor no creado aún por el Administrador.",
                        "Acceso Denegado", JOptionPane.ERROR_MESSAGE);
            }
        });

        wrapper.add(form);
        return wrapper;
    }

    private JPanel crearPanelRastreoPublico() {
        JPanel wrapper = crearCardWrapper();
        JPanel box = new JPanel(new BorderLayout(12, 12));
        box.setOpaque(false);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        top.setOpaque(false);
        JLabel lblTitulo = new JLabel("Número de Guía (Ej. SR-1001):");
        lblTitulo.setFont(UIStyles.FUENTE_SUBTITULO);
        JTextField txtGuia = new JTextField(16);
        JButton btnBuscar = UIStyles.crearBotonPrimario("Consultar Trazabilidad");
        top.add(lblTitulo);
        top.add(txtGuia);
        top.add(btnBuscar);

        JTextArea areaResultado = new JTextArea(12, 56);
        areaResultado.setEditable(false);
        areaResultado.setFont(UIStyles.FUENTE_MONO);
        areaResultado.setBackground(UIStyles.GRIS_CLARO);

        btnBuscar.addActionListener(e -> {
            Envio envio = logisticaService.buscarEnvioPorGuia(txtGuia.getText());
            if (envio == null) {
                areaResultado.setText("No se encontró ninguna guía con el código: " + txtGuia.getText());
                return;
            }
            StringBuilder sb = new StringBuilder();
            sb.append("GUÍA: ").append(envio.getCodigoGuia())
              .append(" | ESTADO: ").append(envio.getEstado())
              .append(" | INTENTOS: ").append(envio.getIntentosRealizados()).append("/3\n");
            sb.append("Origen: ").append(envio.getOrigen()).append(" -> Destino: ").append(envio.getDestino()).append("\n");
            if (envio.getInfoBodega() != null) {
                sb.append("Bodega asignada: ").append(envio.getInfoBodega()).append("\n");
            }
            if (envio.getGuiaOriginal() != null) {
                sb.append("Reenvío asociado a guía original: ").append(envio.getGuiaOriginal()).append("\n");
            }
            sb.append("\n--- HISTORIAL DE TRAZABILIDAD ---\n");
            List<RegistroTrazabilidad> trazas = logisticaService.getTrazabilidadPorGuia(envio.getCodigoGuia());
            for (RegistroTrazabilidad t : trazas) {
                sb.append("[").append(t.getFechaHora()).append("] ")
                  .append(t.getEvento()).append(" - ").append(t.getDetalle())
                  .append(" (").append(t.getActor()).append(")\n");
            }
            areaResultado.setText(sb.toString());
        });

        box.add(top, BorderLayout.NORTH);
        box.add(new JScrollPane(areaResultado), BorderLayout.CENTER);
        wrapper.add(box);
        return wrapper;
    }

    private JPanel crearCardWrapper() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(UIStyles.COLOR_BLANCO);
        wrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyles.GRIS_BORDE, 1),
                new EmptyBorder(24, 32, 24, 32)
        ));
        JPanel container = new JPanel(new GridBagLayout());
        container.setBackground(UIStyles.GRIS_CLARO);
        container.add(wrapper);
        return container;
    }
}
