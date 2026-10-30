package com.klapt.rendering;
import com.klapt.skill.MoveEffect;

import java.util.HashMap;

public class MoveRendering {
    public static HashMap<String, MoveEffect> effectsAnim = new HashMap<>();

    public static void moveAnimationProcessor(String name, float deltaTime) {
        MoveEffect e = effectsAnim.get(name);
        if(e != null && !e.isFinished()){
            effectsAnim.get(name).updateByHand(deltaTime);
            effectsAnim.get(name).checking();
        }
    }

    public static void garbageMoveProcessor(){
        effectsAnim.values().removeIf(MoveEffect::isFinished);
    }

}
