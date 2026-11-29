package com.klapt.equipment;

import com.badlogic.gdx.math.MathUtils;
import com.klapt.entity.Entity;
import com.klapt.utilityTool.UtilityTools;

public class EquipmentBehaviour {

    public static int physicalDefCalculate(Entity entity) {
        int def = 0;

        for (var item : entity.getArmor()) {
            if (item != null && checkItemRequire(entity, item)) {
                def += item.getPhysicalDef();
            }
        }

        return MathUtils.clamp(def, 0, 95);
    }

    public static int magicDefCalculate(Entity entity) {
        int mDef = 0;

        for (var item : entity.getArmor()) {
            if (item != null && checkItemRequire(entity, item)) {
                mDef += item.getMagicalDef();
            }
        }

        return MathUtils.clamp(mDef, 0, 95);
    }

    public static int damageCalculate(Entity user) {
        if (user.getWeapon() == null) return UtilityTools.scaleCalculator(user.getStr(), "D");
        Item weapon = user.getWeapon();
        boolean hasRequire = checkItemRequire(user, weapon);

        int bufferedDamage = hasRequire ? weapon.getBaseDamage() : Math.round(weapon.getBaseDamage() * 0.5f);

        int bonusDamage = 0;

        if (hasRequire) {
            if (!weapon.getConScale().contentEquals("--")) {
                bonusDamage += UtilityTools.scaleCalculator(user.getCon(), weapon.getConScale());
            }
            if (!weapon.getDexScale().contentEquals("--")) {
                bonusDamage += UtilityTools.scaleCalculator(user.getDex(), weapon.getDexScale());
            }
            if (!weapon.getIntScale().contentEquals("--")) {
                bonusDamage += UtilityTools.scaleCalculator(user.getIntel(), weapon.getIntScale());
            }
            if (!weapon.getStrScale().contentEquals("--")) {
                bonusDamage += UtilityTools.scaleCalculator(user.getStr(), weapon.getStrScale());
            }
            if (!weapon.getWisScale().contentEquals("--")) {
                bonusDamage += UtilityTools.scaleCalculator(user.getWis(), weapon.getWisScale());
            }
        }

        bufferedDamage += bonusDamage;

        return bufferedDamage;
    }


    public static boolean checkItemRequire(Entity entity, Item item) {
        if (entity == null || item == null) return false;
        return entity.getCon() >= item.getRequiredCon()
            && entity.getDex() >= item.getRequiredDex()
            && entity.getIntel() >= item.getRequiredInt()
            && entity.getStr() >= item.getRequiredStr()
            && entity.getWis() >= item.getRequiredWis();
    }
}

