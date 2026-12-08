package com.example.todo.domain;

public enum Recurrence {
    NONE("반복 없음", 0),
    DAILY("매일", 1),
    WEEKLY("매주", 7);

    private final String label;
    private final int days;

    Recurrence(String label, int days) {
        this.label = label;
        this.days = days;
    }

    public String getLabel() {
        return label;
    }

    // 다음 할 일까지 더할 일수. 반복이 없으면 0입니다.
    public int getDays() {
        return days;
    }
}
