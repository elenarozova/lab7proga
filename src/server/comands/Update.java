package server.comands;

import data.Generate;
import data.LabWork;
import data.ResponsePacket;
import server.Server;
import server.interfaces.Comands;

import java.net.Socket;
import java.util.Map;

public class Update implements Comands {
    @Override
    public ResponsePacket implementCommand(String[] args, LabWork labWork, Socket clientChannel, String login, String pw) {
        if (labWork==null){
            return new ResponsePacket("Ошибка: Не передана лабораторная работа для сравнения", null);
        }
        Integer key;
        try {
            key = Integer.parseInt(args[0]);
        } catch (Exception e) {
            return new ResponsePacket("Ошибка: Ключ должен быть целым числом.", null);
        }
        Map<Integer, LabWork> labaMap = Server.colman.getLabWork();
        if (Server.dbman.update(key, labWork, login)) {
            labaMap.replace(key, labWork);
            return new ResponsePacket("Значение коллекции, ключ которой - " + key + ", было заменено.", null);
        } else {
            synchronized (labaMap) {
                if (labaMap.containsKey(key)) {
                    return new ResponsePacket("Объект под ключом " + key + " не ваш, у вас нет прав его менять", null);
                }
            }
            return new ResponsePacket("Объекта с данным ключом в коллекции не найдено", null);
        }
    }

    @Override
    public String toString(){
        return "update: Обновить значение элемента коллекции, id которого равен заданному";
    }

}