package com.example.todo.domain;

// 선언 순서가 곧 정렬 순서입니다. HIGH가 0이라 오름차순 정렬을 하면 높은 우선순위가 맨 위로 옵니다.
public enum Priority {
    HIGH("높음"),
    MEDIUM("보통"),
    LOW("낮음");

    private final String label;

    Priority(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
