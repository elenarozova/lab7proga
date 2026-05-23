package server.comands;

import data.LabWork;
import data.ResponsePacket;
import server.Server;
import server.interfaces.Comands;

import java.net.Socket;
import java.util.Map;
import java.util.TreeMap;

public class Show implements Comands {

    @Override
    public ResponsePacket implementCommand(String[] args, LabWork labWork, Socket clientChannel, String login, String pw) {
        Map<Integer, LabWork> labWorkMap = Server.colman.getLabWork();
        Map<Integer, LabWork> snapshot;
        synchronized (labWorkMap) {
            if (labWorkMap.isEmpty()) {
                return new ResponsePacket("В коллекции нет объектов", null);
            }
            snapshot = new TreeMap<>(labWorkMap);
        }
        return new ResponsePacket("Объекты коллекции:", snapshot);
    }


    @Override
    public String toString(){
        return "show: Выводит все элементы коллекции";
    }

}
