import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.example.Main;
import org.example.Models.Task;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TestMain {

    private List<Task> tasks;

    @BeforeEach
    void setUp() {
        tasks = new ArrayList<>();
    }

    @Test
    void testAddTask() {
        Main.addTask(tasks, "Test Task");
        assertEquals(1, tasks.size());
        assertEquals("Test Task", tasks.get(0).getDescription());
        assertEquals("todo", tasks.get(0).getStatus());
    }

    @Test
    void testAddMultipleTasks() {
        Main.addTask(tasks, "Task 1");
        Main.addTask(tasks, "Task 2");
        Main.addTask(tasks, "Task 3");
        assertEquals(3, tasks.size());
        assertEquals(1, tasks.get(0).getId().intValue());
        assertEquals(2, tasks.get(1).getId().intValue());
        assertEquals(3, tasks.get(2).getId().intValue());
    }

    @Test
    void testUpdateTask() {
        Main.addTask(tasks, "Original");
        int id = tasks.get(0).getId().intValue();
        Main.updateTask(tasks, String.valueOf(id), "Updated Task");
        assertEquals(1, tasks.size());
        assertEquals("Updated Task", tasks.get(0).getDescription());
        assertEquals("todo", tasks.get(0).getStatus());
    }

    @Test
    void testUpdateNonexistentTask() {
        Main.addTask(tasks, "Original");
        Main.updateTask(tasks, "999", "Updated");
        assertEquals(1, tasks.size());
        assertEquals("Original", tasks.get(0).getDescription());
    }

    @Test
    void testDeleteTask() {
        Main.addTask(tasks, "Original");
        int id = tasks.get(0).getId().intValue();
        Main.deleteTask(tasks, String.valueOf(id));
        assertEquals(0, tasks.size());
    }

    @Test
    void testDeleteNonexistentTask() {
        Main.addTask(tasks, "Task");
        Main.deleteTask(tasks, "999");
        assertEquals(1, tasks.size());
    }

    @Test
    void testUpdateTaskStatus() {
        Main.addTask(tasks, "Original");
        int id = tasks.get(0).getId().intValue();
        Main.updateTaskStatus(tasks, String.valueOf(id), "done");
        assertEquals(1, tasks.size());
        assertEquals("done", tasks.get(0).getStatus());
    }

    @Test
    void testUpdateTaskStatusMultiple() {
        Main.addTask(tasks, "Task 1");
        Main.addTask(tasks, "Task 2");
        int id1 = tasks.get(0).getId().intValue();
        Main.updateTaskStatus(tasks, String.valueOf(id1), "in-progress");
        assertEquals("in-progress", tasks.get(0).getStatus());
        assertEquals("todo", tasks.get(1).getStatus());
    }

    @Test
    void testTaskIdUniqueness() {
        Main.addTask(tasks, "Task 1");
        Main.deleteTask(tasks, "1");
        Main.addTask(tasks, "Task 2");
        assertEquals(1, tasks.get(0).getId().intValue());
    }
}