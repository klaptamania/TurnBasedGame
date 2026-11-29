package com.klapt.movement;

import com.badlogic.gdx.Gdx;
import com.klapt.entity.Entity;
import com.klapt.interfacePack.Gacha;
import com.klapt.main.Main;
import lombok.Setter;

@lombok.Data
public class Move implements Gacha {
    protected String name, type, info;
    protected String[] scale;
    protected int moveWeight;
    protected int damage;
    protected float skillCastSpeed, skillCastNeed, skillRecoverTime;
    protected float cooldown, cdLeft = 0;
    protected float poiseBreak;

    @Setter
    boolean used = false;

    public Move(int moveWeight){
        this.moveWeight = moveWeight;
    }

    public Move(){}

    public float getSkillCastSpeed(Entity user){
        float scale = user.getWeapon() != null ? user.getWeapon().getHeavyFloat() : 1;
        return skillCastSpeed * scale;
    }
    public float getSkillCastNeed(Entity user){
        float scale = user.getWeapon() != null ? user.getWeapon().getHeavyFloat() : 1;
        return skillCastNeed * scale;
    }
    public float getSkillRecoverTime(Entity user){
        float scale = user.getWeapon() != null ? user.getWeapon().getHeavyFloat() : 1;
        return skillRecoverTime * scale;
    }

    @Override
    public int getWeight() {
        return moveWeight;
    }

    public void startCD() {
        cdLeft = cooldown;
        used = true;
    }

    private static Move waiting = null;
    private static Move block = null;

    public static Move getWaitingSkill(){
        if(waiting == null){
            waiting = Main.json.fromJson(Move.class, Gdx.files.internal("Json/Move/Waiting.json"));
        }

        return waiting;
    }
    public static Move getBlockSkill(){
        if(block == null){
            block = Main.json.fromJson(Move.class, Gdx.files.internal("Json/Move/Block.json"));
        }

        return block;
    }
}
