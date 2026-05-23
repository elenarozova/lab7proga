package server.managers;

import data.LabWork;
import server.Server;

import java.util.Collections;
import java.util.Date;
import java.util.Map;
import java.util.TreeMap;

public class CollectionManager {
    private Map<Integer, LabWork> labWork;
    Date time;

    public CollectionManager() {
        labWork = Collections.synchronizedMap( new TreeMap<>());
        time = new Date();
    }

    public void insert(Integer id, LabWork lab) {
        if (lab == null) {
            Server.logger.error("Попытка добавить null по ключу {}", id);
            return;  // Или выбросить исключение
        }
        labWork.put(id, lab);
    }

    public Map<Integer, LabWork> getLabWork() {
    return labWork;
    }

    public Date getTime() {
    return time;
    }

    public Integer maxKey(){
        int maxKey = 0;
        synchronized (labWork) {
            for (LabWork lab : labWork.values()) {
                if (lab.getId() > maxKey) {
                    maxKey = lab.getId();
                }
            }
        }
        return maxKey;
    }

    public void clear(){
        labWork.clear();
    }

    public boolean contains(Integer key){
        return labWork.containsKey(key);
    }
    public void remove(Integer key){
        labWork.remove(key);
    }
    public int size(){
        return labWork.size();
    }

    public void setLabWork(TreeMap<Integer, LabWork> labWork) {
        this.labWork = Collections.synchronizedMap(labWork);
    }
}
