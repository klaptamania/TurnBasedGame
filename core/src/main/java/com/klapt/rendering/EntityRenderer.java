package com.klapt.rendering;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.klapt.entity.Entity;
import com.klapt.entity.EntityTexture;
import com.klapt.equipment.Item;
import com.klapt.main.screen.GameScreen;
import com.klapt.main.Main;
import com.klapt.skill.Effect;

public class EntityRenderer {
    public static int[] armorOrder = {3, 1, 4, 5, 0, 2};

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

            EntityTexture texture = entity.getTexture();
            if(entity.getTexture() != null) batch.draw(texture.getTexture(), x, y, GameScreen.imageTile, GameScreen.imageTile);

            for(Item i : texture.getArmor()){
                if(i != null){
                    float nerf = y;
                    String textureName = i.getName();
                    if ("Dwarf".equals(entity.getRace())) {
                        switch (i.getPosition()) {
                            case FEET:
                                break;
                            case LEG, SHOULDER:
                                textureName += " Dwarf";
                                break;
                            default:
                                nerf -= 12f;
                                break;
                        }
                    }
                    if(i.getSpecial() == Item.Special.TALL){

                        batch.draw(Main.getAm().getTexture(textureName), x, nerf, GameScreen.imageTile, GameScreen.imageTile * 2);
                        continue;
                    }
                    batch.draw(Main.getAm().getTexture(textureName), x, nerf, GameScreen.imageTile, GameScreen.imageTile);
                }
            }

            if(texture.getWeapon() != null) {
                float nerfY = y, nerfX = x;
                if("Dwarf".equals(entity.getRace())){
                    nerfY -= 10;
                    nerfX -= 2;
                }
                batch.draw(texture.getWeapon(), nerfX, nerfY, GameScreen.imageTile, GameScreen.imageTile);
            }


            if(batch.getColor() != Color.WHITE) batch.setColor(Color.WHITE);


            drawHealthBar(batch, entity);
        }
    }

    public static Stack getAllTexture(Entity entity){
        Stack stack = new Stack();
        stack.setTouchable(Touchable.disabled);

        EntityTexture texture = entity.getTexture();

        stack.add(new Image(texture.getTexture()));

        for(int a : armorOrder){
            Item i = entity.getArmor()[a];
            if(i != null){
                float topPad = 0f;
                float bottomPad = 0f;
                TextureRegion region = new TextureRegion(i.getTexture());
                if ("Dwarf".equals(entity.getRace())) {
                    switch (i.getPosition()) {
                        case FEET:
                            break;
                        case LEG, SHOULDER:
                            region = new TextureRegion(Main.getAm().getTexture(i.getName() + " Dwarf"));
                            break;
                        default:
                            topPad += 24f;
                            bottomPad = -24f;
                            break;
                    }
                }
                Container<Image> tallWrapper = new Container<>(new Image(region));

                if(i.getSpecial() == Item.Special.TALL){
                    topPad = -(GameScreen.imageTile * 2);
                    bottomPad = 0f;

                    if ("Dwarf".equals(entity.getRace())) {
                        topPad += 24f;
                        bottomPad = -24f;
                    }
                }
                tallWrapper.fill().padTop(topPad).padBottom(bottomPad);
                stack.add(tallWrapper);
            }
        }

        if (texture.getWeapon() != null) {
            if("Dwarf".contentEquals(entity.getRace())){
                Image img = new Image(texture.getWeapon());
                Container<Image> wrapper = new Container<>(img);
                wrapper.fill().padBottom(-20).padTop(20).padLeft(-4).padRight(4);
                stack.add(wrapper);
            }else{
                stack.add(new Image(texture.getWeapon()));
            }
        }

        return stack;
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
