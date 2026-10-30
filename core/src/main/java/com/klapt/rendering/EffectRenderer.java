package com.klapt.rendering;

import com.klapt.skill.Effect;
import com.klapt.skill.MoveEffect;

import java.util.ArrayList;
import java.util.List;

public class EffectRenderer {
    public static List<Effect> effectsAnim = new ArrayList<>();
    public static List<MoveEffect> moveEffectsAnim = new ArrayList<>();

    public static void effectsAnimationProcessor(float deltaTime) {
        for(Effect e : effectsAnim){
            if(!e.isFinished()){
                if(!(e instanceof MoveEffect)) e.update(deltaTime);
            }
        }
        for(MoveEffect m : moveEffectsAnim){
            m.checking();
        }
    }

    public static void garbageEffectProcessor() {
        effectsAnim.removeIf(Effect::isFinished);
        moveEffectsAnim.removeIf(MoveEffect::isFinished);
    }
}
