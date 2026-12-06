package com.klapt.utilityTool;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.klapt.entity.Entity;
import com.klapt.equipment.Item;
import com.klapt.factory.EntityFactory;
import com.klapt.main.Main;
import com.klapt.model.TrainingStuff;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

public class Pattern {
    static List<Pattern> patterns;
    @Getter
    String race;
    int cBegin, cEnd;
    int dBegin, dEnd;
    int sBegin, sEnd;
    int wBegin, wEnd;
    int iBegin, iEnd;
    int spBegin, spEnd;
    int srBegin, srEnd;
    int pBegin, pEnd;

    public Pattern(){}

    public static void loadAll() {
        patterns = load();
    }

    private static List<Pattern> load() {
        Pattern[] array = Main.json.fromJson(Pattern[].class, Gdx.files.internal("Json/Entity/Pattern/AllPattern.json"));
        return array != null ? Arrays.asList(array) : new ArrayList<>();
    }
    public static Pattern getRandomPattern(){
        if(patterns.isEmpty()) return null;
        return patterns.get(MathUtils.random(0, patterns.size()-1));
    }

    public int getRandomOf(String type){
        return switch (type) {
            case "con" -> MathUtils.random(cBegin, cEnd);
            case "dex" -> MathUtils.random(dBegin, dEnd);
            case "int" -> MathUtils.random(iBegin, iEnd);
            case "wis" -> MathUtils.random(wBegin, wEnd);
            case "str" -> MathUtils.random(sBegin, sEnd);
            case "skillPoint" -> MathUtils.random(spBegin, spEnd);
            case "spRegen" -> MathUtils.random(srBegin, srEnd);
            case "poise" -> MathUtils.random(pBegin, pEnd);
            default -> 0;
        };
    }

    public static class TrainingStuff{
        @Getter
        String[] stuffs;

        public TrainingStuff(){}

        public static com.klapt.model.TrainingStuff[] getStuff(String[] stuffs){
            com.klapt.model.TrainingStuff[] stf = new com.klapt.model.TrainingStuff[5];

            for(int i = 0; i < stuffs.length; i++){
                String path = "Json/TrainingStuff/";

                path += switch (stuffs[i]){
                    case "CON" -> "Constitution";
                    case "DEX" -> "Dexterity";
                    case "INT" -> "Intelligent";
                    case "STR" -> "Strength";
                    case "WIS" -> "Wisdom";
                    default -> "NONE";
                };
                path += ".json";

                if(path.contentEquals("Json/TrainingStuff/NONE.json")) continue;

                stf[i] = Main.json.fromJson(com.klapt.model.TrainingStuff.class, Gdx.files.internal(path));
            }

            return stf;
        }
    }

    public static class EntityPattern{
        @Getter
        String[] str;

        public EntityPattern() {}

        public static List<Entity> getObject(String[] strs){
            List<Entity> list = new ArrayList<>();

            for(String str : strs){
                Entity e = EntityFactory.getEntityFromJson(str, 0, false);
                list.add(e);
            }

            return list;
        }
    }

    public static class ShopPattern{
        @Getter
        String[] name;
        public ShopPattern() {}
    }
    public static class ItemPrice{
        @Getter
        HashMap<String, Integer> price;
        public ItemPrice(){}
    }
}
