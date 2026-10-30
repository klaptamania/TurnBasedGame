package com.klapt.rendering;

import com.klapt.skill.Effect;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class MoveRendering {
    public static HashMap<String, Effect> effectsAnim = new HashMap<>();
    static List<String> garbageEffectCollector = new ArrayList<>();

    public static void moveAnimationProcessor(String name, float deltaTime) {
        if(effectsAnim.isEmpty()) return;

        Effect e = effectsAnim.get(name);
        if(e != null){
            if(e.isFinished()){
                garbageEffectCollector.add(name);
            }else{
                effectsAnim.get(name).updateByHand(deltaTime);
            }
        }
    }

    public static void garbageMoveProcessor(){
        if(!garbageEffectCollector.isEmpty()){
            for(String e : garbageEffectCollector){
                effectsAnim.remove(e);
            }
        }
        garbageEffectCollector.clear();
    }

}
