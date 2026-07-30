/*
 * Fixed version - Reuse instance (singleton) + Auto Print + JavaFX cleanup fix
 */
package finger;

import java.awt.AWTException;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.concurrent.Worker;
import static javafx.concurrent.Worker.State.FAILED;
import javafx.embed.swing.JFXPanel;
import javafx.event.EventHandler;
import javafx.print.PageLayout;
import javafx.print.PageOrientation;
import javafx.print.Paper;
import javafx.print.PrinterJob;
import javafx.scene.Scene;
import javafx.scene.web.PopupFeatures;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebEvent;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Callback;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class fingerweb extends javax.swing.JFrame {
    private String urlpanggil = "", url = "", app = "", no_peserta = "", query = "";
    private final JTextField txtURL = new JTextField();
    private WebEngine engine;
    private WebView webView;              // ← Simpan referensi WebView
    private boolean sceneCreated = false; // ← Guard flag
    private final JPanel panel = new JPanel(new BorderLayout());
    private final JProgressBar progressBar = new JProgressBar();
    private final JFXPanel jfxPanel = new JFXPanel();
    private final JLabel lblStatus = new JLabel();
    private final fungsi fun = new fungsi();

    public fingerweb(java.awt.Frame parent, boolean modal) {
        initComponents();
        initComponents2();
    }

    private void initComponents2() {
        txtURL.addActionListener((ActionEvent e) -> {
            loadURL(txtURL.getText());
        });

        progressBar.setPreferredSize(new Dimension(getWidth(), getHeight()));
        progressBar.setStringPainted(true);
        panel.add(jfxPanel, BorderLayout.CENTER);

        JInternalFrame jInternalFrame1 = new JInternalFrame();
        jInternalFrame1.setLayout(new BorderLayout());
        jInternalFrame1.setMaximizable(true);
        jInternalFrame1.add(panel, BorderLayout.CENTER);
        jInternalFrame1.add(jPanel1, BorderLayout.PAGE_END);
        jInternalFrame1.setVisible(true);

        this.add(jInternalFrame1);
        try {
            jInternalFrame1.setMaximum(true);
        } catch (java.beans.PropertyVetoException e1) {
            e1.printStackTrace();
        }
    }

    private void createScene() {
        if (sceneCreated) return;   // ← Jangan buat scene berkali-kali pada instance yang sama
        sceneCreated = true;

        Platform.runLater(() -> {
            webView = new WebView();          // ← Pakai field class
            engine = webView.getEngine();
            engine.setJavaScriptEnabled(true);

            engine.setCreatePopupHandler(new Callback<PopupFeatures, WebEngine>() {
                @Override
                public WebEngine call(PopupFeatures p) {
                    Stage stage = new Stage(StageStyle.TRANSPARENT);
                    return webView.getEngine();
                }
            });

            engine.titleProperty().addListener((ObservableValue<? extends String> observable, String oldValue, final String newValue) -> {
                SwingUtilities.invokeLater(() -> {
                    fingerweb.this.setTitle(newValue);
                });
            });

            engine.setOnStatusChanged((final WebEvent<String> event) -> {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText(event.getData());
                });
            });

            engine.getLoadWorker().workDoneProperty().addListener((ObservableValue<? extends Number> observableValue, Number oldValue, final Number newValue) -> {
                SwingUtilities.invokeLater(() -> {
                    progressBar.setValue(newValue.intValue());
                });
            });

            engine.getLoadWorker().exceptionProperty().addListener((ObservableValue<? extends Throwable> o, Throwable old, final Throwable value) -> {
                if (engine.getLoadWorker().getState() == FAILED) {
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(
                                panel,
                                (value != null) ?
                                        engine.getLocation() + "\n" + value.getMessage() :
                                        engine.getLocation() + "\nUnexpected Catatan.",
                                "Loading Catatan...",
                                JOptionPane.ERROR_MESSAGE);
                    });
                }
            });

            engine.locationProperty().addListener((ObservableValue<? extends String> ov, String oldValue, final String newValue) -> {
                SwingUtilities.invokeLater(() -> {
                    txtURL.setText(newValue);
                });
            });

            engine.getLoadWorker().stateProperty().addListener(new ChangeListener<Worker.State>() {
                @Override
                public void changed(ObservableValue ov, Worker.State oldState, Worker.State newState) {
                    if (newState == Worker.State.SUCCEEDED) {
                        try {
                            // Kosong — silakan tambah logic jika perlu
                        } catch (Exception ex) {
                            System.out.println("Notifikasi : " + ex);
                        }
                    }
                }
            });

            engine.setOnAlert(new EventHandler<WebEvent<String>>() {
                @Override
                public void handle(WebEvent<String> arg0) {
                    JOptionPane.showMessageDialog(null, arg0.getData(), "Notifikasi", JOptionPane.INFORMATION_MESSAGE);
                }
            });

            jfxPanel.setScene(new Scene(webView));
        });
    }

    public void loadURL(String url) {
        urlpanggil = url;
        createScene();   // Aman dipanggil berulang karena ada guard flag

        Platform.runLater(() -> {
            try {
                engine.load(url);
            } catch (Exception exception) {
                engine.load(url);
            }
        });
    }

    // ============================================
    // METHOD BARU: Print langsung dari WebView
    // ============================================
    public void printSEP() {
        Platform.runLater(() -> {
            try {
                PrinterJob job = PrinterJob.createPrinterJob();
                if (job == null) {
                    SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(fingerweb.this, "Printer tidak tersedia!")
                    );
                    return;
                }

                // Setting kertas A4
                PageLayout pageLayout = job.getPrinter().createPageLayout(
                    Paper.A4, PageOrientation.PORTRAIT, 0, 0, 0, 0
                );
                job.getJobSettings().setPageLayout(pageLayout);

                // Print WebView
                boolean success = job.printPage(webView);

                if (success) {
                    job.endJob();
                } else {
                    job.cancelJob();
                }

                // FIX: Sembunyikan dialog (jangan dispose), agar bisa dipakai lagi
                SwingUtilities.invokeLater(() -> {
                    if (success) {
                        JOptionPane.showMessageDialog(fingerweb.this, "SEP berhasil dicetak!");
                    }
                    setVisible(false);
                });

            } catch (Exception ex) {
                ex.printStackTrace();
                SwingUtilities.invokeLater(() -> setVisible(false));
            }
        });
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        jPanel1 = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();

        jPanel1.setMinimumSize(new java.awt.Dimension(250, 50));
        jPanel1.setPreferredSize(new java.awt.Dimension(200, 50));
        jPanel1.setSize(new java.awt.Dimension(200, 50));
        jPanel1.setSize(new java.awt.Dimension(400, 400));

        jButton1.setBackground(new java.awt.Color(51, 51, 255));
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("Cetak SEP");
        jButton1.setAlignmentY(0.0F);
        jButton1.setPreferredSize(new java.awt.Dimension(100, 50));
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setBackground(new java.awt.Color(255, 51, 102));
        jButton2.setForeground(new java.awt.Color(255, 255, 255));
        jButton2.setText("Kembali");
        jButton2.setPreferredSize(new java.awt.Dimension(100, 50));
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 334, Short.MAX_VALUE)
                .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 304, Short.MAX_VALUE))
        );

        // FIX: Ganti EXIT_ON_CLOSE ke HIDE_ON_CLOSE agar instance tidak di-destroy saat user klik tombol X
        setDefaultCloseOperation(javax.swing.WindowConstants.HIDE_ON_CLOSE);
        setResizable(false);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1530, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 742, Short.MAX_VALUE)
        );

        pack();
    }

    // ============================================
    // CETAK SEP — langsung print dari WebView
    // ============================================
    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {
        fun.setNoFung(no_peserta);
        try {
            fun.callBrowser();
        } catch (NoSuchAlgorithmException | KeyManagementException | IOException | AWTException ex) {
            Logger.getLogger(fingerweb.class.getName()).log(Level.SEVERE, null, ex);
        }
            dispose();
    }

    // ============================================
    // KEMBALI — FIX: jangan cleanup manual agresif, cukup sembunyikan
    // ============================================
    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {
        if (fun.isDev() == false) {
            fun.closeApp("After");
        }
        setVisible(false);
    }

    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(fingerweb.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(() -> {
            fingerweb dialog = new fingerweb(new javax.swing.JFrame(), true);
            dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    System.exit(0);
                }
            });
        });
    }

    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JPanel jPanel1;

    public void setNo(String nopeserta) {
        no_peserta = nopeserta;
    }
}
