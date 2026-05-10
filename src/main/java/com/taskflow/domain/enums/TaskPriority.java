package com.taskflow.domain.enums;

public enum TaskPriority {
    LOW("Baixa", 1, "success"),
    MEDIUM("Média", 2, "warning"),
    HIGH("Alta", 3, "danger"),
    CRITICAL("Crítica", 4, "dark");

    private final String displayName;
    private final int level;
    private final String badgeClass;

    TaskPriority(String displayName, int level, String badgeClass) {
        this.displayName = displayName;
        this.level = level;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() { return displayName; }
    public int getLevel() { return level; }
    public String getBadgeClass() { return badgeClass; }
}
