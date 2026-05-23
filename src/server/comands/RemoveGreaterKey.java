package server.comands;

import data.LabWork;
import data.ResponsePacket;
import server.Server;
import server.interfaces.Comands;

import java.net.Socket;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class RemoveGreaterKey implements Comands {
    @Override
    public ResponsePacket implementCommand(String[] args, LabWork labWork, Socket clientChannel, String login, String pw) {
        Integer key;
        try {
            key = Integer.parseInt(args[0]);
        } catch (Exception e) {
            return new ResponsePacket("Ошибка: Ключ должен быть целым числом.", null);
        }
        Map<Integer, LabWork> laba = Server.colman.getLabWork();
        List<Integer> keysToRemove;

        synchronized (laba) {
            keysToRemove = laba.keySet().stream()
                    .filter(i -> i >= key)
                    .collect(Collectors.toList());
        }
        for (Integer i : keysToRemove) {
            if (Server.dbman.delete(i, login)) {
                laba.remove(i);
            }
        }
        return new ResponsePacket("Были удалены все ваши элементы c ключом, превышающий данный", null);
    }

    @Override
    public String toString(){
        return "remove_greater_key: Удаляет все элементы после данного";
    }
}
