package com.example.todo.domain;

// 선언 순서대로 0, 1, 2가 저장됩니다. 할 일이 기본값입니다.
public enum Status {
    TODO("할 일"),
    IN_PROGRESS("진행 중"),
    DONE("완료");

    private final String label;

    Status(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
