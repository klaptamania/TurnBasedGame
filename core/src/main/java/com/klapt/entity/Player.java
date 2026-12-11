package com.klapt.entity;

import com.klapt.equipment.Item;
import com.klapt.skill.Skill;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
@Setter
public class Player extends Entity{
    String town;
    boolean noble;
    int gold;

    @Setter(AccessLevel.NONE)
    List<Item> inventory = new ArrayList<>();
    @Setter(AccessLevel.NONE)
    Map<String, Boolean> moveLearned = new HashMap<>();
    @Setter(AccessLevel.NONE)
    Map<String, Boolean> lessonLearned = new HashMap<>();

    public Player(){
        super();
    }
    public boolean hasItem(String itemName) {
        for (Item item : inventory) {
            if (item != null && item.getName().equals(itemName)) {
                return true;
            }
        }
        return false;
    }
    public static class PlayerBuilder    {
        int maxHp;
        int con, dex, intel, str, wis;
        int maxPoise = 0;
        String name, town, race;
        boolean noble;

        EntityTexture texture;

        int spRegen, maxSkillPoint;


        public PlayerBuilder(){
        }

        public PlayerBuilder maxHp(int amount){
            this.maxHp = amount;
            return this;
        }
        public PlayerBuilder con(int amount){
            this.con = amount;
            return this;
        }
        public PlayerBuilder dex(int amount){
            this.dex = amount;
            return this;
        }
        public PlayerBuilder intel(int amount){
            this.intel = amount;
            return this;
        }
        public PlayerBuilder str(int amount){
            this.str = amount;
            return this;
        }
        public PlayerBuilder wis(int amount){
            this.wis = amount;
            return this;
        }
        public PlayerBuilder skillPoint(int amount){
            this.maxSkillPoint = amount;
            return this;
        }
        public PlayerBuilder spRegen(int amount){
            this.spRegen = amount;
            return this;
        }
        public PlayerBuilder maxPoise(int amount){
            this.maxPoise = amount;
            return this;
        }
        public PlayerBuilder texture(EntityTexture texture){
            this.texture = texture;
            return this;
        }
        public PlayerBuilder name(String name){
            this.name = name;
            return this;
        }
        public PlayerBuilder noble(boolean isNoble){
            this.noble = isNoble;
            return this;
        }
        public PlayerBuilder town(String town){
            this.town = town;
            return this;
        }
        public PlayerBuilder race(String race){
            this.race = race;
            return this;
        }
        public Player build() {
            return new Player(this);
        }

    }
    private Player(PlayerBuilder builder){
        this.maxHp = builder.maxHp;
        hp = maxHp;
        this.con = builder.con;
        this.dex = builder.dex;
        this.str = builder.str;
        this.wis = builder.wis;
        this.intel = builder.intel;
        this.maxSkillPoint = builder.maxSkillPoint;
        this.skillPoint = this.maxSkillPoint;
        this.spRegen = builder.spRegen;
        this.maxPoise = builder.maxPoise;
        this.currentPoise = maxPoise;
        this.entityTexture = builder.texture;
        this.name = builder.name;
        this.noble = builder.noble;
        this.town = builder.town;
        this.race = builder.race;

        load();
    }

    @Override
    public List<Skill> getAllSkill() {
        List<Skill> skillPool = new ArrayList<>();
        if (this.getActiveSkill() != null) skillPool.addAll(this.getActiveSkill());

        if (this.getWeapon() != null && this.getWeapon().haveActiveSkill()) {
            for(Skill s : this.getWeapon().getActiveSkill()){
                if(moveLearned.containsKey(s.getName())){
                    skillPool.add(s);
                }
            }
        }
        return skillPool;
    }

    @Override
    public Player clone() {
        Player copy = new Player();

        // Stats
        copy.maxHp = this.maxHp;
        copy.hp = this.hp;
        copy.con = this.con;
        copy.dex = this.dex;
        copy.intel = this.intel;
        copy.str = this.str;
        copy.wis = this.wis;
        copy.conBonus = this.conBonus;
        copy.dexBonus = this.dexBonus;
        copy.intelBonus = this.intelBonus;
        copy.strBonus = this.strBonus;
        copy.wisBonus = this.wisBonus;
        copy.maxPoise = this.maxPoise;
        copy.currentPoise = this.currentPoise;
        copy.skillPoint = this.skillPoint;
        copy.spRegen = this.spRegen;
        copy.maxSkillPoint = this.maxSkillPoint;

        // Condition & State
        copy.isAlive = this.isAlive;
        copy.beingHit = this.beingHit;
        copy.castSkill = this.castSkill;
        copy.alreadyAttack = this.alreadyAttack;
        copy.attackHit = this.attackHit;
        copy.passiveActivated = this.passiveActivated;
        copy.stunned = this.stunned;
        copy.isHalfCast = this.isHalfCast;
        copy.halfCastBonus = this.halfCastBonus;
        copy.index = this.index;
        copy.skillCastSpeed = this.skillCastSpeed;
        copy.actionTime = this.actionTime;
        copy.currentState = this.currentState;
        copy.currentAction = this.currentAction;
        copy.noble = this.noble;
        copy.race = this.race;

        // Strings & Paths
        copy.name = this.name;
        copy.town = this.town;
        copy.textureName = this.textureName;
        copy.weaponPath = this.weaponPath;
        copy.passivePath = this.passivePath;
        copy.armorPaths = this.armorPaths != null ? this.armorPaths.clone() : null;
        copy.activeSkillPaths = this.activeSkillPaths != null ? this.activeSkillPaths.clone() : null;
        copy.moveSetPath = this.moveSetPath != null ? this.moveSetPath.clone() : null;
        copy.moveLearned = this.moveLearned;

        // Shared Texture & Equipment
        copy.entityTexture = this.entityTexture;
        copy.weapon = this.weapon;
        copy.armor = this.armor != null ? this.armor.clone() : null;
        copy.insideArmor = this.insideArmor != null ? this.insideArmor.clone() : null;

        // Skills & Statuses
        copy.passive = this.passive;
        copy.activeSkill = this.activeSkill != null ? new ArrayList<>(this.activeSkill) : new ArrayList<>();
        copy.moveSet = this.moveSet != null ? new ArrayList<>(this.moveSet) : new ArrayList<>();
        copy.status = this.status != null ? new HashMap<>(this.status) : new HashMap<>();
        copy.removeKeySet = this.removeKeySet != null ? new ArrayList<>(this.removeKeySet) : new ArrayList<>();

        // Animation & Position
        copy.hurtCounter = this.hurtCounter;
        copy.x = this.x;
        copy.y = this.y;

        return copy;
    }
}
