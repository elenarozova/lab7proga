package server.comands;

import data.Generate;
import data.LabWork;
import data.ResponsePacket;
import server.interfaces.Comands;

import java.net.Socket;
import java.util.Map;

import server.Server;
public class ReplaceIfLowe implements Comands {

    @Override
    public ResponsePacket implementCommand(String[] args, LabWork labWork, Socket clientChannel, String login, String pw) {
        if (labWork == null) {
            return new ResponsePacket("Ошибка: Не передана лабораторная работа для сравнения", null);
        }
        Integer key;
        try {
            key = Integer.parseInt(args[0]);
        } catch (Exception e) {
            return new ResponsePacket("Ошибка: Ключ должен быть целым числом.", null);
        }

        Map<Integer, LabWork> labaMap = Server.colman.getLabWork();
        boolean isLower = false;
        boolean exists = false;

        synchronized (labaMap) {
            if (labaMap.containsKey(key)) {
                exists = true;
                LabWork oldLab = labaMap.get(key);
                if (oldLab != null && labWork.compareTo(oldLab) < 0) {
                    isLower = true;
                }
            }
        }

        if (!exists) {
            return new ResponsePacket("Объекта с данным ключом в коллекции не найдено", null);
        }
        if (!isLower) {
            return new ResponsePacket("Объект, заданный вами, был больше или равен текущему. Коллекция не изменилась.", null);
        }
        if (Server.dbman.update(key, labWork, login)) {
             labaMap.replace(key, labWork);
            return new ResponsePacket("Объект был меньше, чем заданный вами, и был заменен.", null);
        } else {
             return new ResponsePacket("Объект под ключом " + key + " не ваш, у вас нет прав его менять", null);
        }
    }

    @Override
    public String toString(){
        return "replace_if_lowe: Заменяет значение по ключу, если новое значение меньше старого.";
    }
}
