package server;

import data.LabWork;
import server.managers.*;
import server.managers.ResponseManager;
import server.modules.ConnectModule;

import java.util.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Server {
    public static ParserManagerServer manPars = new ParserManagerServer();
    public static Logger logger = LoggerFactory.getLogger(Server.class);
    private static int port = 8888;
    private static ConnectModule conMud;
    public static ResponseManager responseMan = new ResponseManager();
    public static CollectionManager colman = new CollectionManager();
    public static DatabaseManager dbman = new DatabaseManager();

    private static String filename = "file.xml";
    private static String filenameCSV = "file.csv";

    public static void main(String[] args) {

        TreeMap<Integer, LabWork> labWorkMap = dbman.getDB();
        colman.setLabWork(labWorkMap);

        if (args.length!=0){
            int portTest = Integer.parseInt(args[0]);
            Server.port = portTest;
                
        }
        conMud = new ConnectModule(port, 10000*60);
        inputOutputServer();;
        conMud.run();
    }

    public static String getFilename() {
        return filename;
    }

    public static void inputOutputServer() {
        new Thread(() -> {
            Scanner scanner = new Scanner(System.in);
            try {
                while (true) {
                    String input = scanner.nextLine().trim();

                    if (input.equalsIgnoreCase("exit")) {
                        Server.logger.info("Отключение сервера");
                        System.exit(0);
                    } else if (input.equalsIgnoreCase("help")) {
                        Server.logger.info("help - справка");
                        Server.logger.info("exit - завершить работу сервера");
                        Server.logger.info("save - сохранить коллекцию");
                        Server.logger.info("saveCSV - сохранить коллекцию в CSV");
                    }
                }
            } catch (NoSuchElementException e) {
                System.exit(0);
            }
        }).start();
    }

}
