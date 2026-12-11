package com.klapt.model;

import com.badlogic.gdx.math.MathUtils;
import com.klapt.utilityTool.DamageText;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class Status {
    float duration;
    float multiplier;
    String text;
    DamageText.TypeText typeText;

    public void decreaseDuration(float amount){
        duration = Math.max(0, duration - amount);
    }

}
