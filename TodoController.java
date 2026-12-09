package com.example.todo.controller;

import com.example.todo.domain.Todo;
import com.example.todo.repository.TodoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class TodoController {

    private final TodoRepository todoRepository;

    @GetMapping("/")
    public String list(@RequestParam(required = false) String keyword, Model model) {
        List<Todo> todos;
        String trimmed = keyword == null ? "" : keyword.trim();
        if (trimmed.isEmpty()) {
            todos = todoRepository.findAllByOrderByIdDesc();
        } else {
            todos = todoRepository.findByTitleContainingOrderByIdDesc(trimmed);
        }
        model.addAttribute("todos", todos);
        model.addAttribute("keyword", trimmed);
        return "list";
    }

    @GetMapping("/todos/new")
    public String createForm(Model model) {
        model.addAttribute("title", "");
        model.addAttribute("errorMessage", "");
        return "form";
    }

    @PostMapping("/todos")
    public String create(@RequestParam String title, Model model) {
        String trimmed = title == null ? "" : title.trim();
        String errorMessage = validateTitle(trimmed);
        if (errorMessage != null) {
            model.addAttribute("title", title == null ? "" : title);
            model.addAttribute("errorMessage", errorMessage);
            return "form";
        }
        Todo todo = new Todo(trimmed);
        todoRepository.save(todo);
        return "redirect:/";
    }

    @GetMapping("/todos/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
        model.addAttribute("todo", todo);
        return "detail";
    }

    @GetMapping("/todos/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
        model.addAttribute("todo", todo);
        model.addAttribute("errorMessage", "");
        return "edit";
    }

    @PostMapping("/todos/{id}")
    public String update(@PathVariable Long id,
                         @RequestParam String title,
                         @RequestParam(defaultValue = "false") boolean done,
                         Model model) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
        String trimmed = title == null ? "" : title.trim();
        String errorMessage = validateTitle(trimmed);
        if (errorMessage != null) {
            todo.setTitle(title == null ? "" : title);
            todo.setDone(done);
            model.addAttribute("todo", todo);
            model.addAttribute("errorMessage", errorMessage);
            return "edit";
        }
        todo.setTitle(trimmed);
        todo.setDone(done);
        todoRepository.save(todo);
        return "redirect:/todos/" + id;
    }

    @PostMapping("/todos/{id}/delete")
    public String delete(@PathVariable Long id) {
        if (!todoRepository.existsById(id)) {
            throw new TodoNotFoundException(id);
        }
        todoRepository.deleteById(id);
        return "redirect:/";
    }

    private String validateTitle(String trimmed) {
        if (trimmed.isEmpty()) {
            return "제목을 입력해 주세요.";
        }
        if (trimmed.length() > 200) {
            return "제목은 200자 이하로 입력해 주세요.";
        }
        return null;
    }
}
