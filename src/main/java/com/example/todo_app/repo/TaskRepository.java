// src/main/java/com/example/todo_app/repo/TaskRepository.java
package com.example.todo_app.repo;

import com.example.todo_app.domain.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {

  // 検索なし（ページングのみ）
  Page<Task> findAll(Pageable pageable);

  // タイトル or 説明を部分一致（大文字小文字無視）＋ページング
  Page<Task> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
      String titlePart, String descPart, Pageable pageable
  );
}
