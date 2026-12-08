package com.example.todo.controller;

import com.example.todo.domain.Priority;
import com.example.todo.domain.Recurrence;
import com.example.todo.domain.Status;
import com.example.todo.domain.Todo;
import com.example.todo.repository.TodoRepository;
import com.example.todo.repository.TodoSpecs;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.Arrays;

@Controller
@RequiredArgsConstructor
public class TodoController {

    private final TodoRepository todoRepository;
    private final TagService tagService;

    // 목록: 검색, 태그, 상태, 우선순위, 마감 기간 조건을 함께 적용합니다. 빈 값은 조건에서 빠집니다.
    @GetMapping("/")
    public String list(@RequestParam(required = false, defaultValue = "") String keyword,
                       @RequestParam(required = false, defaultValue = "") String tag,
                       @RequestParam(required = false, defaultValue = "") String status,
                       @RequestParam(required = false, defaultValue = "") String priority,
                       @RequestParam(required = false, defaultValue = "") String from,
                       @RequestParam(required = false, defaultValue = "") String to,
                       @RequestParam(required = false, defaultValue = "") String order,
                       @PageableDefault(size = 5, sort = "id", direction = Sort.Direction.DESC) Pageable pageable,
                       Model model) {
        String trimmedKeyword = keyword.trim();
        String trimmedTag = tag.trim();
        if ("priority".equals(order)) {
            pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                    Sort.by("priority").ascending().and(Sort.by("id").descending()));
        }
        Page<Todo> page = todoRepository.findAll(
                TodoSpecs.filter(trimmedKeyword, trimmedTag,
                        status.isBlank() ? null : Status.valueOf(status),
                        priority.isBlank() ? null : Priority.valueOf(priority),
                        from.isBlank() ? null : LocalDate.parse(from),
                        to.isBlank() ? null : LocalDate.parse(to)),
                pageable);
        model.addAttribute("page", page);
        model.addAttribute("todos", page.getContent());
        model.addAttribute("keyword", trimmedKeyword);
        model.addAttribute("tag", trimmedTag);
        model.addAttribute("status", status);
        model.addAttribute("priority", priority);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        model.addAttribute("order", order);
        return "list";
    }

    @GetMapping("/todos/new")
    public String createForm(Model model) {
        model.addAttribute("title", "");
        model.addAttribute("tags", "");
        model.addAttribute("priority", Priority.MEDIUM);
        model.addAttribute("dueDate", "");
        model.addAttribute("priorities", Priority.values());
        model.addAttribute("errorMessage", "");
        return "form";
    }

    @PostMapping("/todos")
    public String create(@RequestParam String title,
                         @RequestParam(required = false, defaultValue = "") String tags,
                         @RequestParam(defaultValue = "MEDIUM") Priority priority,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate,
                         @RequestParam(defaultValue = "NONE") Recurrence recurrence,
                         Model model) {
        String trimmed = title == null ? "" : title.trim();
        String errorMessage = validateTitle(trimmed);
        if (errorMessage != null) {
            model.addAttribute("title", title == null ? "" : title);
            model.addAttribute("tags", tags);
            model.addAttribute("priority", priority);
            model.addAttribute("dueDate", dueDate == null ? "" : dueDate.toString());
            model.addAttribute("priorities", Priority.values());
            model.addAttribute("errorMessage", errorMessage);
            return "form";
        }
        Todo todo = new Todo(trimmed);
        todo.setTags(tagService.resolve(Arrays.asList(tags.split(","))));
        todo.setPriority(priority);
        todo.setDueDate(dueDate);
        todo.setRecurrence(recurrence);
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

    // 하위 작업 등록: 부모 할 일 아래에 새 할 일을 만듭니다.
    @PostMapping("/todos/{id}/subtasks")
    public String addSubtask(@PathVariable Long id,
                             @RequestParam String title) {
        Todo parent = todoRepository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
        // 하위 작업은 한 단계까지만 만듭니다. 하위 작업에는 다시 하위 작업을 붙이지 않습니다.
        if (parent.getParent() != null) {
            return "redirect:/todos/" + id;
        }
        String trimmed = title == null ? "" : title.trim();
        if (validateTitle(trimmed) == null) {
            Todo child = new Todo(trimmed);
            child.setParent(parent);
            todoRepository.save(child);
        }
        return "redirect:/todos/" + id;
    }

    @GetMapping("/todos/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
        model.addAttribute("todo", todo);
        model.addAttribute("tags", String.join(", ", todo.getTags().stream().map(t -> t.getName()).toList()));
        model.addAttribute("priorities", Priority.values());
        model.addAttribute("errorMessage", "");
        return "edit";
    }

    @PostMapping("/todos/{id}")
    public String update(@PathVariable Long id,
                         @RequestParam String title,
                         @RequestParam(defaultValue = "TODO") Status status,
                         @RequestParam(required = false, defaultValue = "") String tags,
                         @RequestParam(defaultValue = "MEDIUM") Priority priority,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate,
                         @RequestParam(defaultValue = "NONE") Recurrence recurrence,
                         Model model) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
        String trimmed = title == null ? "" : title.trim();
        String errorMessage = validateTitle(trimmed);
        if (errorMessage != null) {
            todo.setTitle(title == null ? "" : title);
            todo.setStatus(status);
            model.addAttribute("todo", todo);
            model.addAttribute("tags", tags);
            model.addAttribute("priorities", Priority.values());
            model.addAttribute("errorMessage", errorMessage);
            return "edit";
        }
        todo.setTitle(trimmed);
        boolean wasDone = todo.isDone();
        todo.setTags(tagService.resolve(Arrays.asList(tags.split(","))));
        todo.setPriority(priority);
        todo.setDueDate(dueDate);
        todo.setRecurrence(recurrence);
        todo.setStatus(status);
        todoRepository.save(todo);
        // 반복 할 일: 처음 완료로 바뀔 때 다음 할 일을 만듭니다.
        if (!wasDone && todo.isDone() && recurrence != Recurrence.NONE) {
            Todo next = new Todo(todo.getTitle());
            next.setTags(todo.getTags());
            next.setPriority(todo.getPriority());
            LocalDate base = todo.getDueDate() != null ? todo.getDueDate() : LocalDate.now();
            next.setDueDate(base.plusDays(recurrence.getDays()));
            next.setRecurrence(recurrence);
            todoRepository.save(next);
        }
        return "redirect:/todos/" + id;
    }

    // 삭제는 실제로 지웁니다. 없는 번호면 예외를 던집니다.
    @PostMapping("/todos/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (!todoRepository.existsById(id)) {
            throw new TodoNotFoundException(id);
        }
        todoRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("notice", "삭제했습니다.");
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
