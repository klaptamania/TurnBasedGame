package com.klapt.gameplayStuff;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.klapt.entity.Entity;
import com.klapt.factory.EntityFactory;
import com.klapt.main.Main;
import lombok.Getter;


public class CharacterChoosing extends Table {
    Button button;
    boolean isClicked = false;

    @Getter
    boolean confirm, reroll;

    public CharacterChoosing(Entity trainee){
        if(trainee == null){
            this.setFillParent(true);
            this.setName("SelectionTable");
            button = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Generate"))));
            button.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y){
                    isClicked = true;
                }
            });
            this.add(button);
        }else{
            this.setName("InformationTable");
            this.setFillParent(true);

            this.add(new Image(trainee.getTexture().getTexture())).size(100,100).padLeft(60);
            Table statsTable = new Table();
            String[] stats = {
                "CON: " + trainee.getCon(),
                "DEX: " + trainee.getDex(),
                "INT: " + trainee.getIntel(),
                "WIS: " + trainee.getWis(),
                "STR: " + trainee.getStr(),
                "SP: " + trainee.getSkillPoint(),
                "SP Regen: " + trainee.getSpRegen(),
                "Poise: " + trainee.getMaxPoise()
            };

            for (int i = 0; i < stats.length; i++) {
                statsTable.add(new Label(stats[i], Main.getAm().getSkin())).left().padBottom(4).width(120);
                if (i % 2 == 1) statsTable.row();
            }

            this.add(statsTable).row();

            button = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Confirm"))));
            button.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y){
                    confirm = true;
                }
            });

            Button button1 = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Reroll"))));
            button1.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y){
                    reroll = true;
                }
            });
            this.add(button).padTop(15).padLeft(70);
            this.add(button1).padTop(15).padLeft(-30);
        }
    }

    public CharacterChoosing(){
        this(null);
    }

    public Entity getEntity(){
        if(!isClicked) return null;

        return EntityFactory.generate(0);
    }

}
