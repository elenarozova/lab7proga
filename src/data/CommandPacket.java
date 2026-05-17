package data;

import java.io.Serializable;

public class CommandPacket  implements Serializable {
    private String type;
    private String[] args;
    private LabWork labWork;
    private String log;
    private String password;
    public CommandPacket(String type, String[] args, LabWork labWork, String log, String password){
        this.args = args;
        this.labWork = labWork;
        this.type = type;
        this.log = log;
        this.password = password;
    }

    public String getType(){return type;}

    public String[] getArgs() {
        return args;
    }

    public LabWork getLabWork() {
        return labWork;
    }

    public String getPassword() {
        return password;
    }

    public String getLog() {
        return log;
    }
}
