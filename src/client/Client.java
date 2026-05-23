package client;

import client.managers.*;
import data.CommandPacket;
import data.LabWork;
import data.ResponsePacket;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;

public class Client {
    public static InputOutputManage inout = new InputOutputManage();
    public static ParserManager parser = new ParserManager();
    public static CommandManager coMan = new CommandManager();
    public static ConnectManager connectManager;

    private static String host = "127.0.0.1" ;
    private static int port = 8888;
    private static String lgn = null;
    private static String pw = null;


    private static void initializeConnectionAddress(String[] hostAndPortArgs) {
        if (hostAndPortArgs.length ==0) {
            Client.inout.write("Не были введены порт и хост");
        } else if (hostAndPortArgs.length == 1) {
            try {
                port = Integer.parseInt(hostAndPortArgs[0]);
            } catch (NumberFormatException e) {
                host = hostAndPortArgs[0];
            }
        } else {
            try {
                port = Integer.parseInt(hostAndPortArgs[0]);
                host = hostAndPortArgs[1];
            } catch (NumberFormatException e) {
                try{
                    port = Integer.parseInt(hostAndPortArgs[1]);
                    host = hostAndPortArgs[0];
                } catch (NumberFormatException ex) {
                    Client.inout.write("Неправильно были введены порт и хост, выбрано стандартное значение - " + port + ", "+ host);
                }

            }
        }
        Client.inout.write("Bыбрано значение - " + port + ", "+ host);

    }

    public static void main(String[] args) {
        initializeConnectionAddress(args);
        connectManager = new ConnectManager(host,port);
        while (lgn == null){
            entryAccount();
        }

        while (true){
            inout.write("Введите команду:");
            String line = inout.read().trim();
            CommandPacket commandPacket= parser.parse(line, lgn, pw);
            run(commandPacket);

        }
    }

    public static void run(CommandPacket commandPacket){
        if (commandPacket != null ) {
            try {
                ResponsePacket responsePacket = connectManager.sendCommand(commandPacket);
                if (responsePacket.getMessage() != null ) {
                    if (responsePacket.getData()!=null) {
                        if (responsePacket.getData().equals(9000)) {
                            Client.inout.write("Хотите ли вы перезайти в аккаунт или заново зарегистрироваться? Yes/No");
                            String ans = CheckValues.checkValuesNull("ответ").toLowerCase();
                            if (ans.equals("yes")) {
                                entryAccount();
                                return;

                            }
                        }
                    }
                    if (commandPacket.getType().equals("show") || commandPacket.getType().equals("filter_less_than_minimal_point")){
                        if (responsePacket.getData()!=null) {
                            Map<Integer, LabWork> labWorkMap = (Map<Integer, LabWork>) responsePacket.getData();

                            for (Integer i : labWorkMap.keySet()) {
                                LabWork lab = labWorkMap.get(i);
                                if (i != null && lab!=null) {
                                    Client.inout.write(i + ": " + labWorkMap.get(i).toString());
                                }
                            }
                        }

                    } else {
                        if (responsePacket.getMessage()!=null){
                            Client.inout.write(responsePacket.getMessage());
                        }
                        if (responsePacket.getData()!=null ){
                            Client.inout.write(responsePacket.getData().toString());
                        }
                    }
                }
            } catch (NullPointerException e ){
                Client.inout.write("Вы не были подключены к серверу.");
            }
        } else {inout.write("Такой команды не существует");}
    }
    private static void entryAccount(){
        while (true){
            inout.write("Пожалуйста, зарегистрируйтесь или войдите в аккаунт");
            inout.write("Введите r, если хотите зарегистрироваться, и l, если хотите войти в аккаунт ");
            String operation = CheckValues.checkValuesNull("операции");
            if (operation.equals("r")) {
                boolean flag = registrat();
                if (flag){
                    break;
                }
            } else if (operation.equals("l")) {
                boolean flag = logIn();
                if (flag){
                    break;
                }
            }
        }

    }

    private static boolean logIn(){
        String logn;
        while (true){
            inout.write("Длина логина должна быть 4 или более");
            String testlogn = CheckValues.checkValuesNull("логина");
            if (testlogn.length()>=4) {
                logn=testlogn;
                break;
            }
        }
        String passw;
        while (true){
            inout.write("Длина пароля должна быть 6 или более");
            String testp = CheckValues.checkValuesNull("пароля");
            if (testp.length()>=6) {
                passw=testp;
                break;
            }
        }
        CommandPacket comPac = new CommandPacket("login", null,null,logn,passw);
        ResponsePacket responsePacket = connectManager.sendCommand(comPac);
        if (responsePacket.getData()!=null){
            Client.lgn = logn;
            Client.pw = passw;
            inout.write("Вы вошли в аккаунт");
            return true;
        }
        inout.write(responsePacket.getMessage());
        return false;
    }
    private static boolean registrat(){
        String logn;
        while (true){
            inout.write("Длина логина должна быть больше 4");
            String testlogn = CheckValues.checkValuesNull("логина");
            if (testlogn.length()>4) {
                logn=testlogn;
                break;
            }
        }
        String passw;
        while (true){
            inout.write("Длина пароля должна быть 6 или более");
            String testp = CheckValues.checkValuesNull("пароля");
            if (testp.length()>=6) {
                passw=testp;
                break;
            }
        }

        CommandPacket comPac = new CommandPacket("registration", null,null,logn,passw);
        ResponsePacket responsePacket = connectManager.sendCommand(comPac);
        if (responsePacket.getData()!=null){
            Client.lgn=logn;
            Client.pw = passw;
            inout.write("Вы вошли в аккаунт");
            return true;
        }
        inout.write(responsePacket.getMessage());
        return false;
    }

}

