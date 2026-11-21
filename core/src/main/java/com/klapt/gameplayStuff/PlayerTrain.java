package com.klapt.gameplayStuff;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.klapt.entity.Entity;
import com.klapt.main.Main;
import com.klapt.model.TrainingStuff;

public class PlayerTrain{
    Entity trainee;
    Button[] trainButton = new Button[4];
    Stage stage;
    Table trainButtonTable, lessonTable;

    TrainingStuff[] stuffs = new TrainingStuff[5];
    Button[] lesson = new Button[5];
    Texture bgTexture;

    //Gameplay process
    int process = 100;

    public PlayerTrain(Entity trainee, Stage stage){
        this.trainee = trainee;
        this.stage = stage;

        bgTexture = Main.getAm().getTexture("[BG]Edgarth");

        createTrainingStuff();
        createLessonTable();
        createTrainTable();
    }

    private void createTrainingStuff() {
        for(int i = 0; i < 5; i++){
            String path = "Json/TrainingStuff/";

            path += switch (i){
                case 0 -> "Constitution";
                case 1 -> "Dexterity";
                case 2 -> "Intelligent";
                case 3 -> "Strength";
                case 4 -> "Wisdom";
                default -> throw new IllegalStateException("Unexpected value: " + i);
            };
            path += ".json";

            stuffs[i] = Main.json.fromJson(TrainingStuff.class, Gdx.files.internal(path));

            lesson[i] = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Confirm"))));
            int stuffIndex = i;
            lesson[i].addListener(new ClickListener(){
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    gainStats(stuffs[stuffIndex]);
                }
            });
        }
    }
    private void createLessonTable() {
        lessonTable = new Table();
        lessonTable.setFillParent(true);
        lessonTable.setVisible(false);
        lessonTable.setName("LessonTable");
        lessonTable.setTouchable(Touchable.childrenOnly);
        lessonTable.center().bottom().padBottom(10);

        lessonTable.add(lesson[0]);
        lessonTable.add(lesson[1]);
        lessonTable.add(lesson[2]);
        lessonTable.row();
        lessonTable.add(lesson[3]);
        lessonTable.add(lesson[4]);

        stage.addActor(lessonTable);
    }

    private void createTrainTable(){
        trainButtonTable = new Table();
        trainButtonTable.setName("TrainTable");
        trainButtonTable.setFillParent(true);
        trainButtonTable.setTouchable(Touchable.childrenOnly);
        trainButtonTable.defaults().pad(5f).padLeft(20f).padRight(20);

        trainButton[0] = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Confirm"))));
        trainButton[0].setName("TrainButton");

        trainButton[0].addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y) {
                turnDown();
            }
        });

        trainButton[1] = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Confirm"))));
        trainButton[1].setName("TrainButton");
        trainButton[2] = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Confirm"))));
        trainButton[2].setName("TrainButton");
        trainButton[3] = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Confirm"))));
        trainButton[3].setName("TrainButton");

        trainButtonTable.center().bottom().padBottom(10);
        trainButtonTable.add(trainButton[0]);
        trainButtonTable.add(trainButton[1]);
        trainButtonTable.row();
        trainButtonTable.add(trainButton[2]);
        trainButtonTable.add(trainButton[3]);

        stage.addActor(trainButtonTable);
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
        if (trainButtonTable != null) {
            trainButtonTable.setVisible(visible);
        }
        if(lessonTable != null){
            lessonTable.setVisible(!visible);
        }
    }

    public void draw(float width, float height) {
        Main.getBatch().draw(bgTexture, 0, 0, width, height);
    }
}
