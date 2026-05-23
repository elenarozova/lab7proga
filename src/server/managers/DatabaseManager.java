package server.managers;

import data.Coordinates;
import data.Difficulty;
import data.LabWork;
import data.Person;
import server.Server;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;

public class DatabaseManager {
    private static DatabaseManager instance;
    private static Connection connection;

    private static String DB_HOST;
    private static String DB_PORT;
    private static String DB_NAME;
    private static String DB_USER;
    private static String DB_PASSWORD;

    public DatabaseManager() {
        try {
            loadConfigDB();
            connectDB();
            createTableDB();
        } catch (SQLException e) {
            Server.logger.error("База данных не инициализированна");
        } catch (RuntimeException e) {
            Server.logger.error("Ошибка инициализации БД {}", e.getMessage());
        }
    }

    private void loadConfigDB() {
        try {
            InputStream input = new FileInputStream("db.properties");

            Properties properties = new Properties();
            properties.load(input);

            DB_HOST = properties.getProperty("db.host", "localhost");
            DB_PORT = properties.getProperty("db.port", "5432");
            DB_NAME = properties.getProperty("db.name", "labwork");
            DB_USER = properties.getProperty("db.user", "postgres");
            DB_PASSWORD = properties.getProperty("db.password", "111516");

        } catch (IOException e) {
            Server.logger.error("Файл db.properties не найден, использую значения по умолчанию");
            DB_HOST = "localhost";
            DB_PORT = "5432";
            DB_NAME = "labwork";
            DB_USER = "postgres";
            DB_PASSWORD = "111516";
        }
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }
    private void connectDB() throws SQLException {
        String url = String.format("jdbc:postgresql://%s:%s/%s", DB_HOST, DB_PORT, DB_NAME);
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            Server.logger.error("Не подключил библиотеку");
        }


        try {
            connection = DriverManager.getConnection(url, DB_USER, DB_PASSWORD);
            Server.logger.info("Подключение к БД установллено");
        } catch (SQLException e) {
            if (e.getSQLState().equals("3D000")) {
                Server.logger.info("Базы данных не существует");
                createDB();
                Server.logger.info("Создаем базу данных");
                connection = DriverManager.getConnection(url, DB_USER, DB_PASSWORD);
                Server.logger.info("Подключение к БД установллено");

            } else {
                throw e;
            }
        }
    }
    private void createDB() throws SQLException {

        String url = String.format("jdbc:postgresql://%s:%s/", DB_HOST, DB_PORT);

        try {
            Connection conn = DriverManager.getConnection(url, DB_USER, DB_PASSWORD);
            Statement s = conn.createStatement();

            s.execute("CREATE DATABASE " + DB_NAME);
            Server.logger.info("База данных {} создана", DB_NAME);
        } catch (Exception e) {
            Server.logger.error("Произошла ошибка при создании БД");
        }
    };
    private void createTableDB() throws SQLException {
        String createUsersTable = """
                create table if not exists users (
                    id serial primary key,
                    login varchar(50) unique not null,
                    password varchar(300) not null,
                    salt varchar(64) not null,
                    date_created timestamp default current_timestamp
                );
                """;

        Statement s = connection.createStatement();
        s.execute(createUsersTable);

        Server.logger.info("Таблица users создана");


        String creatLabWorkTable = """
                create table if not exists LabWork (
                    keys int unique not null,
                    id serial primary key,
                    name text not null,
                    x float check (x <= 254),
                    y bigint check (y > -991),
                    creationDate timestamp not null default current_timestamp,
                    minimalPoint double precision check (minimalPoint > 0),
                    difficulty text not null,
                    namePerson text not null,
                    height double precision check (height > 0),
                    weight double precision check (weight > 0),
                    passportID varchar(26) not null,
                    author varchar(50) not null
                );
                """;
        s.execute(creatLabWorkTable);
        Server.logger.info("Таблица labWork была создана");

    };

    public synchronized Integer add(int keys,LabWork lab, String author){
        checkConnection();
        checkAndCreateTables();
        try{
            String addLabwork = """
                    insert into LabWork (name,x,y, minimalPoint, difficulty, namePerson, height, weight,passportID,author,keys)
                    values (?,?,?,?,?,?,?,?,?,?,?)
                    returning keys;
                    """;
            PreparedStatement ps = connection.prepareStatement(addLabwork);

            ps.setString(1, lab.getName());
            ps.setFloat(2, lab.getCoordinates().getX());
            ps.setLong(3, lab.getCoordinates().getY());
            ps.setDouble(4, lab.getMinimalPoint());
            ps.setString(5,lab.getDifficulty().toString());
            ps.setString(6, lab.getAuthor().getName());
            ps.setDouble(7, lab.getAuthor().getHeight());
            ps.setDouble(8, lab.getAuthor().getWeight());
            ps.setString(9,lab.getAuthor().getPassportID());
            ps.setString(10, author);
            ps.setInt(11, keys);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Integer id = rs.getInt("keys");
                Server.logger.info("Элемент с ID {} успешно добавлен в БД ", id);
                return id;
            }
            return null;

        } catch (SQLException e) {
            Server.logger.error("Ошибка при sql запросе: {}", e.getMessage());
            return null;

        }

    }


    public synchronized boolean update(int keys, LabWork lab, String author){
        checkConnection();
        checkAndCreateTables();
        String updateLabWork = """
                update LabWork set
                name=?,
                x=?,
                y=?,
                minimalPoint=?,
                difficulty=?,
                namePerson=?,
                height=?,
                weight=?,
                passportID=?
                where author=? and keys=? ;
                """;
        try{
            PreparedStatement ps = connection.prepareStatement(updateLabWork);

            ps.setString(1, lab.getName());
            ps.setFloat(2, lab.getCoordinates().getX());
            ps.setLong(3, lab.getCoordinates().getY());
            ps.setDouble(4, lab.getMinimalPoint());
            ps.setString(5,lab.getDifficulty().toString());
            ps.setString(6, lab.getAuthor().getName());
            ps.setDouble(7, lab.getAuthor().getHeight());
            ps.setDouble(8, lab.getAuthor().getWeight());
            ps.setString(9,lab.getAuthor().getPassportID());
            ps.setString(10, author);
            ps.setInt(11, keys);
            int rows = ps.executeUpdate();

            if (rows > 0) {
                Server.logger.info("Лабораторная {} обновлёна ", keys);
                return true;
            } else {
                Server.logger.debug("Лабораторная {} не найдена ", keys);
                return false;
            }

        } catch (SQLException e) {
            Server.logger.error("Ошибка при sql запросе: {}", e.getMessage());
            return false;
        }

    }

    public synchronized boolean delete(int keys, String author){
        checkConnection();
        checkAndCreateTables();
        String deleteLabWork = """
                delete from LabWork where keys=? and author = ?;
                """;
        try {
            PreparedStatement ps = connection.prepareStatement(deleteLabWork);
            ps.setInt(1,keys);
            ps.setString(2, author);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                Server.logger.info("Лабораторная {} удалён из БД", keys);
                return true;
            } else {
                Server.logger.info("Лабораторная {} не найден в БД", keys);
                return false;
            }
        } catch (SQLException e) {
            Server.logger.error("Ошибка удаления: {}",e.getMessage());
            return false;
        }
    }
    public synchronized void clearDB(String author){
        checkConnection();
        checkAndCreateTables();
        String clearLabWork = "delete from LabWork where author=?;";
        try{
            PreparedStatement ps = connection.prepareStatement(clearLabWork);
            ps.setString(1,author);
            int rows = ps.executeUpdate();
            Server.logger.info("Удалено {} лабораторных", rows);
        } catch (SQLException e) {
            Server.logger.error("Ошибка очищения коллекции");
        }
    }

    public LabWork getLDB(int keys, String author){
        checkConnection();
        checkAndCreateTables();
        String getLabWork = """
                select * from LabWork where keys=? and author=?;
                """;
        try {
            PreparedStatement ps = connection.prepareStatement(getLabWork);
            ps.setInt(1,keys);
            ps.setString(2, author);
            ResultSet rs = ps.executeQuery();

            if (rs.next()){
                LabWork lab = new LabWork.Builder(true)
                        .idS(rs.getInt("id"))
                        .nameS(rs.getString("name"))
                        .coordinatesS(new Coordinates(rs.getFloat("x"),rs.getLong("y")))
                        .creationDateS(rs.getTimestamp("creationDate").toLocalDateTime().toLocalDate())
                        .minimalPointS(rs.getDouble("minimalPoint"))
                        .difficultS(Difficulty.valueOf(rs.getString("difficulty")))
                        .authorS(new Person(rs.getString("namePerson"), rs.getDouble("height"), rs.getDouble("weight"), rs.getString("passportID")))
                        .loginS(rs.getString("author"))
                        .doLab();
                Server.logger.info("Лабораторная {} получена", keys);
                return lab;
            } else {
                Server.logger.error("Лабораторная {} не найдена", keys);
                return null;
            }


        } catch (SQLException e) {
            Server.logger.error("Ошибка чтения лабороторной из бд ");
            return null;
        }
    }

    public TreeMap<Integer, LabWork> getDB(){
        if (connection==null){
            Server.logger.error("База данных не подключена");
            return new TreeMap<Integer, LabWork>();
        }

        String getLabWork = """
                select * from LabWork order by keys;
                """;
        TreeMap<Integer, LabWork> labWorkMap = new TreeMap<>();
        try {
            PreparedStatement ps = connection.prepareStatement(getLabWork);
            ResultSet rs = ps.executeQuery();

            while (rs.next()){
                LabWork lab = new LabWork.Builder(true)
                        .idS(rs.getInt("id"))
                        .nameS(rs.getString("name"))
                        .coordinatesS(new Coordinates(rs.getFloat("x"),rs.getLong("y")))
                        .creationDateS(rs.getTimestamp("creationDate").toLocalDateTime().toLocalDate())
                        .minimalPointS(rs.getDouble("minimalPoint"))
                        .difficultS(Difficulty.valueOf(rs.getString("difficulty")))
                        .authorS(new Person(rs.getString("namePerson"), rs.getDouble("height"), rs.getDouble("weight"), rs.getString("passportID")))
                        .loginS(rs.getString("author"))
                        .doLab();
                labWorkMap.put(rs.getInt("keys"),lab);
            }

        } catch (SQLException e) {
            Server.logger.error("Ошибка чтения лабороторной из бд ");
        }
        return labWorkMap;
    }


    private void checkConnection(){
        if (connection==null){
            Server.logger.error("База данных не подключена");
            repeatConnect();
        }
    }
    public synchronized boolean repeatConnect() {
        try {
            if (connection == null || connection.isClosed()) {
                connectDB();
                checkAndCreateTables();
                return true;
            }
            if (!connection.isValid(3)) {
                Server.logger.debug("Соединение невалидно, переподключаюсь...");
                connectDB();
                checkAndCreateTables();
                return true;
            }
            return true;
        } catch (SQLException e) {
            Server.logger.error("Не удалось проверить/восстановить соединение: {}", e.getMessage());
            try {
                connectDB();
                checkAndCreateTables();
                return true;
            } catch (SQLException ex) {
                Server.logger.error("БД недоступна после попытки переподключения");
                return false;
            }
        }
    }
    public Connection getConnection() {
        if (!repeatConnect()) {
            Server.logger.debug("БД недоступна Подключение getConnection");
            return null;
        }
        return connection;
    }

    public synchronized boolean checkUserPassword(String login, String password) {
        if (!repeatConnect()) {
            Server.logger.error("БД недоступна. Проверка пароля пропущена.");
            return false;
        }

        try {
            String getSalt = "SELECT salt FROM users WHERE login = ?";

            PreparedStatement saltStmt = connection.prepareStatement(getSalt);
            saltStmt.setString(1, login);

            ResultSet saltRs = saltStmt.executeQuery();

            if (!saltRs.next()) {
                return false;
            }

            String salt = saltRs.getString("salt");

            String inputHash = PasswdManager.doSecret(password, salt);

            String checkPassword = "select 1 from users where login = ? and password = ?";
            PreparedStatement pstmt = connection.prepareStatement(checkPassword);

            pstmt.setString(1, login);
            pstmt.setString(2, inputHash);

            ResultSet rs = pstmt.executeQuery();

            return rs.next();

        } catch (SQLException e) {
            String sqlState = e.getSQLState();
            if (sqlState != null && sqlState.startsWith("08")) {
                Server.logger.debug("Соединение с БД потеряно");
                repeatConnect();
            } else {
                Server.logger.error("Ошибка проверки пароля [{}]: {}", sqlState, e.getMessage());
            }
            return false;
        }
    }
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                Server.logger.info("Соединение с БД закрыто");
            }
        } catch (SQLException e) {
            Server.logger.info("Ошибка закрытия БД: {}", e.getMessage());
        }
    }

    public synchronized boolean checkAndCreateTables() {

        if (connection == null) {
            Server.logger.error("connection == null");
            return false;
        }

        try {
            try (Statement stmt = connection.createStatement()) {
                stmt.executeQuery("SELECT 1 FROM labwork LIMIT 1");
                stmt.executeQuery("select 1 from users limit 1");
                return true;
            }
        } catch (SQLException e) {

            if ("42P01".equals(e.getSQLState())) {
                try {
                    createTableDB();
                    restoreDataFromCollection();
                    Server.logger.info("Таблицы созданы");
                    return true;
                } catch (SQLException ex) {
                    Server.logger.error("Ошибка создания: {}", ex.getMessage());
                    ex.printStackTrace();
                    return false;
                }
            } else {
                Server.logger.error( e.getSQLState());
                return false;
            }
        }
    }
    private synchronized void restoreDataFromCollection() {
        Map<Integer, LabWork> collection = Server.colman.getLabWork();

        if (collection.isEmpty()) {
            Server.logger.info("Коллекция пуста, нечего восстанавливать");
            return;
        }

        Server.logger.info("Восстановление {} объектов из коллекции в БД", collection.size());

        int restoredCount = 0;
        for (Map.Entry<Integer, LabWork> entry : collection.entrySet()) {
            Integer key = entry.getKey();
            LabWork lab = entry.getValue();

            if (lab == null) {
                Server.logger.warn("Null объект с ключом {}, пропускаю", key);
                continue;
            }

            String author = lab.getLogin() != null ? lab.getLogin() : "unknown";

            try {
                String insertSql = """
                insert into LabWork (keys, name, x, y, minimalPoint, difficulty, 
                                    namePerson, height, weight, passportID, author)
                values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

                PreparedStatement ps = connection.prepareStatement(insertSql);
                ps.setInt(1, key);
                ps.setString(2, lab.getName());
                ps.setFloat(3, lab.getCoordinates().getX());
                ps.setLong(4, lab.getCoordinates().getY());
                ps.setDouble(5, lab.getMinimalPoint());
                ps.setString(6,lab.getDifficulty().toString());
                ps.setString(7, lab.getAuthor().getName());
                ps.setDouble(8, lab.getAuthor().getHeight());
                ps.setDouble(9, lab.getAuthor().getWeight());
                ps.setString(10, lab.getAuthor().getPassportID());
                ps.setString(11, author);

                ps.executeUpdate();
                restoredCount++;

            } catch (SQLException e) {
                Server.logger.error("Ошибка восстановления ключа {}: {}", key, e.getMessage());
            }
        }

        Server.logger.info("Восстановлено {} объектов в БД", restoredCount);
    }

}
