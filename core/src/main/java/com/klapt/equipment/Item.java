package com.klapt.equipment;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonValue;
import com.klapt.main.Main;
import com.klapt.skill.Skill;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Getter
public class Item implements Json.Serializable {
    public enum Position {HEAD, BODY, ARM, FEET, LEG, SHOULDER, WEAPON, NONE}

    public enum Special {TALL, NORMAL, SECOND, CLOAK, PROTECT, CRAP, ATTACK, MAGIC}

    //=================Require===============//
    private int requiredCon, requiredDex, requiredInt, requiredStr, requiredWis;
    private String conScale, dexScale, intScale, strScale, wisScale;
    private int poise;
    private float heavyFloat;

    //==============Information==============//
    private String name;
    private String type;
    private Position position;
    private Special[] special;

    private transient Texture texture;

    //=================Stats=================//
    private int baseDamage;

    private int physicalDef, magicalDef;

    //================Skills================//
    String passivePath;
    String[] activeSkillPath = new String[5];
    String[] activeMovePath = new String[5];

    Skill passive;
    List<Skill> activeSkill = new ArrayList<>();
    List<Skill> moveSet = new ArrayList<>();

    @Override
    public void write(Json json) {
        json.writeValue("name", name);
        json.writeValue("type", type);

        json.writeValue("requiredCon", requiredCon);
        json.writeValue("requiredDex", requiredDex);
        json.writeValue("requiredInt", requiredInt);

        json.writeValue("baseDamage", baseDamage);
        json.writeValue("physicalDef", physicalDef);
        json.writeValue("magicalDef", magicalDef);
    }

    @Override
    public void read(Json json, JsonValue jsonData) {
        this.name = jsonData.getString("name", "Unknown Item");
        this.type = jsonData.getString("type", "None");
        this.position = json.readValue("position", Position.class, Position.NONE, jsonData);

        JsonValue v = jsonData.get("special");
        if (v != null && v.isString()) {
            Special single = json.readValue(Special.class, v);
            this.special = single == Special.NORMAL
                ? new Special[]{Special.NORMAL}
                : new Special[]{Special.NORMAL, single};
        }else{
            Special[] read = json.readValue("special", Special[].class, new Special[]{Special.NORMAL}, jsonData);

            if (!Arrays.asList(read).contains(Special.NORMAL)) {
                Special[] withNormal = new Special[read.length + 1];
                withNormal[0] = Special.NORMAL;
                System.arraycopy(read, 0, withNormal, 1, read.length);
                this.special = withNormal;
            } else {
                this.special = read;
            }
        }

        this.requiredCon = jsonData.getInt("requiredCon", 0);
        this.requiredDex = jsonData.getInt("requiredDex", 0);
        this.requiredInt = jsonData.getInt("requiredInt", 0);
        this.requiredStr = jsonData.getInt("requiredStr", 0);
        this.requiredWis = jsonData.getInt("requiredWis", 0);

        this.conScale = jsonData.getString("conScale", "--");
        this.dexScale = jsonData.getString("dexScale", "--");
        this.intScale = jsonData.getString("intScale", "--");
        this.strScale = jsonData.getString("strScale", "--");
        this.wisScale = jsonData.getString("wisScale", "--");

        this.baseDamage = jsonData.getInt("baseDamage", 0);
        this.physicalDef = jsonData.getInt("physicalDef", 0);
        this.magicalDef = jsonData.getInt("magicalDef", 0);

        this.poise = jsonData.getInt("poise", 0);
        this.heavyFloat = jsonData.getFloat("heavyFloat", 1);

        this.passivePath = jsonData.getString("passivePath", "");

        JsonValue skillPathsValue = jsonData.get("activeSkillPath");
        if (skillPathsValue != null) {
            this.activeSkillPath = skillPathsValue.asStringArray();

            for (String activeSkillPath : activeSkillPath) {
                if (activeSkillPath == null || activeSkillPath.isEmpty()) continue;
                activeSkill.add(Main.json.fromJson(Skill.class, Gdx.files.internal(activeSkillPath)));
            }
        } else {
            this.activeSkillPath = new String[5];
        }

        JsonValue movePathValue = jsonData.get("movePath");
        if (movePathValue != null) {
            this.activeMovePath = movePathValue.asStringArray();

            for (String activeMovePath : activeMovePath) {
                if (activeMovePath == null || activeMovePath.isEmpty()) continue;
                moveSet.add(Main.json.fromJson(Skill.class, Gdx.files.internal(activeMovePath)));
            }
        } else {
            this.activeMovePath = new String[5];
        }

        this.texture = Main.getAm().getTexture("[Item]" + this.name);
    }

    public boolean haveActiveSkill() {
        return !activeSkill.isEmpty();
    }

    public boolean hasSpecial(Item.Special find){
        for(var sp : this.getSpecial()){
            if(sp == find){
                return true;
            }
        }
        return false;
    }
}
