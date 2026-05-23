package server.comands;

import data.LabWork;
import data.Person;
import data.ResponsePacket;
import server.Server;

import java.net.Socket;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class PrintUniqueAuthor implements server.interfaces.Comands {
    @Override
    public ResponsePacket implementCommand(String[] args, LabWork labWork, Socket clientChannel, String login, String pw) {
        Map<Integer, LabWork> laba = Server.colman.getLabWork();
        List<Person> uniqueAuthor=null;
        synchronized (laba) {
            if (laba.size() > 0) {
                uniqueAuthor = laba.values().stream()
                        .map(LabWork::getAuthor)
                        .distinct()
                        .toList();
            }
            if (uniqueAuthor!=null){
                return new ResponsePacket("Уникальные значения author: ", uniqueAuthor);
            }
        }
        return new ResponsePacket("Коллекция пуста", null);
    }


    @Override
    public String toString(){
        return "print_unique_author: Выводит всех авторов лабораторных работ.";
    }
}
