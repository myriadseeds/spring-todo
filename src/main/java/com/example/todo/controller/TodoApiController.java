package com.example.todo.controller;

import com.example.todo.domain.Priority;
import com.example.todo.domain.Status;
import com.example.todo.domain.Todo;
import com.example.todo.repository.TodoRepository;
import com.example.todo.repository.TodoSpecs;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/todos")
@RequiredArgsConstructor
public class TodoApiController {

    private final TodoRepository todoRepository;
    private final TagService tagService;

    public record TodoRequest(String title, List<String> tags, Priority priority, LocalDate dueDate) {
    }

    public record TodoResponse(Long id, String title, boolean done, Status status, LocalDateTime createdAt,
                               List<String> tags, Priority priority, LocalDate dueDate) {
        static TodoResponse from(Todo todo) {
            return new TodoResponse(todo.getId(), todo.getTitle(), todo.isDone(), todo.getStatus(),
                    todo.getCreatedAt(), todo.getTags().stream().map(t -> t.getName()).toList(),
                    todo.getPriority(), todo.getDueDate());
        }
    }

    public record TodoPage(List<TodoResponse> content, int page, int size, long totalElements, int totalPages) {
    }

    @GetMapping
    public TodoPage list(@PageableDefault(size = 5, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<Todo> page = todoRepository.findAll(TodoSpecs.active(), pageable);
        return new TodoPage(page.map(TodoResponse::from).getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TodoResponse> get(@PathVariable Long id) {
        return todoRepository.findById(id)
                .map(todo -> ResponseEntity.ok(TodoResponse.from(todo)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody TodoRequest request) {
        String title = request.title() == null ? "" : request.title().trim();
        if (title.isEmpty() || title.length() > 200) {
            return ResponseEntity.badRequest().body("제목은 1자 이상 200자 이하로 입력해 주세요.");
        }
        Todo todo = new Todo(title);
        List<String> names = request.tags() == null ? List.of() : request.tags();
        todo.setTags(tagService.resolve(names));
        todo.setPriority(request.priority() == null ? Priority.MEDIUM : request.priority());
        todo.setDueDate(request.dueDate());
        todoRepository.save(todo);
        return ResponseEntity.status(HttpStatus.CREATED).body(TodoResponse.from(todo));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!todoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        todoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
