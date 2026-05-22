package finger;

import java.awt.*;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.print.*;
import javax.print.attribute.standard.Media;
import javax.print.attribute.standard.MediaSizeName;

public class SettingPrinter extends JDialog {
    private JComboBox<String> cmbPrinter;
    private JComboBox<String> cmbPaper;
    private JComboBox<String> cmbLayout;
    private JComboBox<String> cmbMargin;
    private JTextField txtZoom;
    private JTextField txtWidth;
    private JCheckBox chkHeader;
    private JCheckBox chkBackground;
    private JButton btnSave;
    private JButton btnCancel;
    private final Properties prop = new Properties();

    public SettingPrinter(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        loadPrinters();
        loadSettings();
    }

    private void initComponents() {
        setTitle("Setelan Cetak");
        setResizable(false);
        setSize(500, 650);
        setLayout(new BorderLayout());

        // Header Panel
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.setBackground(new Color(32, 33, 36));
        JLabel lblTitle = new JLabel("Setelan Cetak");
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

        cmbPrinter = createStyledComboBox();
        cmbPrinter.addActionListener(e -> loadPapers());

        cmbPaper = createStyledComboBox();

        cmbLayout = createStyledComboBox();
        cmbLayout.addItem("Potret");
        cmbLayout.addItem("Lanskap");

        cmbMargin = createStyledComboBox();
        cmbMargin.addItem("Default");
        cmbMargin.addItem("Tanpa Margin (0)");
        cmbMargin.addItem("Minimum (Hardware)");

        txtZoom = createStyledTextField("1.0");
        txtWidth = createStyledTextField("Auto");

        contentPanel.add(createLabel("Tujuan (Printer)"));
        contentPanel.add(cmbPrinter);
        contentPanel.add(Box.createVerticalStrut(15));

        contentPanel.add(createLabel("Ukuran kertas"));
        contentPanel.add(cmbPaper);
        contentPanel.add(Box.createVerticalStrut(15));

        contentPanel.add(createLabel("Tata letak"));
        contentPanel.add(cmbLayout);
        contentPanel.add(Box.createVerticalStrut(15));

        contentPanel.add(createLabel("Margin"));
        contentPanel.add(cmbMargin);
        contentPanel.add(Box.createVerticalStrut(15));

        contentPanel.add(createLabel("Skala (Zoom) - Default 1.0"));
        contentPanel.add(txtZoom);
        contentPanel.add(Box.createVerticalStrut(15));

        contentPanel.add(createLabel("Lebar Override (pixels) - Kosongkan untuk Auto"));
        contentPanel.add(txtWidth);
        contentPanel.add(Box.createVerticalStrut(15));

        JPanel optionsPanel = new JPanel(new GridLayout(1, 2));
        optionsPanel.setOpaque(false);
        chkHeader = createStyledCheckBox("Header/Footer");
        chkBackground = createStyledCheckBox("Background");
        optionsPanel.add(chkHeader);
        optionsPanel.add(chkBackground);

        contentPanel.add(createLabel("Opsi"));
        contentPanel.add(optionsPanel);

        JScrollPane scroll = new JScrollPane(contentPanel);
        scroll.setBorder(null);
        add(scroll, BorderLayout.CENTER);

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

    private JComboBox<String> createStyledComboBox() {
        JComboBox<String> combo = new JComboBox<>();
        combo.setBackground(new Color(60, 64, 67));
        combo.setForeground(Color.WHITE);
        combo.setBorder(BorderFactory.createLineBorder(new Color(95, 99, 104)));
        combo.setMaximumSize(new Dimension(Short.MAX_VALUE, 35));
        combo.setAlignmentX(Component.LEFT_ALIGNMENT);
        return combo;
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

    private JCheckBox createStyledCheckBox(String text) {
        JCheckBox check = new JCheckBox(text);
        check.setForeground(Color.WHITE);
        check.setOpaque(false);
        check.setFocusPainted(false);
        return check;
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

    private void loadPrinters() {
        cmbPrinter.removeAllItems();
        PrintService[] services = PrintServiceLookup.lookupPrintServices(null, null);
        for (PrintService service : services) {
            cmbPrinter.addItem(service.getName());
        }
        PrintService def = PrintServiceLookup.lookupDefaultPrintService();
        if (def != null) {
            cmbPrinter.setSelectedItem(def.getName());
        }
    }

    private void loadPapers() {
        cmbPaper.removeAllItems();
        String printerName = (String) cmbPrinter.getSelectedItem();
        if (printerName != null) {
            PrintService[] services = PrintServiceLookup.lookupPrintServices(null, null);
            for (PrintService service : services) {
                if (service.getName().equals(printerName)) {
                    Object mediaAttr = service.getSupportedAttributeValues(Media.class, null, null);
                    if (mediaAttr instanceof Media[]) {
                        for (Media media : (Media[]) mediaAttr) {
                            if (media instanceof MediaSizeName) {
                                cmbPaper.addItem(media.toString());
                            }
                        }
                    }
                    break;
                }
            }
        }

        // Fallback for common sizes if empty
        if (cmbPaper.getItemCount() == 0) {
            cmbPaper.addItem("A4");
            cmbPaper.addItem("Legal");
            cmbPaper.addItem("Letter");
            cmbPaper.addItem("80mm (Thermal)");
        }
    }

    private void loadSettings() {
        try {
            prop.loadFromXML(new FileInputStream("setting/config.xml"));
            String printerName = prop.getProperty("PRINTER_NAME");
            if (printerName != null) {
                cmbPrinter.setSelectedItem(printerName);
            }

            String paperName = prop.getProperty("PRINTER_PAPER");
            if (paperName != null) {
                cmbPaper.setSelectedItem(paperName);
            }

            cmbLayout.setSelectedItem(prop.getProperty("PRINTER_LAYOUT", "Potret"));
            cmbMargin.setSelectedItem(prop.getProperty("PRINTER_MARGIN", "Default"));
            txtZoom.setText(prop.getProperty("PRINTER_ZOOM", "1.0"));
            txtWidth.setText(prop.getProperty("PRINTER_WIDTH", "Auto"));
            chkHeader.setSelected(Boolean.parseBoolean(prop.getProperty("PRINTER_HEADER", "false")));
            chkBackground.setSelected(Boolean.parseBoolean(prop.getProperty("PRINTER_BG", "false")));
        } catch (Exception e) {
            // New settings
        }
    }

    private void saveSettings() {
        try {
            prop.setProperty("PRINTER_NAME", cmbPrinter.getSelectedItem().toString());
            prop.setProperty("PRINTER_PAPER",
                    cmbPaper.getSelectedItem() != null ? cmbPaper.getSelectedItem().toString() : "");
            prop.setProperty("PRINTER_LAYOUT", cmbLayout.getSelectedItem().toString());
            prop.setProperty("PRINTER_MARGIN", cmbMargin.getSelectedItem().toString());
            prop.setProperty("PRINTER_ZOOM", txtZoom.getText());
            prop.setProperty("PRINTER_WIDTH", txtWidth.getText());
            prop.setProperty("PRINTER_HEADER", String.valueOf(chkHeader.isSelected()));
            prop.setProperty("PRINTER_BG", String.valueOf(chkBackground.isSelected()));

            prop.storeToXML(new FileOutputStream("setting/config.xml"), "Settings Cetak");
            JOptionPane.showMessageDialog(this, "Pengaturan Berhasil Disimpan");
            dispose();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal: " + e.getMessage());
        }
    }
}
