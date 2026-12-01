package com.klapt.rendering;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.klapt.entity.Entity;
import com.klapt.entity.EntityTexture;
import com.klapt.equipment.Item;
import com.klapt.main.screen.GameScreen;
import com.klapt.main.Main;
import com.klapt.skill.Effect;

import java.util.Arrays;

public class EntityRenderer {
    public static int[] armorOrder = {4, 3, 1, 5, 0, 2};

    private static Texture drawBackCloak(Item[] items, SpriteBatch batch, boolean isDwarf, float x, float y, float width, float height){
        for(Item i : items){
            if(i == null) continue;
            if(i.hasSpecial(Item.Special.CLOAK)){
                String textureName = isDwarf ? i.getName() + " Dwarf" : i.getName();
                Texture texture = Main.getAm().getTexture("[Item]" + textureName + " Back");

                batch.draw(texture, x, y, width, height);

                texture = Main.getAm().getTexture("[Item]" + textureName);
                return texture;
            }
        }
        return null;
    }

    private static void drawArmorTexture(Item[] items, SpriteBatch batch, float x, float y, float width, float height, boolean isDwarf){
        for(int a : armorOrder){
            Item i = items[a];
            if(i != null && !i.hasSpecial(Item.Special.CLOAK)){
                Texture texture = i.getTexture();
                float X = x, Y = y;

                if(isDwarf){
                    float scaleX = width / 64f;
                    float scaleY = height / 64f;

                    if(i.getPosition() == Item.Position.ARM) {
                        X += 0 * scaleX; Y += -8 * scaleY;
                    }else if(i.getPosition() == Item.Position.HEAD){
                        X += 0 * scaleX; Y += -7 * scaleY;
                    }else if(i.getPosition() == Item.Position.SHOULDER) {
                        X += 0 * scaleX; Y += -6 * scaleY;
                    }else if(i.getPosition() == Item.Position.FEET || i.getPosition() == Item.Position.LEG || i.getPosition() == Item.Position.BODY) {
                        texture = Main.getAm().getTexture("[Item]" + i.getName() + " Dwarf");
                    }
                }

                if(i.hasSpecial(Item.Special.TALL)) height *= 2;

                batch.draw(texture, X, Y, width, height);
            }
        }
    }

    public static void draw(SpriteBatch batch, Entity entity, float x, float y, float deltaTime){
        if(!entity.isAlive()){
            batch.draw(Main.getAm().getTexture("Bone"), x, y, GameScreen.imageTile, GameScreen.imageTile);
        }else{
            if(entity.isBeingHit()){
                entity.addHurtCounter(deltaTime);
                x += MathUtils.random(-10,10);

                if(entity.getHurtCounter() >= 0.25f){
                    entity.addHurtCounter(-0.25f);
                    entity.setBeingHit(false);
                }
            }
            Item[] insideArmor = entity.getInsideArmor();
            Item[] outsideArmor = entity.getArmor();

            boolean isDwarf = "Dwarf".equals(entity.getRace());

            // Draw back weapon
            EntityTexture texture = entity.getTexture();
            float scaleX = (float) GameScreen.imageTile / 64;
            float scaleY = (float) GameScreen.imageTile / 64;

            if(texture.getWeapon() != null){
                float nerfY = y, nerfX = x;
                if(isDwarf){
                    nerfY -= 8 * scaleY;
                    nerfX -= 1 * scaleX;
                }

                TextureRegion backTexture = new TextureRegion(texture.getWeapon(), 0, 0, 24, 64);
                batch.draw(backTexture, nerfX, nerfY, GameScreen.imageTile * 0.375f, GameScreen.imageTile);
            }

            // Draw back cloak
            Texture cloak = drawBackCloak(insideArmor, batch, isDwarf, x, y, GameScreen.imageTile, GameScreen.imageTile);
            if (cloak == null) cloak = drawBackCloak(outsideArmor, batch, isDwarf, x, y, GameScreen.imageTile, GameScreen.imageTile);

            // Draw entity
            if(entity.getTexture() != null) batch.draw(texture.getTexture(), x, y, GameScreen.imageTile, GameScreen.imageTile);

            // Draw Armor
            drawArmorTexture(insideArmor, batch, x, y, GameScreen.imageTile, GameScreen.imageTile, isDwarf);
            drawArmorTexture(outsideArmor, batch, x, y, GameScreen.imageTile, GameScreen.imageTile, isDwarf);

            //Draw cloak
            if(cloak != null) batch.draw(cloak, x, y, GameScreen.imageTile, GameScreen.imageTile);

            //Draw front weapon

            if(texture.getWeapon() != null) {
                float nerfY = y, nerfX = x;
                if(isDwarf){
                    nerfY -= 8 * scaleY;
                    nerfX -= 1 * scaleX;
                }

                TextureRegion frontTexture = new TextureRegion(texture.getWeapon(), 24, 0, 40, 64);
                batch.draw(frontTexture, nerfX + GameScreen.imageTile * 0.375f, nerfY, GameScreen.imageTile * 0.625f, GameScreen.imageTile);
            }

            if(batch.getColor() != Color.WHITE) batch.setColor(Color.WHITE);

            drawHealthBar(batch, entity);
        }
    }

    private static Texture searchBack(Item[] items, Group group, float width, float height, boolean isDwarf){
        for(Item i : items){
            if(i == null) continue;
            if(i.hasSpecial(Item.Special.CLOAK)){
                String textureName = isDwarf ? i.getName() + " Dwarf" : i.getName();
                Texture texture = Main.getAm().getTexture("[Item]" + textureName + " Back");

                group.addActor(addImage(texture, width, height));
                texture = Main.getAm().getTexture("[Item]" + textureName);
                return texture;
            }
        }
        return null;
    }

    private static Image addImage(String name, float width, float height){
        return addImage(Main.getAm().getTexture(name), width, height);
    }
    private static Image addImage(Texture texture, float width, float height){
        Image img = new Image(texture);
        img.setSize(width,height);
        return img;
    }

    private static void addArmorTexture(Item[] items, Group group, float width, float height, boolean isDwarf){
        for(int a : armorOrder){
            Item i = items[a];
            if(i != null && !i.hasSpecial(Item.Special.CLOAK)){
                float heightH = height;
                if(i.hasSpecial(Item.Special.TALL)){
                    heightH *= 2;
                }
                Image img = addImage(i.getTexture(), width, heightH);

                if(isDwarf){
                    float scaleX = width / 64f;
                    float scaleY = height / 64f;
                    float x = 0, y = 0;

                    if(i.getPosition() == Item.Position.ARM || i.getPosition() == Item.Position.HEAD) {
                        x = 0; y = -8;
                    }else if(i.getPosition() == Item.Position.SHOULDER) {
                        x = 0; y = -6;
                    }else if(i.getPosition() == Item.Position.FEET || i.getPosition() == Item.Position.LEG || i.getPosition() == Item.Position.BODY) {
                        img = addImage("[Item]" + i.getName() + " Dwarf", width, height);
                    }
                    img.setPosition(x * scaleX, y * scaleY);

                }

                group.addActor(img);
            }
        }
    }

    public static Group getAllTexture(Entity entity,float width, float height){
        Group group = new Group();
        group.setTouchable(Touchable.disabled);
        group.setSize(width,height);

        Item[] insideArmor = entity.getInsideArmor();
        Item[] armor = entity.getArmor();

        float scaleX = width / 64;
        float scaleY = height / 64;

        boolean isDwarf = "Dwarf".contentEquals(entity.getRace());

        // Draw cloak's back
        Texture cloak = searchBack(insideArmor, group, width, height, isDwarf);
        if (cloak == null) cloak = searchBack(armor, group, width, height, isDwarf);

        //Draw entity
        EntityTexture texture = entity.getTexture();
        Texture weapon = texture.getWeapon();

        //Back Weapon
        if(weapon != null){
            float x = 0, y = 0;
            if(isDwarf){
                x = -1; y = -8;
            }

            x *= scaleX;
            y *= scaleY;

            TextureRegion backTexture = new TextureRegion(weapon, 0, 0, 24, 64);

            Image leftImg = new Image(backTexture);
            leftImg.setSize(width * 0.375f, height);
            leftImg.setPosition(x, y);
            group.addActor(leftImg);
        }

        Image character = new Image(texture.getTexture());
        character.setSize(width,height);
        group.addActor(character);

        addArmorTexture(insideArmor, group, width, height, isDwarf);
        addArmorTexture(armor, group, width, height, isDwarf);

        if(cloak != null){
            group.addActor(addImage(cloak, width, height));
        }

        if (weapon != null) {
            float x = 0, y = 0;
            if(isDwarf){
                x = -1; y = -8;
            }

            x *= scaleX;
            y *= scaleY;

            TextureRegion frontTexture = new TextureRegion(weapon, 24, 0, 40, 64);

            Image leftImg = new Image(frontTexture);
            leftImg.setSize(width * 0.625f, height);
            leftImg.setPosition(width * 0.375f + x, y);
            group.addActor(leftImg);
        }

        return group;
    }

    public static void drawHealthBar(SpriteBatch batch, Entity entity){
        float barWidth = GameScreen.imageTile / 2f;
        float barHeight = 42;

        float hpPercent = MathUtils.clamp((float) entity.getHp() / entity.getMaxHp(), 0f, 1f);

        float currentX = entity.getX() + barWidth /2f;

        batch.draw(Main.getAm().getTexture("HealthGrayBar"), currentX, entity.getY() - 25, barWidth, barHeight);
        batch.draw(Main.getAm().getTexture("HealthBar"), currentX, entity.getY() - 25, barWidth * hpPercent, barHeight);

    }

    public static void dodgeAnimation(Entity entity) { EffectRenderer.effectsAnim.add(new Effect(entity.getX() , entity.getY(), "DODGE"));}

}
