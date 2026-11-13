package com.klapt.factory;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.MathUtils;
import com.klapt.entity.Enemy;
import com.klapt.entity.Entity;
import com.klapt.entity.EntityTexture;
import com.klapt.main.GameScreen;
import com.klapt.main.Main;
import com.klapt.utilityTool.Pattern;

public class EntityFactory {
    public static Entity getEntityFromJson(String filePath, int index, boolean isAlly){
        Entity entity = isAlly ? Main.json.fromJson(Entity.class, Gdx.files.internal(filePath)) : Main.json.fromJson(Enemy.class, Gdx.files.internal(filePath));
        entity.jsonLoad(index);
        return entity;
    }
    public static Entity generate(int index){
        int hp = 100;

        int con = MathUtils.random(1, 5);
        int dex = MathUtils.random(1, 5);
        int str = MathUtils.random(1, 5);
        int wis = MathUtils.random(1, 5);
        int intel = MathUtils.random(1, 5);
        int poise = MathUtils.random(1, 5);
        int skillPoint = MathUtils.random(10, 20);
        int spRegen = MathUtils.random(5, 15);

        Pattern pattern = Pattern.getRandomPattern();
        String race = "Human";
        if(pattern != null){
            con += pattern.getRandomOf("con");
            dex += pattern.getRandomOf("dex");
            str += pattern.getRandomOf("str");
            wis += pattern.getRandomOf("wis");
            intel += pattern.getRandomOf("int");
            poise += pattern.getRandomOf("poise");
            skillPoint += pattern.getRandomOf("skillPoint");
            spRegen += pattern.getRandomOf("spRegen");
            race = pattern.getRace();
        }

        return new Entity.EntityBuilder().texture(new EntityTexture(race, "", null)).maxHp(hp).con(con).dex(dex).str(str).wis(wis).intel(intel).maxPoise(poise).skillPoint(skillPoint).spRegen(spRegen).build();
    }
}
