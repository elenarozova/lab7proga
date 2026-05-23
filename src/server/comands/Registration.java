package server.comands;

import data.LabWork;
import data.ResponsePacket;
import server.Server;
import server.interfaces.Comands;
import server.managers.PasswdManager;

import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Base64;

public class Registration implements Comands {
    @Override
    public ResponsePacket implementCommand(String[] args, LabWork labWork, Socket clientChannel, String login, String pw) {
        try {
            Connection connect = Server.dbman.getConnection();
            if (connect == null) {
                return new ResponsePacket("База данных не доступна",null);
            }
            String insertUser = """
                    insert into users(login,password,salt) values (?,?,?);
                    """;

                PreparedStatement ps = connect.prepareStatement(insertUser);
                byte[] byteSalt = new byte[16];
                String salt = Base64.getEncoder().encodeToString(byteSalt);
                String hashPassword = PasswdManager.doSecret(pw,salt);
                ps.setString(1, login);
                ps.setString(2, hashPassword);
                ps.setString(3, salt);
                ps.executeUpdate();
                Server.logger.info("Успешная регистрация {}", login);
                return new ResponsePacket("Пользователь зарегистрирован", 1);

        } catch (SQLException e) {
            return new ResponsePacket("Ошибка в регистрации ", null);
        }
    }



    @Override
    public String toString() {
        return "";
    }
}
