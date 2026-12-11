package com.klapt.entity;

import com.badlogic.gdx.Gdx;
import com.klapt.equipment.EquipmentBehaviour;
import com.klapt.equipment.Item;
import com.klapt.interfacePack.Gacha;
import com.klapt.main.Main;
import com.klapt.manager.CombatAction;
import com.klapt.model.Status;
import com.klapt.movement.Move;
import com.klapt.skill.Skill;
import com.klapt.utilityTool.UtilityTools;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@lombok.Data
public class Entity implements Gacha {
    //==================Stats====================//

    int maxHp, hp;
    int con, dex, intel, str, wis;
    int conBonus, dexBonus, intelBonus, strBonus, wisBonus;
    int maxPoise = 0, currentPoise;

    int skillPoint, spRegen, maxSkillPoint;

    //================Condition==================//
    boolean isAlive = true, beingHit = false, castSkill = false;
    boolean alreadyAttack = false, attackHit = false, passiveActivated = false;
    int stunned = -1;

    String name;
    String textureName;
    String weaponPath;
    String passivePath;
    String[] armorPaths = new String[6];
    String[] activeSkillPaths = new String[5];
    String[] moveSetPath = new String[5];

    EntityTexture entityTexture;

    CombatAction currentAction;

    boolean isHalfCast = false;
    float halfCastBonus = 0;

    int index;

    float skillCastSpeed;
    float actionTime = 0;

    public enum State {IDLE, CASTING, RECOVERY}
    State currentState = State.IDLE;

    String race;

    float statusTimer;

    //================Equipment=================//
    Item weapon;

    Item[] insideArmor = new Item[6];
    Item[] armor = new Item[6];

    //=================Skill====================//
    Skill passive;
    List<Skill> activeSkill = new ArrayList<>();
    List<Move> moveSet = new ArrayList<>();
    HashMap<String, Status> status = new HashMap<>();
    List<String> removeKeySet = new ArrayList<>();

    //===============Animation==================//

    float hurtCounter = 0;
    float x, y;

    public static float calculateStats(int stat, float baseRate) {
        if (stat <= 50) {
            return stat * baseRate;
        } else if (stat <= 100) {
            return (50 * baseRate) + (stat - 50) * (baseRate / 2f);
        } else {
            return (50 * baseRate) + (50 * (baseRate / 2f)) + (stat - 100) * (baseRate / 4f);
        }
    }

    //==================Getters==================//
    public int getCon() {
        return con + conBonus;
    }

    public int getDex() {
        return dex + dexBonus;
    }

    public int getIntel() {
        return intel + intelBonus;
    }

    public int getStr() {
        return str + strBonus;
    }

    public int getWis() {
        return wis + wisBonus;
    }

    public void addStrBonus(int amount) {
        strBonus += amount;
    }

    public void addDexBonus(int amount) {
        dexBonus += amount;
    }

    public void addConBonus(int amount) {
        conBonus += amount;
    }

    public boolean isThisState(State state) { return currentState == state; }

    public List<Move> getMoveSet(){
        List<Move> mList = new ArrayList<>(this.moveSet);
        if(this.getWeapon() != null && !this.getWeapon().getMoveSet().isEmpty()){
            mList.addAll(this.getWeapon().getMoveSet());
        }
        return mList;
    }


    //Condition

    public void addWisBonus(int amount) {
        wisBonus += amount;
    }

    public void addIntelBonus(int amount) {
        intelBonus += amount;
    }

    public void addHurtCounter(float amount) {
        hurtCounter += amount;
    }

    public boolean containStatus(String name) {
        return status.containsKey(name);
    }

    public void clearStatus() { status.clear();}

    public void resetActionTime() {actionTime = 0;}

    public void addStatusCondition(String name, Status stat) {
        status.put(name, stat);
    }

    public boolean isRemoval() {
        return !removeKeySet.isEmpty();
    }

    public void addRemoveKeySet(String name) {
        removeKeySet.add(name);
    }

    public EntityTexture getTexture() {
        return entityTexture;
    }

    public void stunRecover() {
        stunRecover(1);
    }

    public void stunRecover(int amount) {
        stunned -= amount;
    }

    public void increaseHP(int amount) {
        hp = Math.max(hp + amount, maxHp);
    }

    public void callOfDeath() {
        isAlive = false;
    }

    public void reduceSP(int amount) {
        skillPoint = Math.max(0, skillPoint - amount);
    }

    public int getAccuracy() {
        float accuracy;

        if (getDex() <= 50) {
            accuracy = getDex() * 0.6f;
        } else if (getDex() <= 100) {
            accuracy = 50 * 0.6f + ((getDex() - 50) * 0.35f);
        } else accuracy = (50 * 0.6f) + (50 * 0.35f) + ((getDex() - 100) * 0.2f);

        return Math.round(accuracy);
    }

    public int getCritRate() {
        float dexCrit = calculateStats(getDex(), 0.7f);
        float intelCrit = calculateStats(getIntel(), 0.3f);

        return Math.min(Math.round(dexCrit + intelCrit), 95);
    }

    public int getCritBuffer() {
        float baseCritDmg = 150f;

        float wisBonus = calculateStats(getWis(), 0.5f);

        float strBonus = calculateStats(getStr(), 0.25f);

        float totalMultiplier = baseCritDmg + wisBonus + strBonus;

        return Math.round(totalMultiplier);
    }

    public int getDodgeRate() {
        float dodgeRate = calculateStats(getDex(), 0.65f);
        float weightPenalty = Math.max(0.2f, 1.0f - (getCon() * 0.0025f));

        float finalDodge = dodgeRate * weightPenalty;

        return Math.min(Math.round(finalDodge), 95);
    }

    public void load(){
        maxPoise += Math.round(calculateStats(getCon(), 0.45f));

        //Increase HP due to CON
        maxHp += Math.round(calculateStats(con, 4f));
        hp = maxHp;

        //Increase Skill Point and SP Regeneration due to Int
        maxSkillPoint = skillPoint;
        maxSkillPoint += Math.round(intel / 5f);
        skillPoint = maxSkillPoint;

        spRegen += Math.round(intel / 10f);

        //Setup SkillCasting Speed due to percent

        if(!EquipmentBehaviour.checkItemRequire(this, this.getWeapon())){
            skillCastSpeed = 1.1f;
            return;
        }

        float percent = 0;
        for(int i = 0; i < 5; i++){
            switch (i){
                case 0:
                    if(!this.getWeapon().getStrScale().contentEquals("--")){
                        percent += UtilityTools.scaleCalculator(this.getStr(), this.getWeapon().getStrScale());
                    }
                    break;
                case 1:
                    if(!this.getWeapon().getDexScale().contentEquals("--")){
                        percent += UtilityTools.scaleCalculator(this.getDex(), this.getWeapon().getDexScale());
                    }
                    break;
                case 2:
                    if(!this.getWeapon().getIntScale().contentEquals("--")){
                        percent += UtilityTools.scaleCalculator(this.getIntel(), this.getWeapon().getIntScale());
                    }
                    break;
                case 3:
                    if(!this.getWeapon().getConScale().contentEquals("--")){
                        percent += UtilityTools.scaleCalculator(this.getCon(), this.getWeapon().getConScale());
                    }
                    break;
                case 4:
                    if(!this.getWeapon().getWisScale().contentEquals("--")){
                        percent += UtilityTools.scaleCalculator(this.getWis(), this.getWeapon().getWisScale());
                    }
                    break;
            }

            skillCastSpeed = (100 - percent) / 100f;
        }

        //Get current poise
        currentPoise = maxPoise;
    }

    public void jsonLoad(int index) {
        race = "Human";
        this.index = index;
        name += " " + (index);

        if (weaponPath != null && !weaponPath.isEmpty()) {
            weapon = Main.json.fromJson(Item.class, Gdx.files.internal(weaponPath));
        }

        if (passivePath != null && !passivePath.isEmpty()) {
            passive = Main.json.fromJson(Skill.class, Gdx.files.internal(passivePath));
        }

        if (activeSkillPaths != null) {
            for (String activeSkillPath : activeSkillPaths) {
                if (activeSkillPath == null || activeSkillPath.isEmpty()) continue;
                activeSkill.add(Main.json.fromJson(Skill.class, Gdx.files.internal(activeSkillPath)));
            }
        }

        if (moveSetPath != null) {
            for (String activeMovePath : moveSetPath) {
                if (activeMovePath == null || activeMovePath.isEmpty()) continue;
                moveSet.add(Main.json.fromJson(Move.class, Gdx.files.internal(activeMovePath)));
            }
        }

        load();

        //load armor && update poise
        if (armorPaths != null) {
            for (String armorPath : armorPaths) {
                if (armorPath == null || armorPath.isEmpty()) continue;
                Item temp = Main.json.fromJson(Item.class, Gdx.files.internal(armorPath));
                if (temp != null && temp.getType() != null) {
                    switch (temp.getPosition()) {
                        case HEAD:
                            armor[0] = temp;
                            break;
                        case BODY:
                            armor[1] = temp;
                            break;
                        case SHOULDER:
                            armor[2] = temp;
                            break;
                        case ARM:
                            armor[3] = temp;
                            break;
                        case LEG:
                            armor[4] = temp;
                            break;
                        case FEET:
                            armor[5] = temp;
                            break;
                    }
                    maxPoise += temp.getPoise();
                }
            }
        }

        if (textureName != null && !textureName.isEmpty()) {
            entityTexture = new EntityTexture(textureName, weapon != null ? "[Item]" + weapon.getName() : "", armor);
        }
    }

    public void removeStatus(String name) {
        status.remove(name);
    }

    @Override
    public int getWeight() {
        return getCon();
    }

    public List<Skill> getAllSkill() {
        List<Skill> skillLst = new ArrayList<>();
        if (this.getActiveSkill() != null) skillLst.addAll(this.getActiveSkill());

        if (this.getWeapon() != null && this.getWeapon().haveActiveSkill()) {
            skillLst.addAll(this.getWeapon().getActiveSkill());
        }
        return skillLst;
    }

    public static class EntityBuilder    {
        int maxHp;
        int con, dex, intel, str, wis;
        int maxPoise = 0;
        String name;

        EntityTexture texture;

        int spRegen, maxSkillPoint;

        public EntityBuilder(){
        }

        public EntityBuilder maxHp(int amount){
            this.maxHp = amount;
            return this;
        }
        public EntityBuilder con(int amount){
            this.con = amount;
            return this;
        }
        public EntityBuilder dex(int amount){
            this.dex = amount;
            return this;
        }
        public EntityBuilder intel(int amount){
            this.intel = amount;
            return this;
        }
        public EntityBuilder str(int amount){
            this.str = amount;
            return this;
        }
        public EntityBuilder wis(int amount){
            this.wis = amount;
            return this;
        }
        public EntityBuilder skillPoint(int amount){
            this.maxSkillPoint = amount;
            return this;
        }
        public EntityBuilder spRegen(int amount){
            this.spRegen = amount;
            return this;
        }
        public EntityBuilder maxPoise(int amount){
            this.maxPoise = amount;
            return this;
        }
        public EntityBuilder texture(EntityTexture texture){
            this.texture = texture;
            return this;
        }
        public EntityBuilder name(String name){
            this.name = name;
            return this;
        }
        public Entity build() {
            return new Entity(this);
        }
    }
    private Entity(EntityBuilder builder){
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

        load();
    }
    protected Entity(){

    }

    public Entity clone() {
        Entity copy = new Entity();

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
        copy.race = this.race;

        // Strings & Paths
        copy.name = this.name;
        copy.textureName = this.textureName;
        copy.weaponPath = this.weaponPath;
        copy.passivePath = this.passivePath;
        copy.armorPaths = this.armorPaths != null ? this.armorPaths.clone() : null;
        copy.activeSkillPaths = this.activeSkillPaths != null ? this.activeSkillPaths.clone() : null;
        copy.moveSetPath = this.moveSetPath != null ? this.moveSetPath.clone() : null;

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

    public void addMove(String moveName){
        moveSet.add(Main.json.fromJson(Move.class, Gdx.files.internal("Json/Move/" + moveName +".json")));
    }
    public void removeMove(String moveName){
        for(Move m : moveSet){
            if (m.getName().contentEquals(moveName)){
                moveSet.remove(m);
                break;
            }
        }
    }
    public void addSkill(String skillName){
        activeSkill.add(Main.json.fromJson(Skill.class, Gdx.files.internal("Json/Skill/" + skillName +".json")));
    }

    public boolean containSkill(String name) {
        if (activeSkill == null || name == null) return false;

        for (Skill s : activeSkill) {
            if (s != null && name.equals(s.getName())) {
                return true;
            }
        }
        return false;
    }
    public boolean containMove(String name) {
        if (moveSet == null || name == null) return false;

        for (Move s : moveSet) {
            if (s != null && name.equals(s.getName())) {
                return true;
            }
        }
        return false;
    }
}
