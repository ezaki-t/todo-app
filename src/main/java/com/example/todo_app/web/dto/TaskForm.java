package com.example.todo_app.web.dto;

import com.example.todo_app.domain.Priority;
import com.example.todo_app.domain.Status;
import com.example.todo_app.domain.Task;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public class TaskForm {
  private Long id;

  @NotBlank(message = "{task.title.notBlank}")
  @Size(max = 120, message = "{task.title.size}")
  private String title;

  @Size(max = 2000, message = "{task.description.size}")
  private String description;

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
  @FutureOrPresent(message = "{task.dueDate.futureOrPresent}")
  private LocalDate dueDate;

  @NotNull(message = "{task.priority.notNull}")
  private Priority priority = Priority.MEDIUM;

  @NotNull(message = "{task.status.notNull}")
  private Status status = Status.TODO;

  // --- mapping ---
  public static TaskForm fromEntity(Task t) {
    TaskForm f = new TaskForm();
    f.setId(t.getId());
    f.setTitle(t.getTitle());
    f.setDescription(t.getDescription());
    f.setDueDate(t.getDueDate());
    f.setPriority(t.getPriority());
    f.setStatus(t.getStatus());
    return f;
  }

  public Task toEntity() {
    Task t = new Task();
    t.setId(this.id);
    t.setTitle(this.title);
    t.setDescription(this.description);
    t.setDueDate(this.dueDate);
    t.setPriority(this.priority);
    t.setStatus(this.status);
    return t;
  }

  // --- getters / setters ---
  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public String getDescription() { return description; }
  public void setDescription(String description) { this.description = description; }
  public LocalDate getDueDate() { return dueDate; }
  public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
  public Priority getPriority() { return priority; }
  public void setPriority(Priority priority) { this.priority = priority; }
  public Status getStatus() { return status; }
  public void setStatus(Status status) { this.status = status; }
}
