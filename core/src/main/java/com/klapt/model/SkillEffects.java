package com.klapt.model;

import com.klapt.utilityTool.DamageText;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Getter
public class SkillEffects {
    String type;
    String status;
    float percentMaxHp;
    float duration;
    float multiplier;
    String hex;
    DamageText.TypeText typeText;
    String statusText;
    boolean isCrit, isPiercing;

    public String getStatusText(){
        if(statusText == null){
            return null;
        }
        return statusText;
    }
}
