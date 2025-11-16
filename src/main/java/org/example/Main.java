package org.example;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import org.example.Models.Task;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {

        Path file = Paths.get("tasks.json");
        Gson gson = new GsonBuilder().setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ").setPrettyPrinting().create();

        try {
            try {
                ensureFileExists(file);
            } catch (IOException e) {
                System.out.println("Failed to create tasks file: " + e.getMessage());
                return;
            }

            List<Task> tasks = loadTasks(file, gson);

            if (args.length < 1) {
                System.out.println("No command provided.");
                return;
            }

            switch (args[0]) {
                case "add":
                    if (args.length < 2) {
                        System.out.println("Description required for adding a task.");
                        return;
                    }
                    addTask(tasks, args[1]);
                    break;

                case "update":
                    if (args.length < 3) {
                        System.out.println("ID and new description required for updating a task.");
                        return;
                    }
                    updateTask(tasks, args[1], args[2]);
                    break;
                case "mark-as-done":

                    if (args.length < 2) {
                        System.out.println("ID required for marking a task as done.");
                        return;
                    }

                    updateTaskStatus(tasks, args[1], "done");

                    break;
                case "mark-in-progress":

                    if (args.length < 2) {
                        System.out.println("ID required for marking a task as in-progress.");
                        return;
                    }

                    updateTaskStatus(tasks, args[1], "in-progress");
                    break;
                case "delete":
                    if (args.length < 2) {
                        System.out.println("ID required for deleting a task.");
                        return;
                    }
                    deleteTask(tasks, args[1]);
                    break;
                case "list":
                    for (Task t : tasks) {
                        System.out.println(t.toString());
                    }
                    break;
                default:
                    printUsage();
                    break;
            }
            if (!saveTasks(file, gson, tasks)) {
                System.out.println("Failed to save tasks after operation.");
            }
        } catch (Exception e) {
            System.out.println("Error reading file: " + e.getMessage());
            return;
        }
    }

    static void printUsage() {
        System.out.println("Usage:");
        System.out.println("  add <description>");
        System.out.println("  update <id> <new description>");
        System.out.println("  mark-as-done <id>");
        System.out.println("  mark-in-progress <id>");
        System.out.println("  delete <id>");
        System.out.println("  list");
    }

    static void ensureFileExists(Path file) throws IOException {
        // ensure file exists
        if (Files.notExists(file)) {
            Files.createFile(file);
            Files.writeString(file, "[]");
        } else if (Files.size(file) == 0) {
            Files.writeString(file, "[]");
        }

    }

    static List<Task> loadTasks(Path file, Gson gson) {
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            Type listType = new TypeToken<List<Task>>() {
            }.getType();
            List<Task> tasks = gson.fromJson(reader, listType);
            return tasks == null ? new ArrayList<>() : tasks;
        } catch (JsonSyntaxException e) {
            System.out.println("Corrupt tasks.json, resetting to empty list: " + e.getMessage());
            try {
                Files.write(file, "[]".getBytes());
            } catch (IOException ex) {
                System.out.println("Failed to reset tasks file: " + ex.getMessage());
            }
            return new ArrayList<>();
        } catch (IOException e) {
            System.out.println("Error reading tasks file: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    static boolean saveTasks(Path file, Gson gson, List<Task> tasks) {
        try {
            Path dir = file.getParent() == null ? Paths.get(".") : file.getParent();
            Path tmp = Files.createTempFile(dir, "tasks", ".json");
            try (BufferedWriter writer = Files.newBufferedWriter(tmp)) {
                gson.toJson(tasks, writer);
            }
            // atomic replace when possible
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            return true;
        } catch (AtomicMoveNotSupportedException e) {
            // fallback to non-atomic move
            try {
                Path dir = file.getParent() == null ? Paths.get(".") : file.getParent();
                Path tmp = Files.createTempFile(dir, "tasks", ".json");
                try (BufferedWriter writer = Files.newBufferedWriter(tmp)) {
                    gson.toJson(tasks, writer);
                }
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
                return true;
            } catch (IOException ex) {
                System.out.println("Failed to save tasks: " + ex.getMessage());
                return false;
            }
        } catch (IOException e) {
            System.out.println("Failed to save tasks: " + e.getMessage());
            return false;
        }
    }

    public static void addTask(List<Task> tasks, String description) {

        Task newTask = new Task();

        Number maxId = 0;
        for (Task t : tasks) {
            if (t.getId().intValue() > maxId.intValue()) {
                maxId = t.getId();
            }
        }

        newTask.setId(maxId.intValue() + 1);
        newTask.setDescription(description);
        newTask.setCreatedAt(new java.util.Date());
        newTask.setUpdatedAt(new java.util.Date());
        newTask.setStatus("todo");
        tasks.add(newTask);
    }

    public static void updateTask(List<Task> tasks, String id, String newDescription) {

        Number updateId = id.isEmpty() ? 0 : Integer.parseInt(id);
        for (Task t : tasks) {
            if (t.getId().intValue() == updateId.intValue()) {
                t.setDescription(newDescription);
                t.setUpdatedAt(new java.util.Date());
            }
        }
    }

    public static void updateTaskStatus(List<Task> tasks, String id, String newStatus) {

        Number updateId = id.isEmpty() ? 0 : Integer.parseInt(id);
        for (Task t : tasks) {
            if (t.getId().intValue() == updateId.intValue()) {
                t.setStatus(newStatus);
                t.setUpdatedAt(new java.util.Date());
            }
        }
    }

    public static void deleteTask(List<Task> tasks, String id) {

        Number updateId = id.isEmpty() ? 0 : Integer.parseInt(id);
        tasks.removeIf(t -> t.getId().intValue() == updateId.intValue());
    }
}
