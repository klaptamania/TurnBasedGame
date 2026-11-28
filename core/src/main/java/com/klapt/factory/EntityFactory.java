package com.klapt.factory;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.MathUtils;
import com.klapt.entity.Enemy;
import com.klapt.entity.Entity;
import com.klapt.entity.EntityTexture;
import com.klapt.entity.Player;
import com.klapt.main.Main;
import com.klapt.utilityTool.Pattern;
import com.klapt.utilityTool.UtilityTools;

import java.util.Collections;
import java.util.List;

public class EntityFactory {
    public static Entity getEntityFromJson(String filePath, int index, boolean isAlly){
        Entity entity = isAlly ? Main.json.fromJson(Entity.class, Gdx.files.internal(filePath)) : Main.json.fromJson(Enemy.class, Gdx.files.internal(filePath));
        entity.jsonLoad(index);
        entity.setRace("Human");
        return entity;
    }

    public static Entity generate(String filePath){
        String[] strList = Main.json.fromJson(Pattern.EntityPattern.class, Gdx.files.internal(filePath)).getStr();
        List<Entity> list = Pattern.EntityPattern.getObject(strList);

        return list.get(MathUtils.random(0, list.size() - 1));
    }

    public static Entity generate(){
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

        String name = UtilityTools.getRandomStringFromJson("Text/FirstName.txt");
        boolean isNoble = false;
        if(MathUtils.randomBoolean(0.4f)){
            name += " " + UtilityTools.getRandomStringFromJson("Text/LastName.txt");
            isNoble = true;
        }

        String townName = UtilityTools.getRandomStringFromJson("Text/Town.txt");

        return new Player.PlayerBuilder().texture(new EntityTexture(race, "", null)).town(townName).noble(isNoble).name(name).maxHp(hp).con(con).dex(dex).str(str).wis(wis).intel(intel).maxPoise(poise).skillPoint(skillPoint).spRegen(spRegen).race(race).build();
    }

}
