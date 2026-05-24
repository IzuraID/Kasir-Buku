import javax.swing.*;
import java.awt.*;

public class KasirGramedia extends JFrame {

    private CardLayout mainCardLayout = new CardLayout();
    private JPanel mainContainer = new JPanel(mainCardLayout);

    private JPanel dashboardPanel;
    private CardLayout moduleCardLayout = new CardLayout();
    private JPanel moduleContainer = new JPanel(moduleCardLayout);
    
    private StokPanel stokPanel;
    private KasirPanel kasirPanel;
    private LaporanPanel laporanPanel;

    public KasirGramedia() {
        Database.initDummyData();
        Database.loadStok();

        setTitle("Sistem Informasi Kasir Gramedia");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        LoginPanel loginPanel = new LoginPanel(this);
        createDashboardPanel();

        mainContainer.add(loginPanel, "LOGIN");
        mainContainer.add(dashboardPanel, "DASHBOARD");

        add(mainContainer);
        mainCardLayout.show(mainContainer, "LOGIN");
    }

    private void createDashboardPanel() {
        dashboardPanel = new JPanel(new BorderLayout());

        JPanel sidebar = new JPanel(new GridLayout(6, 1, 5, 5));
        sidebar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        sidebar.setPreferredSize(new Dimension(150, 0));

        JButton btnMenuStok = new JButton("Stok Barang");
        JButton btnMenuKasir = new JButton("Kasir");
        JButton btnMenuLaporan = new JButton("Laporan");
        JButton btnLogout = new JButton("Logout");

        sidebar.add(btnMenuStok);
        sidebar.add(btnMenuKasir);
        sidebar.add(btnMenuLaporan);
        sidebar.add(new JLabel("")); // spacer
        sidebar.add(btnLogout);

        stokPanel = new StokPanel();
        kasirPanel = new KasirPanel();
        laporanPanel = new LaporanPanel();

        moduleContainer.add(stokPanel, "STOK");
        moduleContainer.add(kasirPanel, "KASIR");
        moduleContainer.add(laporanPanel, "LAPORAN");

        btnMenuStok.addActionListener(e -> moduleCardLayout.show(moduleContainer, "STOK"));
        btnMenuKasir.addActionListener(e -> moduleCardLayout.show(moduleContainer, "KASIR"));
        btnMenuLaporan.addActionListener(e -> moduleCardLayout.show(moduleContainer, "LAPORAN"));
        
        btnLogout.addActionListener(e -> {
            Database.currentUser = null;
            mainCardLayout.show(mainContainer, "LOGIN");
        });

        dashboardPanel.add(sidebar, BorderLayout.WEST);
        dashboardPanel.add(moduleContainer, BorderLayout.CENTER);
    }

    public void onLoginSuccess() {
        // Show modules based on role
        if (Database.currentUser.status.equals("kasir")) {
            moduleCardLayout.show(moduleContainer, "KASIR");
        } else if (Database.currentUser.status.equals("manajer")) {
            moduleCardLayout.show(moduleContainer, "LAPORAN");
        } else {
            moduleCardLayout.show(moduleContainer, "STOK");
        }
        stokPanel.refreshTableStok();
        mainCardLayout.show(mainContainer, "DASHBOARD");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new KasirGramedia().setVisible(true));
    }
}
