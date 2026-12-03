package ui;

import java.awt.*;
import javax.swing.*;
import model.Administrador;
import model.Cliente;
import model.Repartidor;
import service.LogisticaService;

public class ServiRutasApp extends JFrame {
    private final LogisticaService logisticaService;
    private final CardLayout mainLayout;
    private final JPanel mainContainer;
    private final PantallaInicialPanel pantallaInicial;

    public ServiRutasApp() {
        this.logisticaService = new LogisticaService();

        setTitle("ServiRutas Colombia S.A.S. — Sistema Integral de Gestión Logística");
        setSize(1260, 760);
        setMinimumSize(new Dimension(1024, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        mainLayout = new CardLayout();
        mainContainer = new JPanel(mainLayout);

        pantallaInicial = new PantallaInicialPanel(this, logisticaService);
        mainContainer.add(pantallaInicial, "INICIO");

        add(mainContainer);
        mainLayout.show(mainContainer, "INICIO");
    }

    public void abrirPanelAdministrador(Administrador admin) {
        AdminPanel adminPanel = new AdminPanel(this, logisticaService, admin);
        mainContainer.add(adminPanel, "ADMIN_PANEL");
        mainLayout.show(mainContainer, "ADMIN_PANEL");
    }

    public void abrirPanelCliente(Cliente cliente) {
        ClientePanel clientePanel = new ClientePanel(this, logisticaService, cliente);
        mainContainer.add(clientePanel, "CLIENTE_PANEL");
        mainLayout.show(mainContainer, "CLIENTE_PANEL");
    }

    public void abrirPanelRepartidor(Repartidor repartidor) {
        RepartidorPanel repPanel = new RepartidorPanel(this, logisticaService, repartidor);
        mainContainer.add(repPanel, "REPARTIDOR_PANEL");
        mainLayout.show(mainContainer, "REPARTIDOR_PANEL");
    }

    public void volverInicio() {
        mainLayout.show(mainContainer, "INICIO");
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> {
            ServiRutasApp app = new ServiRutasApp();
            app.setVisible(true);
        });
    }
}
