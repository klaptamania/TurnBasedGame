package com.klapt.gameplayStuff;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.klapt.entity.Entity;
import com.klapt.entity.Player;
import com.klapt.factory.EntityFactory;
import com.klapt.main.Main;
import lombok.Getter;


public class CharacterChoosing extends Table {
    Entity trainee;
    Button button;
    boolean isClicked = false;

    float showTimer = 0, endTime = 0;
    int currentLab = 0;
    boolean halfWay = false;

    @Getter
    boolean confirm, reroll, confirmDone;

    Label[] stats = new Label[8];
    String[] statsInfo;
    boolean[] locked = new boolean[8];
    Image img = new Image();

    public CharacterChoosing(Entity trainee){
        if(trainee == null){
            this.setFillParent(true);
            this.setName("SelectionTable");
            button = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Generate"))));
            button.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y){
                    isClicked = true;
                    create();
                }
            });
            this.add(button);
        }else{
            this.setName("InformationTable");
            this.setFillParent(true);
            img = new Image(trainee.getTexture().getTexture());
            img.setSize(100,100);
            img.setVisible(false);

            Group imgHolder = new Group();
            imgHolder.addActor(img);
            imgHolder.setName("Image");

            this.add(imgHolder).size(100,100).padLeft(10);
            Table statsTable = new Table();
            statsTable.setName("StatsTable");
            statsTable.setVisible(false);

            String[] stats = {
                "CON:",
                "DEX:",
                "INT:",
                "WIS:",
                "STR:",
                "SP:",
                "SPRegen:",
                "Poise:"
            };

            statsInfo = new String[]{
                "" + trainee.getCon(),
                "" + trainee.getDex(),
                "" + trainee.getIntel(),
                "" + trainee.getWis(),
                "" + trainee.getStr(),
                "" + trainee.getSkillPoint(),
                "" + trainee.getSpRegen(),
                "" + trainee.getMaxPoise()
            };

            for (int i = 0; i < stats.length; i++) {
                Label lab2 = new Label("00", Main.getAm().getSkin());
                lab2.setVisible(false);
                lab2.setAlignment(Align.center);

                Group labelHolder = new Group();
                labelHolder.setSize(lab2.getPrefWidth(), lab2.getPrefHeight());
                labelHolder.addActor(lab2);

                this.stats[i] = lab2;

                statsTable.add(new Label(stats[i], Main.getAm().getSkin())).left().padBottom(4).minWidth(45).padRight(1);
                float gapBetweenPairs = (i % 2 == 0) ? 15f : 0f;
                statsTable.add(labelHolder).center().padBottom(4).minWidth(20).padRight(gapBetweenPairs).padLeft(15);

                if (i % 2 == 1) statsTable.row();
            }

            this.add(statsTable).row();

            Table buttonTable = new Table();
            buttonTable.setName("ButtonTable");

            this.add(buttonTable).colspan(2).center().padTop(15);
            button = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Confirm"))));
            button.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y){
                    confirm = true;
                    confirmAnimation();
                }
            });

            Button button1 = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Reroll"))));
            button1.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y){
                    reroll = true;
                    reroll();
                }
            });
            buttonTable.add(button).padRight(20);
            buttonTable.add(button1);
        }
    }

    @Override
    public void act(float deltaTime) {
        super.act(deltaTime);

        if(!this.getName().contentEquals("InformationTable")) return;

        for (int i = 0; i < 8; i++) {
            if (!locked[i]) {
                stats[i].setText(MathUtils.random(0, 99));
                if (!stats[i].hasActions()) roll(stats[i]);
            }
        }

        showTimer += deltaTime;
        if(showTimer >= 0.25f && currentLab < 8){
            showTimer -= 0.25f;

            if(!img.isVisible()){
                img.setVisible(true);
                lockStats(img);
                showTimer -= 0.25f;
                for (Label stat : stats) stat.setVisible(true);
                this.findActor("StatsTable").setVisible(true);

                return;
            }

            if (!halfWay) {
                if (currentLab < stats.length) {
                    lockStats(stats[currentLab]);

                    stats[currentLab].setText(statsInfo[currentLab]);
                    locked[currentLab] = true;
                    currentLab += 2;
                }

                if (currentLab >= stats.length) {
                    currentLab = 1;
                    halfWay = true;
                }
            } else if (currentLab < stats.length) {
                lockStats(stats[currentLab]);

                stats[currentLab].setText(statsInfo[currentLab]);
                locked[currentLab] = true;
                currentLab += 2;
            }
        }

    }

    private void lockStats(Actor actor){
        actor.clearActions();
        actor.setPosition(0, 0);
        actor.addAction(Actions.sequence(
            Actions.moveBy(0f, 2f, 0.03f),
            Actions.moveBy(0f, -3f, 0.03f),
            Actions.moveBy(0f, 2f, 0.03f),
            Actions.moveBy(0f, -1f, 0.03f),
            Actions.moveTo(0f, 0f, 0.02f)
        ));
    }

    private void roll(Actor actor){
        actor.clearActions();
        actor.setPosition(0, 0);
        actor.addAction(Actions.sequence(
            Actions.moveBy(0f, 5f, 0.01f),
            Actions.moveBy(0f, -5f, 0.01f),
            Actions.moveBy(0f, 5f, 0.01f),
            Actions.moveBy(0f, -5f, 0.01f),
            Actions.moveTo(0f, 0f, 0.01f)
        ));
    }

    public Entity getEntity(){
        if(reroll) reroll = false;
        return this.trainee;
    }

    private void reroll(){
        create();

        img.setDrawable(new TextureRegionDrawable(new TextureRegion(trainee.getTexture().getTexture())));
        img.setVisible(false);
        img.clearActions();
        statsInfo = new String[]{
            "" + trainee.getCon(),
            "" + trainee.getDex(),
            "" + trainee.getIntel(),
            "" + trainee.getWis(),
            "" + trainee.getStr(),
            "" + trainee.getSkillPoint(),
            "" + trainee.getSpRegen(),
            "" + trainee.getMaxPoise()
        };

        for (int i = 0; i < stats.length; i++) {
            stats[i].clearActions();
            stats[i].setPosition(0, 0);
            stats[i].setText("00");
            stats[i].setVisible(false);

            locked[i] = false;
        }
        showTimer = 0;
        halfWay = false;
        currentLab = 0;
    }

    public void confirmUpdate(float deltaTime, Entity trainee){
        endTime += deltaTime;

        Table statsTable = this.findActor("StatsTable");

        if (statsTable != null) {
            String name = trainee.getName();
            Label nameLabel;
            if(statsTable.findActor("NameLabel") == null) {
                nameLabel = new Label("Name: " + name, Main.getAm().getSkin()); nameLabel.setName("NameLabel");
                nameLabel.setAlignment(Align.left);
                nameLabel.addAction(Actions.sequence(
                    Actions.moveBy(0f, 2f, 0.03f),
                    Actions.moveBy(0f, -3f, 0.03f),
                    Actions.moveBy(0f, 2f, 0.03f),
                    Actions.moveBy(0f, -1f, 0.03f)
                ));
                statsTable.add(nameLabel).padTop(10).left().row();
            }
            if(statsTable.findActor("TownLabel") == null && endTime >= 0.75f){
                Label townLabel = new Label("Town: " + ((Player) trainee).getTown(), Main.getAm().getSkin()); townLabel.setName("TownLabel");

                townLabel.setAlignment(Align.left);
                townLabel.addAction(Actions.sequence(
                    Actions.moveBy(0f, 2f, 0.03f),
                    Actions.moveBy(0f, -3f, 0.03f),
                    Actions.moveBy(0f, 2f, 0.03f),
                    Actions.moveBy(0f, -1f, 0.03f)
                ));

                statsTable.add(townLabel).left().padTop(10);
            }
        }
        if(endTime >= 2f){
            endTime -= 2f;
            confirmDone = true;
        }
    }

    private void confirmAnimation(){
        Table buttonTable = this.findActor("ButtonTable");

        if (buttonTable != null) buttonTable.setVisible(false);

        Table statsTable = this.findActor("StatsTable");
        Cell<?> cell = this.getCell(statsTable);
        if(cell != null){
            cell.size(statsTable.getWidth(), statsTable.getHeight());
            cell.align(Align.left);
            cell.padLeft(0);
        }

        statsTable.clearChildren();
        statsTable.left().top();
    }

    private void create(){
        this.trainee = EntityFactory.generate();
        if(!trainee.containSkill("Penetrate Arrow")){
            trainee.addSkill("PHYSIC_ACTIVE_PenetrateArrow");
        }
        if(!trainee.containMove("Straight Punch")){
            trainee.addMove("Straight_Punch");
        }
        ((Player)trainee).setGold(200);
    }
}
