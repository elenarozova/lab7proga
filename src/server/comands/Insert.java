package server.comands;

import data.Generate;
import data.LabWork;
import data.ResponsePacket;
import server.Server;
import server.interfaces.Comands;

import java.net.Socket;

public class Insert implements Comands {
    @Override
    public ResponsePacket implementCommand(String[] args, LabWork labWork, Socket clientChannel, String login, String pw) {
        LabWork laba =  labWork;
        Integer id = Server.dbman.addDB(Integer.parseInt(args[0]), laba, login);
        if (id == null) {
            return new ResponsePacket("Ошибка: Не удалось добавить объект в базу данных.", null);
        }

        Server.colman.getLabWork().put(id,Server.dbman.getLDB(id, login));

        return new ResponsePacket("Объект (Лабораторная работа) был добавлен в коллекцию.", labWork);
    }

    @Override
    public String toString(){return "insert: Добавить новый элемент с заданным ключом";}


}
