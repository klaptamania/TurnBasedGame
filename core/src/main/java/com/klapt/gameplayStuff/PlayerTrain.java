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
import com.klapt.main.Main;
import com.klapt.model.TrainingStuff;
import com.klapt.utilityTool.Pattern;

public class PlayerTrain{
    Entity trainee;
    Button[] trainButton = new Button[4];
    Stage stage;
    Table actionTable, trainingTable;

    TrainingStuff[] stuffs = new TrainingStuff[5];
    Button[] lesson = new Button[5];
    Texture[] bgTexture = new Texture[2];
    int textureIndex = 0;

    //Gameplay process
    int process = 100;

    public PlayerTrain(Entity trainee, Stage stage){
        this.trainee = trainee;
        this.stage = stage;

        bgTexture[0] = Main.getAm().getTexture("[BG]Edgarth");
        bgTexture[1] = Main.getAm().getTexture("[UI]Training");

        createTrainingStuff();
        createLessonTable();
        createTrainTable();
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

        trainButton[0] = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Confirm"))));
        trainButton[0].setName("TrainButton");

        trainButton[0].addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y) {
                turnDown();
                textureIndex++;
            }
        });

        trainButton[1] = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Confirm"))));
        trainButton[1].setName("TrainButton");
        trainButton[2] = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Confirm"))));
        trainButton[2].setName("TrainButton");
        trainButton[3] = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Confirm"))));
        trainButton[3].setName("TrainButton");

        actionTable.center().bottom().padBottom(10);
        actionTable.add(trainButton[0]);
        actionTable.add(trainButton[1]).row();
        actionTable.add(trainButton[2]);
        actionTable.add(trainButton[3]);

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
        setVisible(true);
    }

    private void turnDown(){
        setVisible(false);
    }

    private void setVisible(boolean visible) {
        if (actionTable != null) {
            actionTable.setVisible(visible);
        }
        if(trainingTable != null){
            trainingTable.setVisible(!visible);
        }
    }

    public void draw(float width, float height) {
        Main.getBatch().draw(bgTexture[textureIndex], 0, 0, width, height);
    }
}
