package server.interfaces;

import data.LabWork;
import data.ResponsePacket;
import server.Server;

import java.net.Socket;
import java.nio.channels.SocketChannel;
import java.sql.Connection;

public interface Comands {
    ResponsePacket implementCommand(String[] args, LabWork labWork, Socket clientChannel, String login, String pw);

}
