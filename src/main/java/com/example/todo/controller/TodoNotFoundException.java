package com.example.todo.controller;

public class TodoNotFoundException extends RuntimeException {

    public TodoNotFoundException(Long id) {
        super("없는 할 일입니다. id=" + id);
    }
}
