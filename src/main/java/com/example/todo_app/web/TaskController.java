package com.example.todo_app.web;

import com.example.todo_app.domain.Priority;
import com.example.todo_app.domain.Status;
import com.example.todo_app.domain.Task;
import com.example.todo_app.service.TaskService;
import com.example.todo_app.web.dto.TaskForm;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;
    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // 一覧 + 検索 + ページング + ソート
    @GetMapping   // ← ここはパス無し（クラスの /tasks と合成されて /tasks になる）
    public String list(
            @RequestParam(name = "q",    required = false) String q,
            @RequestParam(name = "page", defaultValue = "0")  int page,
            @RequestParam(name = "size", defaultValue = "20") int size,
            @RequestParam(name = "sort", defaultValue = "id") String sort,  // 例: id,title,dueDate,priority,status
            @RequestParam(name = "dir",  defaultValue = "asc") String dir,  // asc / desc
            Model model
    ) {
        Sort.Direction direction = "desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort));

        Page<Task> taskPage = taskService.searchPage(q, pageable);

        model.addAttribute("tasks", taskPage.getContent());
        model.addAttribute("page", taskPage);
        model.addAttribute("q", q);
        model.addAttribute("sort", sort);
        model.addAttribute("dir", dir);
        model.addAttribute("size", size);
        return "tasks/list";
    }

    // 新規フォーム
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("form", new TaskForm());
        model.addAttribute("priorities", Priority.values());
        model.addAttribute("statuses", Status.values());
        return "tasks/form";
    }

    // 登録
    @PostMapping
    public String create(@Valid @ModelAttribute("form") TaskForm form, BindingResult br, Model model) {
        if (br.hasErrors()) {
            model.addAttribute("priorities", Priority.values());
            model.addAttribute("statuses", Status.values());
            return "tasks/form";
        }
        Task t = form.toEntity();   // 方式A: TaskFormにtoEntity()/fromEntity()あり
        taskService.save(t);
        return "redirect:/tasks";
    }

    // 編集フォーム
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Task t = taskService.findById(id).orElseThrow();
        model.addAttribute("form", TaskForm.fromEntity(t));
        model.addAttribute("priorities", Priority.values());
        model.addAttribute("statuses", Status.values());
        return "tasks/form";
    }

    // 更新
    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") TaskForm form,
                         BindingResult br,
                         Model model) {
        if (br.hasErrors()) {
            model.addAttribute("priorities", Priority.values());
            model.addAttribute("statuses", Status.values());
            return "tasks/form";
        }
        Task t = form.toEntity();
        t.setId(id);
        taskService.save(t);
        return "redirect:/tasks";
    }

    // 削除
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        taskService.delete(id);
        return "redirect:/tasks";
    }
}
