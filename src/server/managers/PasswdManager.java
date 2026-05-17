package server.managers;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Properties;

public class PasswdManager {
    private static final String PAPER = readPaper();

    private static String readPaper() {
        Properties prop = new Properties();
        try (FileInputStream input = new FileInputStream("paper.properties")) {
            prop.load(input);
            String PEPPER = prop.getProperty("secret.pepper");
            return PEPPER;
        } catch (IOException ex) {
            return "paper_for_seventh_laba";
        }
    }
    public static String doSecret(String pw, String SALT){
        try {
            MessageDigest md = MessageDigest.getInstance("MD2");
            byte[] hash = md.digest((PAPER+pw+SALT).getBytes());
            String secret = new String(hash, StandardCharsets.UTF_8);
            return secret;
        } catch (NoSuchAlgorithmException e) {
            return null;
        }
    }

}
