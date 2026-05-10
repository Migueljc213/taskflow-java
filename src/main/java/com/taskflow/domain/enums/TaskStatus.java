package com.taskflow.domain.enums;

// Enum com lógica de negócio - demonstra que enums podem ter comportamento
public enum TaskStatus {
    TODO("A Fazer", 0),
    IN_PROGRESS("Em Progresso", 1),
    IN_REVIEW("Em Revisão", 2),
    DONE("Concluído", 3),
    CANCELLED("Cancelado", -1);

    private final String displayName;
    private final int order;

    TaskStatus(String displayName, int order) {
        this.displayName = displayName;
        this.order = order;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getOrder() {
        return order;
    }

    // Demonstra lógica de transição de estado no próprio enum
    public boolean canTransitionTo(TaskStatus next) {
        return switch (this) {
            case TODO -> next == IN_PROGRESS || next == CANCELLED;
            case IN_PROGRESS -> next == IN_REVIEW || next == TODO || next == CANCELLED;
            case IN_REVIEW -> next == DONE || next == IN_PROGRESS;
            case DONE, CANCELLED -> false;
        };
    }

    public boolean isTerminal() {
        return this == DONE || this == CANCELLED;
    }
}
