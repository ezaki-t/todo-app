package com.example.todo_app.dev;

import com.example.todo_app.domain.Priority;
import com.example.todo_app.domain.Status;
import com.example.todo_app.domain.Task;
import com.example.todo_app.repo.TaskRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@RestController
@RequestMapping("/dev")
@Profile("dev")
public class DevDataController {

  private final TaskRepository repo;
  private final Random rnd = new Random();

  public DevDataController(TaskRepository repo) { this.repo = repo; }

  @PostMapping("/clear")
  public String clear() {
    repo.deleteAll();
    return "cleared";
  }

  @PostMapping("/seed")
  public String seed(@RequestParam(defaultValue = "50") int count,
                     @RequestParam(defaultValue = "false") boolean futureOnly) {
    List<Task> batch = new ArrayList<>(count);
    for (int i = 1; i <= count; i++) {
      Task t = new Task();
      String title = ("Adhoc Seed %03d".formatted(i));
      if (title.length() > 120) title = title.substring(0, 120);
      t.setTitle(title);
      t.setDescription("Dev seed via API");

      LocalDate due = futureOnly
          ? (rnd.nextBoolean() ? LocalDate.now() : LocalDate.now().plusDays(rnd.nextInt(20) + 1))
          : (switch (rnd.nextInt(4)) {
              case 0 -> null;
              case 1 -> LocalDate.now().minusDays(rnd.nextInt(5) + 1);
              case 2 -> LocalDate.now();
              default -> LocalDate.now().plusDays(rnd.nextInt(20) + 1);
            });
      t.setDueDate(due);

      t.setPriority(Priority.values()[rnd.nextInt(Priority.values().length)]);
      t.setStatus(Status.values()[rnd.nextInt(Status.values().length)]);
      batch.add(t);
    }
    repo.saveAll(batch);
    return "seeded: " + count;
  }
}
