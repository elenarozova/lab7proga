package server.comands;

import data.LabWork;
import data.ResponsePacket;
import server.Server;
import server.interfaces.Comands;
import server.managers.PasswdManager;

import java.net.Socket;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Login implements Comands {

    @Override
    public ResponsePacket implementCommand(String[] args, LabWork labWork, Socket clientChannel, String login, String pw) {
        try {
            Connection connect = Server.dbman.getConnection();
            if (connect == null) {
                return new ResponsePacket("База данных не доступна", null);
            }
            String giveLog = """
                    select password, salt from users where login=?;
                    """;
            PreparedStatement ps = connect.prepareStatement(giveLog);
            ps.setString(1, login);
            ResultSet rs = ps.executeQuery();
            if (rs.next()){
                String passHash = rs.getString("password");
                String salt = rs.getString("salt");
                String checkHash = PasswdManager.doSecret(pw,salt);
                if (passHash.equals(checkHash)){
                    Server.logger.info("Успешный вход {}",login);
                    return new ResponsePacket("Успешно вошли в аккаунт", 1);
                } else {
                    return new ResponsePacket("Неверный пароль", null);
                }
            } else {
                return new ResponsePacket("Пользователь не найден", null);
            }


        } catch (SQLException e) {
            return new ResponsePacket("Ошибка в регистрации", null);
        }

    }

    @Override
    public String toString() {
        return  "";
    }
}
