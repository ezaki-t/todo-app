package com.example.todo_app.dev;

import com.example.todo_app.domain.Priority;
import com.example.todo_app.domain.Status;
import com.example.todo_app.domain.Task;
import com.example.todo_app.repo.TaskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
@Profile("dev")
public class DevDataLoader implements CommandLineRunner {

  private static final Logger log = LoggerFactory.getLogger(DevDataLoader.class);

  private final TaskRepository repo;

  private final boolean enabled;
  private final boolean overwrite;
  private final int count;
  private final boolean futureOnly;

  private final Random rnd = new Random(20250928); // 再現性のため固定

  public DevDataLoader(
      TaskRepository repo,
      @Value("${seed.enabled:true}") boolean enabled,
      @Value("${seed.overwrite:false}") boolean overwrite,
      @Value("${seed.count:120}") int count,
      @Value("${seed.futureOnly:false}") boolean futureOnly
  ) {
    this.repo = repo;
    this.enabled = enabled;
    this.overwrite = overwrite;
    this.count = count;
    this.futureOnly = futureOnly;
  }

  @Override
  @Transactional
  public void run(String... args) {
    if (!enabled) {
      log.info("DevDataLoader: disabled by property.");
      return;
    }

    long existing = repo.count();
    if (existing > 0 && !overwrite) {
      log.info("DevDataLoader: {} records already exist. Skipping seed (overwrite=false).", existing);
      return;
    }

    try {
      if (overwrite && existing > 0) {
        repo.deleteAll();
        log.info("DevDataLoader: cleared existing {} records.", existing);
      }

      List<Task> batch = new ArrayList<>(count);
      for (int i = 1; i <= count; i++) {
        Task t = new Task();

        // 件名（最大120文字想定）
        String title = ("Task %03d - サンプルデータ".formatted(i));
        if (title.length() > 120) title = title.substring(0, 120);
        t.setTitle(title);

        // 説明（最大2000文字想定）
        String desc = "説明: 自動投入データです #" + i + " / dev seed";
        if (desc.length() > 2000) desc = desc.substring(0, 2000);
        t.setDescription(desc);

        // dueDate：未設定/今日/過去/未来を散らす（futureOnly=true の場合は今日以降のみ）
        LocalDate due = randomDueDate(futureOnly);
        t.setDueDate(due);

        // priority / status
        t.setPriority(randomPriority());
        t.setStatus(randomStatus());

        batch.add(t);
      }

      repo.saveAll(batch);
      log.info("DevDataLoader: seeded {} tasks (futureOnly={}, overwrite={})", count, futureOnly, overwrite);

    } catch (Exception e) {
      log.error("DevDataLoader: seeding failed", e);
    }
  }

  private Priority randomPriority() {
    Priority[] ps = Priority.values();
    return ps[rnd.nextInt(ps.length)];
  }

  private Status randomStatus() {
    Status[] ss = Status.values();
    return ss[rnd.nextInt(ss.length)];
  }

  /**
   * 25%: 未設定(null), 25%: 過去(-5〜-1), 25%: 今日, 25%: 未来(+1〜+20)
   * futureOnly=true の場合は 今日(50%) / 未来(+1〜+20, 50%)
   */
  private LocalDate randomDueDate(boolean futureOnly) {
    if (futureOnly) {
      return rnd.nextBoolean() ? LocalDate.now() : LocalDate.now().plusDays(rnd.nextInt(20) + 1);
    }
    int bucket = rnd.nextInt(4); // 0..3
    return switch (bucket) {
      case 0 -> null; // 未設定
      case 1 -> LocalDate.now().minusDays(rnd.nextInt(5) + 1);
      case 2 -> LocalDate.now();
      default -> LocalDate.now().plusDays(rnd.nextInt(20) + 1);
    };
  }
}
