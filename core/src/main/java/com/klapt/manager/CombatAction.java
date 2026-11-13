package com.klapt.manager;

public record CombatAction(ActionType type, int index) {
    public enum ActionType {MOVE_ACTIVATION, SKILL_ACTIVATION, WAITING, NONE}

    public CombatAction(ActionType type) {
        this(type, -1);
    }

    public static CombatAction none() {
        return new CombatAction(ActionType.NONE);
    }
}
