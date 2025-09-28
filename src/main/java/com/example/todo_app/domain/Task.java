package com.example.todo_app.domain;
import jakarta.persistence.*; import java.time.*;
@Entity
public class Task {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
  private Long id;
  @Column(nullable=false,length=120) private String title;
  @Lob private String description;
  private LocalDate dueDate;
  @Enumerated(EnumType.STRING) @Column(nullable=false) private Priority priority = Priority.MEDIUM;
  @Enumerated(EnumType.STRING) @Column(nullable=false) private Status status = Status.TODO;
  @Column(nullable=false) private LocalDateTime createdAt = LocalDateTime.now();
  @Column(nullable=false) private LocalDateTime updatedAt = LocalDateTime.now();
  @PreUpdate void touch(){ this.updatedAt = LocalDateTime.now(); }

  public Long getId(){return id;} public void setId(Long id){this.id=id;}
  public String getTitle(){return title;} public void setTitle(String t){this.title=t;}
  public String getDescription(){return description;} public void setDescription(String d){this.description=d;}
  public LocalDate getDueDate(){return dueDate;} public void setDueDate(LocalDate d){this.dueDate=d;}
  public Priority getPriority(){return priority;} public void setPriority(Priority p){this.priority=p;}
  public Status getStatus(){return status;} public void setStatus(Status s){this.status=s;}
  public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime c){this.createdAt=c;}
  public LocalDateTime getUpdatedAt(){return updatedAt;} public void setUpdatedAt(LocalDateTime u){this.updatedAt=u;}
}
