package com.klapt.entity;

import com.badlogic.gdx.graphics.Texture;
import com.klapt.equipment.Item;
import com.klapt.main.Main;
import lombok.Getter;

@Getter
public class EntityTexture {
    Texture texture;
    Texture weapon;
    Item[] armor = new Item[6];

    public EntityTexture(String texture, String weaponName, Item[] items) {
        this.texture = Main.getAm().getTexture(texture);

        if(!weaponName.isEmpty()) weapon = Main.getAm().getTexture("[Item]" + weaponName);

        if(items != null) System.arraycopy(items, 0, armor, 0, 6);
    }

    public static void reload(Entity entity){
        EntityTexture thisET = entity.getEntityTexture();
        thisET.texture = entity.getEntityTexture().getTexture();
        thisET.weapon = entity.getWeapon() != null ? entity.getWeapon().getTexture() : null;
        System.arraycopy(entity.getArmor(), 0, thisET.armor, 0, 6);
    }
}
