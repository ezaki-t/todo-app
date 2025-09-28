package com.example.todo_app.service;

import com.example.todo_app.domain.Task;
import com.example.todo_app.repo.TaskRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class TaskService {
  private final TaskRepository repo;
  public TaskService(TaskRepository r){ this.repo = r; }

  public Page<Task> findPage(Pageable pageable){
    return repo.findAll(pageable);
  }

  public Page<Task> searchPage(String q, Pageable pageable){
    if(q == null || q.isBlank()){
      return repo.findAll(pageable);
    }
    return repo.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(q, q, pageable);
  }

  public Optional<Task> findById(Long id){ return repo.findById(id); }
  public Task save(Task t){ return repo.save(t); }
  public void delete(Long id){ repo.deleteById(id); }
}
