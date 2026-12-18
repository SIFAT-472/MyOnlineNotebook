package database;

import java.io.*;
import java.util.ArrayList;
import model.Task;

public class TaskStorage {

    private static final String FILE_PATH =
        System.getProperty("user.home")
        + File.separator + "MyOnlineNotebook"
        + File.separator + "tasks.dat";

    // SAVE TASKS
    public static void saveTasks(ArrayList<Task> tasks) {

        File file = new File(FILE_PATH);

        File folder = file.getParentFile();

        if (!folder.exists()) {
            folder.mkdirs();
        }

        try (ObjectOutputStream output =
             new ObjectOutputStream(
                 new FileOutputStream(file))) {

            output.writeObject(tasks);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // LOAD TASKS
    @SuppressWarnings("unchecked")
    public static ArrayList<Task> loadTasks() {

        File file = new File(FILE_PATH);

        if (!file.exists()) {
            return new ArrayList<Task>();
        }

        try (ObjectInputStream input =
             new ObjectInputStream(
                 new FileInputStream(file))) {

            return (ArrayList<Task>) input.readObject();

        } catch (IOException | ClassNotFoundException e) {

            e.printStackTrace();

            return new ArrayList<Task>();
        }
    }
}