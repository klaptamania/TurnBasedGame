package com.klapt.manager;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class CombatAction {
    public enum ActionType {MOVE_ACTIVATION, SKILL_ACTIVATION,WAITING,NONE};
    private final ActionType type;
    private final int index;

    public CombatAction(ActionType type){
        this(type, -1);
    }

    public static CombatAction none(){
        return new CombatAction(ActionType.NONE);
    }
}
