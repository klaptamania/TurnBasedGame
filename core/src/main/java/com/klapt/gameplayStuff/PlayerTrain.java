package com.klapt.gameplayStuff;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.klapt.entity.Entity;
import com.klapt.entity.EntityBehavior;
import com.klapt.factory.EntityFactory;
import com.klapt.main.Main;
import com.klapt.manager.MoveManager;
import com.klapt.model.TrainingStuff;
import com.klapt.skill.Skill;
import com.klapt.utilityTool.Pattern;
import lombok.Setter;

public class PlayerTrain{
    Entity trainee;
    GameplayHolder gh;
    Button[] actionButton = new Button[4];
    Stage stage;
    Table actionTable, trainingTable, shopTable, adventureTable;

    //Stats Training
    TrainingStuff[] stuffs = new TrainingStuff[5];
    Button[] lesson = new Button[5];
    Texture[] bgTexture = new Texture[2];
    int textureIndex = 0;

    //Shop

    //Adventure
    Button[] adventureButton = new Button[3];

    //Gameplay process
    int process = 100;
    @Setter
    boolean visible = true;

    public PlayerTrain(Entity trainee, GameplayHolder gh){
        this.trainee = trainee;
        this.gh = gh;
        this.stage = gh.getStage();

        bgTexture[0] = Main.getAm().getTexture("[BG]Edgarth");
        bgTexture[1] = Main.getAm().getTexture("[UI]Training");

        createTrainingStuff();
        createLessonTable();
        createTrainTable();
        createShopTable();
        createAdventureTable();
    }

    private void createAdventureTable(){
        adventureTable = new Table();
        adventureTable.setVisible(false);
        adventureTable.setFillParent(true);
        adventureTable.setName("AdventureTable");
        adventureTable.setTouchable(Touchable.childrenOnly);
        adventureTable.center().top().padTop(65);

        adventureButton[0] = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Confirm"))));
        adventureButton[0].setName("Explore");
        adventureButton[0].addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y) {
                explore();
            }
        });



        adventureTable.add(adventureButton[0]);
        stage.addActor(adventureTable);
    }

    private void createShopTable() {
        shopTable = new Table();
    }

    private void createTrainingStuff() {
        String[] stfStr = Main.json.fromJson(Pattern.TrainingStuff.class, Gdx.files.internal("Json/TrainingStuff/ Pattern/HarthPattern.json")).getStuffs();
        stuffs = Pattern.TrainingStuff.getStuff(stfStr);

        for(int i = 0; i < 5; i++){
            if(stuffs[i] == null) continue;

            lesson[i] = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Confirm"))));
            int stuffIndex = i;
            lesson[i].addListener(new ClickListener(){
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    gainStats(stuffs[stuffIndex]);
                    textureIndex = 0;
                }
            });
        }
    }
    private void createLessonTable() {
        trainingTable = new Table();
        trainingTable.setFillParent(true);
        trainingTable.setName("LessonTable");
        trainingTable.setVisible(false);
        trainingTable.setTouchable(Touchable.childrenOnly);
        trainingTable.center().top().padTop(65);

        for(int i = 0; i < lesson.length; i++){
            if(lesson[i] != null){
                String str = switch (stuffs[i].getName()){
                        case "CON" -> "Constitution";
                        case "DEX" -> "Dexterity";
                        case "INT" -> "Intelligent";
                        case "STR" -> "Strength";
                        case "WIS" -> "Wisdom";
                        default -> "NONE";
                    };
                trainingTable.add(new Label(str,Main.getAm().getSkin())).padRight(5).padLeft(20).align(Align.left);
                trainingTable.add(new Label("Level: " + stuffs[i].getLevel(),Main.getAm().getSkin())).padLeft(10).padRight(20).align(Align.left);
                trainingTable.add(lesson[i]).padLeft(10).row();
            }
        }

        stage.addActor(trainingTable);
    }

    private void createTrainTable(){
        actionTable = new Table();
        actionTable.setName("TrainTable");
        actionTable.setFillParent(true);
        actionTable.setTouchable(Touchable.childrenOnly);
        actionTable.defaults().pad(5f).padLeft(20f).padRight(20);

        actionButton[0] = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Confirm"))));
        actionButton[0].setName("TrainButton");

        actionButton[0].addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y) {
                textureIndex = 1;
                turnDown(0);
            }
        });

        actionButton[1] = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Confirm"))));
        actionButton[1].setName("ExploreButton");
        actionButton[1].addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                textureIndex = 1;
                turnDown(1);
            }
        });
        actionButton[2] = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Confirm"))));
        actionButton[2].setName("TrainButton");
        actionButton[3] = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Confirm"))));
        actionButton[3].setName("TrainButton");

        actionTable.center().bottom().padBottom(10);
        actionTable.add(actionButton[0]);
        actionTable.add(actionButton[1]).row();
        actionTable.add(actionButton[2]);
        actionTable.add(actionButton[3]);

        stage.addActor(actionTable);
    }

    private void gainStats(TrainingStuff stuff){
        System.out.printf("%d %d %d %d %d\n", trainee.getCon(), trainee.getDex(), trainee.getWis(), trainee.getStr(), trainee.getIntel());

        switch(stuff.getName()){
            case "CON":
                trainee.setCon(trainee.getCon() + stuff.getAmount());
                break;
            case "DEX":
                trainee.setDex(trainee.getDex() + stuff.getAmount());
                break;
            case "INT":
                trainee.setIntel(trainee.getIntel() + stuff.getAmount());
                break;
            case "WIS":
                trainee.setWis(trainee.getWis() + stuff.getAmount());
                break;
            case "STR":
                trainee.setStr(trainee.getStr() + stuff.getAmount());
                break;
        }
        System.out.printf("%d %d %d %d %d\n", trainee.getCon(), trainee.getDex(), trainee.getWis(), trainee.getStr(), trainee.getIntel());
        process -= stuff.getDecrease();
        trainingTable.setVisible(false);
    }

    private void turnDown(int type){
        switch(type){
            case 0:
                if(trainingTable == null) break;
                if(!trainingTable.isVisible()){
                    trainingTable.setVisible(true);

                    adventureTable.setVisible(false);
                }else{
                    trainingTable.setVisible(false);
                    textureIndex = 0;
                }
                break;
            case 1:
                if(adventureTable == null) break;
                if(!adventureTable.isVisible()){
                    adventureTable.setVisible(true);

                    trainingTable.setVisible(false);
                }else{
                    adventureTable.setVisible(false);
                    textureIndex = 0;
                }
        }
    }

    private void explore(){
        Entity enemy = EntityFactory.generate("Json/Entity/Pattern/Monster/Harth.json");
        if(!trainee.containSkill("Nuclear Magic")){
            trainee.addSkill("ACTIVE_Nuclear_Magic");
        }

        MoveManager.onCDSkill(trainee, 100);
        trainee.clearStatus();
        trainee.resetActionTime();

        gh.startCombat(enemy);

        adventureTable.setVisible(false);
        textureIndex = 0;
        visible = false;
        for(Skill s : trainee.getActiveSkill()){
            System.out.println(s.getName());
        }
    }

    public void draw(float width, float height) {
        if(visible) Main.getBatch().draw(bgTexture[textureIndex], 0, 0, width, height);
    }
}
