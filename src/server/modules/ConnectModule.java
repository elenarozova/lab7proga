package server.modules;

import data.CommandPacket;
import data.ResponsePacket;
import server.Server;
import server.managers.DatabaseManager;
import server.managers.SendingManager;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ConnectModule {
    private ServerSocket socket;
    private int port;
    private int soTimeout;
    ExecutorService READ = Executors.newCachedThreadPool();
    ExecutorService WRITE = Executors.newFixedThreadPool(10);
    public static DatabaseManager dbman = DatabaseManager.getInstance();

    public ConnectModule(int port, int soTimeout) {
        this.port = port;
        this.soTimeout = soTimeout;
    }

    public void start() {
        try {
            socket = new ServerSocket(port);
            socket.setSoTimeout(soTimeout);
            Server.logger.info("Сервер запущен на порту " + port);
        } catch (IOException e) {
            Server.logger.error("Не получилось открыть сервер");
        }
    }

    public void run() {
        try {
            start();
            while (true) {
                try {
                    Socket clientSocket = connectToClient();
                    READ.submit(
                            () -> {
                                try {
                                    CommandPacket command = Server.responseMan.get(clientSocket);

                                    new Thread(() -> {
                                        ResponsePacket response = Server.manPars.parseCommand(command, clientSocket);
                                        Server.logger.info("Сформирован ответ: " + response.getMessage());
                                        WRITE.submit(() -> {
                                            try {
                                                new SendingManager().send(clientSocket, response);
                                            } finally {
                                                closeSocket(clientSocket);
                                            }
                                        });
                                    }).start();

                                } catch (Exception e) {
                                    Server.logger.info("bebebe");
                                    closeSocket(clientSocket);
                                }
                            });
                } catch (Exception e) {
                    Server.logger.error("Проблемы с сервером");
                    break;
                }
            }
        } catch (Exception e) {
            Server.logger.error("Порт занят");
        }
    }

    private Socket connectToClient() {
        try {
            Server.logger.info("Ждём клиента");
            Socket clientSocket = socket.accept();
            Server.logger.info("Клиент подключен");
            return clientSocket;
        } catch (SocketTimeoutException exception) {
            Server.logger.warn("Время для подключения вышло");
        } catch (IOException exception) {
            Server.logger.warn("Клиент не подключён");
        }
        return null;
    }

    private void stop() {
        try {
            Server.logger.info("Сервер останавливается");
            if (socket == null) {
                socket.close();
                Server.logger.info("Сервер был остановлен");
            }
        } catch (IOException e) {
            Server.logger.warn("Не получилось остановить сервер");
        }
    }


    private void closeSocket(Socket s) {
        try {
            if (s != null) s.close();
        } catch (IOException ignored) {
        }
    }
}