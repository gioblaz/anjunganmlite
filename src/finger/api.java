/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package finger;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;

/**
 *
 * @author adlyhidayat
 */
public class api {
    String jsonString = "", nomer = "", query = "", kolom = "", app = "", angka = "", url = "", URL = "",
            no_rkm_medis = "", no_rawat = "", userStr = "", passStr = "";
    Boolean isRegis = false;
    private HttpHeaders headers;
    private HttpEntity requestEntity;
    private final ObjectMapper mapper = new ObjectMapper();
    private JsonNode root;

    public String[] checkSetting() throws NoSuchAlgorithmException, KeyManagementException, IOException {
        fungsi fun = new fungsi();
        String[] value = new String[2];
        headers = new HttpHeaders();
        headers.add("x-header-token", fun.token());
        requestEntity = new HttpEntity(headers);
        URL = fun.urlB() + "/afm/caribio";
        root = mapper.readTree(fun.getRest().exchange(URL, HttpMethod.POST, requestEntity, String.class).getBody());
        value[0] = root.path("response").path("nama_instansi").asText();
        value[1] = fun.urlB() + "/" + root.path("response").path("logo").asText();
        return value;
    }

    public String checkSepPasien(String no_peserta)
            throws NoSuchAlgorithmException, KeyManagementException, IOException {
        fungsi fun = new fungsi();
        String sep;
        headers = new HttpHeaders();
        headers.add("x-header-token", fun.token());
        jsonString = "{"
                + "\"nomor_kartu\":\"" + no_peserta + "\""
                + "}";
        requestEntity = new HttpEntity(jsonString, headers);
        URL = fun.urlB() + "/afm/carisep";
        root = mapper.readTree(fun.getRest().exchange(URL, HttpMethod.POST, requestEntity, String.class).getBody());
        sep = root.path("response").path("no_sep").asText();
        return sep;
    }

    public String[] checkFingerUser() throws NoSuchAlgorithmException, KeyManagementException, IOException {
        fungsi fun = new fungsi();
        String[] value = new String[2];
        headers = new HttpHeaders();
        headers.add("x-header-token", fun.token());
        requestEntity = new HttpEntity(headers);
        URL = fun.urlB() + "/afm/carifing";
        root = mapper.readTree(fun.getRest().exchange(URL, HttpMethod.POST, requestEntity, String.class).getBody());
        value[0] = root.path("response").path("user").asText();
        value[1] = root.path("response").path("pass").asText();
        return value;
    }

    public void addAntrian(String nomor_kartu, String no_rkm_medis)
            throws NoSuchAlgorithmException, KeyManagementException, IOException {
        fungsi fun = new fungsi();
        headers = new HttpHeaders();
        headers.add("x-header-token", "asuKabeh1#");
        jsonString = "{"
                + "\"nomor_kartu\":\"" + nomor_kartu + "\","
                + "\"no_rkm_medis\":\"" + no_rkm_medis + "\""
                + "}";
        System.out.println("JSON : " + jsonString);
        requestEntity = new HttpEntity(jsonString, headers);
        URL = "/jknmobile_v2/anjungan/add";

        root = mapper.readTree(fun.getRest().exchange(URL, HttpMethod.POST, requestEntity, String.class).getBody());
        System.out.println(root.path("metadata"));
    }

    public String[] checkPasien(String no_rm, String kolom)
            throws NoSuchAlgorithmException, KeyManagementException, IOException {
        fungsi fun = new fungsi();
        String[] value = new String[2];
        headers = new HttpHeaders();
        headers.add("x-header-token", fun.token());
        jsonString = "{"
                + "\"nomor_kartu\":\"" + no_rm + "\","
                + "\"kolom\":\"" + kolom + "\""
                + "}";
        requestEntity = new HttpEntity(jsonString, headers);
        URL = fun.urlB() + "/afm/caripasien";
        root = mapper.readTree(fun.getRest().exchange(URL, HttpMethod.POST, requestEntity, String.class).getBody());
        value[0] = root.path("response").path("no_peserta").asText();
        value[1] = root.path("response").path("no_rkm_medis").asText();
        return value;
    }

    public Boolean checkRegPasien(String no_rm) throws NoSuchAlgorithmException, KeyManagementException, IOException {
        fungsi fun = new fungsi();
        headers = new HttpHeaders();
        headers.add("x-header-token", fun.token());
        jsonString = "{"
                + "\"nomor_kartu\":\"" + no_rm + "\""
                + "}";
        requestEntity = new HttpEntity(jsonString, headers);
        URL = fun.urlB() + "/afm/carireg";
        root = mapper.readTree(fun.getRest().exchange(URL, HttpMethod.POST, requestEntity, String.class).getBody());
        no_rawat = root.path("response").path("no_rawat").asText();
        if (!no_rawat.equals("Belum Terdaftar")) {
            isRegis = true;
        }
        if (no_rawat.equals("Belum Terdaftar")) {
            isRegis = false;
        }
        return isRegis;
    }
}
