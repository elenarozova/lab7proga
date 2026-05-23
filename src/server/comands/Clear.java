package server.comands;

import data.LabWork;
import data.ResponsePacket;
import server.interfaces.Comands;
import server.Server;
import java.net.Socket;

public class Clear implements Comands {
    @Override
    public ResponsePacket implementCommand(String[] args, LabWork labWork, Socket clientChannel, String login, String pw) {
        try {
            Server.dbman.clearDB(login);
            Server.colman.setLabWork(Server.dbman.getDB());
            return new ResponsePacket("Все ваши элементы были удалены из коллекции", null);
        } catch (Exception e) {
            return new ResponsePacket("Ошибка при отчистке коллекции", null);
        }
    }

    @Override
    public String toString(){
        return "clear: Очищает словарь";
    }
}
