package com.example.todo.repository;

import com.example.todo.domain.Priority;
import com.example.todo.domain.Status;
import com.example.todo.domain.Tag;
import com.example.todo.domain.Todo;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// 목록 조건을 하나씩 더해 조합하는 도구입니다. 값이 없는 조건은 건너뜁니다.
public final class TodoSpecs {

    private TodoSpecs() {
    }

    // 최상위 할 일만 고릅니다.
    public static Specification<Todo> active() {
        return (root, query, cb) -> cb.isNull(root.get("parent"));
    }

    public static Specification<Todo> filter(String keyword, String tag, Status status, Priority priority,
                                             LocalDate from, LocalDate to) {
        return (root, query, cb) -> {
            List<Predicate> conditions = new ArrayList<>();
            conditions.add(cb.isNull(root.get("parent")));
            if (keyword != null && !keyword.isBlank()) {
                conditions.add(cb.like(root.get("title"), "%" + keyword + "%"));
            }
            if (tag != null && !tag.isBlank()) {
                Join<Todo, Tag> tagJoin = root.join("tags");
                conditions.add(cb.equal(tagJoin.get("name"), tag));
                query.distinct(true);
            }
            if (status != null) {
                conditions.add(cb.equal(root.get("status"), status));
            }
            if (priority != null) {
                conditions.add(cb.equal(root.get("priority"), priority));
            }
            if (from != null) {
                conditions.add(cb.greaterThanOrEqualTo(root.get("dueDate"), from));
            }
            if (to != null) {
                conditions.add(cb.lessThanOrEqualTo(root.get("dueDate"), to));
            }
            return cb.and(conditions.toArray(new Predicate[0]));
        };
    }
}
