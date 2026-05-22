package finger;

import java.awt.*;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class SettingApp extends JDialog {
    private JTextField txtAppPath;
    private JTextField txtUrlMlite;
    private JTextField txtUrlToken;
    private JButton btnSave;
    private JButton btnCancel;
    private final Properties prop = new Properties();

    public SettingApp(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        loadSettings();
    }

    private void initComponents() {
        setTitle("Pengaturan Aplikasi");
        setResizable(false);
        setSize(500, 400);
        setLayout(new BorderLayout());

        // Header Panel
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.setBackground(new Color(32, 33, 36));
        JLabel lblTitle = new JLabel("Pengaturan Aplikasi");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitle.setBorder(new EmptyBorder(10, 10, 10, 10));
        headerPanel.add(lblTitle);
        add(headerPanel, BorderLayout.NORTH);

        // Main Content Panel
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(new Color(32, 33, 36));
        contentPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        txtAppPath = createStyledTextField("");
        txtUrlMlite = createStyledTextField("");
        txtUrlToken = createStyledTextField("");

        contentPanel.add(createLabel("Lokasi Aplikasi After (Finger BPJS)"));
        JPanel pathPanel = new JPanel(new BorderLayout(5, 0));
        pathPanel.setOpaque(false);
        pathPanel.add(txtAppPath, BorderLayout.CENTER);
        JButton btnBrowse = new JButton("...");
        styleButton(btnBrowse, new Color(60, 64, 67), Color.WHITE);
        btnBrowse.setPreferredSize(new Dimension(40, 35));
        btnBrowse.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                txtAppPath.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });
        pathPanel.add(btnBrowse, BorderLayout.EAST);
        contentPanel.add(pathPanel);
        contentPanel.add(Box.createVerticalStrut(15));

        contentPanel.add(createLabel("URL MLITE"));
        contentPanel.add(txtUrlMlite);
        contentPanel.add(Box.createVerticalStrut(15));

        contentPanel.add(createLabel("URL TOKEN"));
        contentPanel.add(txtUrlToken);
        contentPanel.add(Box.createVerticalStrut(15));

        add(contentPanel, BorderLayout.CENTER);

        // Footer Panel
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footerPanel.setBackground(new Color(32, 33, 36));
        footerPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        btnSave = new JButton("Simpan");
        styleButton(btnSave, new Color(138, 180, 248), Color.BLACK);

        btnCancel = new JButton("Batal");
        styleButton(btnCancel, new Color(60, 64, 67), Color.WHITE);

        footerPanel.add(btnSave);
        footerPanel.add(btnCancel);
        add(footerPanel, BorderLayout.SOUTH);

        btnSave.addActionListener(e -> saveSettings());
        btnCancel.addActionListener(e -> dispose());
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(new Color(154, 160, 166));
        label.setFont(new Font("SansSerif", Font.PLAIN, 12));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JTextField createStyledTextField(String text) {
        JTextField field = new JTextField(text);
        field.setBackground(new Color(60, 64, 67));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(95, 99, 104)),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        field.setMaximumSize(new Dimension(Short.MAX_VALUE, 35));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        return field;
    }

    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(100, 32));
    }

    private void loadSettings() {
        try {
            prop.loadFromXML(new FileInputStream("setting/config.xml"));
            txtAppPath.setText(prop.getProperty("APP_AFTER",
                    "C:\\Program Files (x86)\\BPJS Kesehatan\\Aplikasi Sidik Jari BPJS Kesehatan\\After.exe"));
            txtUrlMlite.setText(prop.getProperty("URL_MLITE", ""));
            txtUrlToken.setText(prop.getProperty("URL_TOKEN", ""));
        } catch (Exception e) {
        }
    }

    private void saveSettings() {
        try {
            prop.setProperty("APP_AFTER", txtAppPath.getText());
            prop.setProperty("URL_MLITE", txtUrlMlite.getText());
            prop.setProperty("URL_TOKEN", txtUrlToken.getText());

            prop.storeToXML(new FileOutputStream("setting/config.xml"), "Settings App");
            JOptionPane.showMessageDialog(this, "Pengaturan Berhasil Disimpan");
            dispose();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal: " + e.getMessage());
        }
    }
}
