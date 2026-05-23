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
        Integer key = Server.dbman.add(Integer.parseInt(args[0]), laba, login);
        if (key == null) {
            return new ResponsePacket("Ошибка: Не удалось добавить объект в базу данных. (Скорее всего элемент с данным ключом уже есть в коллекции)", null);
        }
        Server.colman.getLabWork().put(key,labWork);
        Server.logger.info("Пользователь " + login + " добавил элемент с ключом: " + key);
        return new ResponsePacket("Объект (Лабораторная работа) был добавлен в коллекцию.", labWork);
    }

    @Override
    public String toString(){return "insert: Добавить новый элемент с заданным ключом";}


}
