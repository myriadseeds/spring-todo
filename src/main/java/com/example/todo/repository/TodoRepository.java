package com.example.todo.repository;

import com.example.todo.domain.Todo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

// 목록 조건은 TodoSpecs에서 조합합니다. JpaSpecificationExecutor가 조건과 쪽 정보를 함께 받는 메서드를 줍니다.
public interface TodoRepository extends JpaRepository<Todo, Long>, JpaSpecificationExecutor<Todo> {

}
