package server.comands;

import data.LabWork;
import data.ResponsePacket;
import server.Server;
import server.interfaces.Comands;

import java.net.Socket;
import java.util.Map;

public class RemoveKey implements Comands {
    @Override
    public ResponsePacket implementCommand(String[] args, LabWork labWork, Socket clientChannel, String login, String pw) {
        Integer key;
        try {
            key = Integer.parseInt(args[0]);
        } catch (Exception e) {
            return new ResponsePacket("Ошибка: Ключ должен быть целым числом.", null);
        }
        if(Server.dbman.delete(key, login)) {
            Server.colman.remove(key);
            return new ResponsePacket("Объект под ключом " + key + " был удален.", null);
        }
        Map<Integer, LabWork> laba = Server.colman.getLabWork();
        synchronized (laba) {
            if (laba.containsKey(key)) {
                return new ResponsePacket("Объект " + key + " не ваш, у вас нет прав, чтобы удалить его", null);
            }
        }
        return new ResponsePacket("Значения с ключом " + key + " нет в коллекции.", null);
    }

    @Override
    public String toString(){
        return "remove_key: Удалить элемент из коллекции по его ключу";
    }

}
