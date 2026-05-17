package client.commands;

import client.interfaces.Comands;
import data.CommandPacket;

public class Help implements Comands {

    @Override
    public CommandPacket implementCommand(String[] args, String login, String pw) {
        return new CommandPacket("help", null, null,  login,  pw);
    }
}
