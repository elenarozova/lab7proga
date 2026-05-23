package server.comands;

import data.LabWork;
import data.ResponsePacket;
import server.Server;
import server.interfaces.Comands;

import java.lang.reflect.Array;
import java.net.Socket;
import java.util.*;
import java.util.stream.Collectors;

public class RemoveGreater implements Comands {
    @Override
    public ResponsePacket implementCommand(String[] args, LabWork labWork, Socket clientChannel, String login, String pw) {
        if (labWork == null) {
            return new ResponsePacket("Ошибка: Не передана лабораторная работа для сравнения", null);
        }
        Map<Integer,LabWork> laba = Server.colman.getLabWork();
        List<Integer> keysToRemove;
        synchronized (laba) {
            keysToRemove = laba.entrySet().stream()
                    .filter(entry -> entry.getValue() != null && entry.getValue().compareTo(labWork) > 0)
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());
        }
        for (Integer i : keysToRemove) {
            if (Server.dbman.delete(i, login)) {
                Server.colman.getLabWork().remove(i);
            }

        }
        return new ResponsePacket("Были удалены все ваши элементы, больше заданного", null);
    }
    @Override
    public String toString(){return "remove_greater: Удаляет все элементы, которые больше заданного элемента";}

}
