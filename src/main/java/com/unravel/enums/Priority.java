package com.unravel.enums;

import lombok.Getter;

@Getter
public enum Priority {
    CRITICAL(3),
    HIGH(2),
    MEDIUM(1),
    LOW(0);

    private final int weight;

    Priority(int weight) {
        this.weight = weight;
    }

}
