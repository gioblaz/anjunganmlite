/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package finger;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.File;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import javax.swing.JOptionPane;
import org.apache.http.conn.scheme.Scheme;
import org.apache.http.conn.ssl.SSLSocketFactory;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
 *
 * @author adlyhidayat
 */
public class fungsi {

    // private PreparedStatement ps;
    // private ResultSet rs;
    // private ResultSetMetaData rsmd;
    private String url = "", urlB = "", app = "", no_peserta = "";
    private SSLContext sslContext;
    private SSLSocketFactory sslFactory;
    private Scheme scheme;
    private HttpComponentsClientHttpRequestFactory factory;
    private static final Properties prop = new Properties();
    private final api hi = new api();

    public fungsi() {

    }

    public void callBrowser() throws NoSuchAlgorithmException, KeyManagementException, IOException, AWTException {
        String sep = hi.checkSepPasien(no_peserta);
        if (sep.equals("empty")) {
            JOptionPane.showMessageDialog(null, "SEP Belum Diterbitkan !!!");
            return; // tambahkan return agar tidak lanjut eksekusi
        }

        url = urlB() + "/anjungan/sep/cetaksep/" + sep;
        app = "C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe " +
              "--kiosk-printing \"" + url + "\"";

        Runtime roll = Runtime.getRuntime();
        Robot robot = new Robot();

        // Loop untuk print 2 copy
        int jumlahCopy = 2;
        for (int i = 0; i < jumlahCopy; i++) {
            try {
                // Buka Chrome dengan kiosk-printing
                roll.exec(app);

                // Tunggu halaman load & print dialog proses
                Thread.sleep(2000);

                // Trigger Enter (jika diperlukan oleh aplikasi-mu)
                robot.keyPress(KeyEvent.VK_ENTER);
                robot.keyRelease(KeyEvent.VK_ENTER);

                // Jika masih ada copy berikutnya, tunggu print job selesai
                if (i < jumlahCopy - 1) {
                    Thread.sleep(2000); // delay 5 detik antar print
                }

            } catch (IOException ex) {
                Logger.getLogger(tampil.class.getName()).log(Level.SEVERE, null, ex);
            } catch (InterruptedException ex) {
                Logger.getLogger(tampil.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }

    public String appPath() throws FileNotFoundException, IOException {
        prop.loadFromXML(new FileInputStream("setting/config.xml"));
        app = prop.getProperty("APP_AFTER",
                "C:\\Face Recognition BPJS\\frista.v.3.0.1\\frista.exe");
        return app;
    }

    public void getRobot(String no_peserta)
            throws AWTException, InterruptedException, NoSuchAlgorithmException, IOException, KeyManagementException {
        String[] finger = hi.checkFingerUser();
        app = appPath();
        String processName = new File(app).getName();
        Runtime roll = Runtime.getRuntime();
        try {
            roll.exec(app);
        } catch (IOException ex) {
            Logger.getLogger(tampil.class.getName()).log(Level.SEVERE, null, ex);
        }

        // Tunggu maksimal 10 detik sampai proses muncul di task manager
        int limit = 0;
        while (!isProcessRunning(processName) && limit < 10) {
            Thread.sleep(1000);
            limit++;
        }
        // Tambahan 5 detik untuk memastikan UI benar-benar siap
        Thread.sleep(5000);

        Robot robot = new Robot();

        // Jamin fokus menggunakan Alt + Tab
        robot.keyPress(KeyEvent.VK_ALT);
        robot.keyPress(KeyEvent.VK_TAB);
        robot.keyRelease(KeyEvent.VK_TAB);
        robot.keyRelease(KeyEvent.VK_ALT);
        Thread.sleep(1000);

        robot.mouseMove(700, 700); // Ganti koordinat ini sesuai dengan posisi jendela

        // Klik kiri untuk memberikan fokus
        robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
        robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
        autoRobot(finger[0]);
        robot.keyPress(KeyEvent.VK_TAB);
        robot.keyRelease(KeyEvent.VK_TAB);
        Thread.sleep(2000);
        autoRobot(finger[1]);
        robot.keyPress(KeyEvent.VK_TAB);
        robot.keyRelease(KeyEvent.VK_TAB);
        robot.keyPress(KeyEvent.VK_SPACE);
        robot.keyRelease(KeyEvent.VK_SPACE);
        Thread.sleep(2000);
        robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
        robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
        autoRobot(no_peserta);
    }

    public String urlB() throws FileNotFoundException, IOException {
        prop.loadFromXML(new FileInputStream("setting/config.xml"));
        urlB = prop.getProperty("URL_MLITE");
        return urlB;
    }

    public String token() throws FileNotFoundException, IOException {
        prop.loadFromXML(new FileInputStream("setting/config.xml"));
        urlB = prop.getProperty("URL_TOKEN");
        return urlB;
    }

    public String tanggalHariIni(String formatTgl, String param) {
        String date = "";
        LocalDate dateObj = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(formatTgl);
        date = dateObj.format(formatter);
        if (param.equals("hari")) {
            DayOfWeek datelain = dateObj.getDayOfWeek();
            date = datelain.toString();
        }
        return date;
    }

    public void closeApp(String app) {
        Runtime rt = Runtime.getRuntime();

        try {
            rt.exec("taskkill /F /IM " + app + ".exe");
        } catch (IOException ex) {
            Logger.getLogger(tampil.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public void setNoFung(String nopeserta) {
        no_peserta = nopeserta;
    }

    public RestTemplate getRest() throws NoSuchAlgorithmException, KeyManagementException {
        sslContext = SSLContext.getInstance("SSL");
        TrustManager[] trustManagers = {
                new X509TrustManager() {
                    @Override
                    public X509Certificate[] getAcceptedIssuers() {
                        return null;
                    }

                    @Override
                    public void checkServerTrusted(X509Certificate[] arg0, String arg1) throws CertificateException {
                    }

                    @Override
                    public void checkClientTrusted(X509Certificate[] arg0, String arg1) throws CertificateException {
                    }
                }
        };
        sslContext.init(null, trustManagers, new SecureRandom());
        sslFactory = new SSLSocketFactory(sslContext, SSLSocketFactory.ALLOW_ALL_HOSTNAME_VERIFIER);
        scheme = new Scheme("https", 443, sslFactory);
        factory = new HttpComponentsClientHttpRequestFactory();
        factory.getHttpClient().getConnectionManager().getSchemeRegistry().register(scheme);
        return new RestTemplate(factory);
    }

    public static Boolean isDev() {
        return false;
    }

    public static Boolean isDamanhuri() {
        return true;
    }

    public void autoRobot(String insert) throws AWTException, InterruptedException {
        Robot robot = new Robot();
        Thread.sleep(200);
        StringSelection stringSelectionuser = new StringSelection(insert);
        Clipboard clipboarduser = Toolkit.getDefaultToolkit().getSystemClipboard();
        clipboarduser.setContents(stringSelectionuser, stringSelectionuser);
        Thread.sleep(200);
        robot.keyPress(KeyEvent.VK_CONTROL);
        robot.keyPress(KeyEvent.VK_V);
        robot.keyRelease(KeyEvent.VK_V);
        robot.keyRelease(KeyEvent.VK_CONTROL);
    }

    public void autoRobotTab(String insert) throws AWTException, InterruptedException {
        Robot robot = new Robot();
        Thread.sleep(200);
        StringSelection stringSelectionuser = new StringSelection(insert);
        Clipboard clipboarduser = Toolkit.getDefaultToolkit().getSystemClipboard();
        clipboarduser.setContents(stringSelectionuser, stringSelectionuser);
        Thread.sleep(200);
        robot.keyPress(KeyEvent.VK_ALT);
        robot.keyPress(KeyEvent.VK_TAB);
        robot.keyRelease(KeyEvent.VK_TAB);
        robot.keyRelease(KeyEvent.VK_ALT);
        Thread.sleep(200);
        robot.keyPress(KeyEvent.VK_CONTROL);
        robot.keyPress(KeyEvent.VK_V);
        robot.keyRelease(KeyEvent.VK_V);
        robot.keyRelease(KeyEvent.VK_CONTROL);
    }

    public boolean isProcessRunning(String processName) {
        try {
            Process p = Runtime.getRuntime().exec("tasklist /FI \"IMAGENAME eq " + processName + "\"");
            BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.contains(processName)) {
                    return true;
                }
            }
        } catch (IOException e) {
        }
        return false;
    }
}
