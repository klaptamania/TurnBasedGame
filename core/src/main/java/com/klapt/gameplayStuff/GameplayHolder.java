package com.klapt.gameplayStuff;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.klapt.entity.Entity;
import com.klapt.entity.EntityTexture;
import com.klapt.entity.Player;
import com.klapt.equipment.Item;
import com.klapt.factory.EntityFactory;
import com.klapt.main.Main;
import com.klapt.main.screen.GameScreen;
import com.klapt.manager.CombatManager;
import com.klapt.utilityTool.Particle;
import lombok.Getter;

@Getter
public class GameplayHolder {
    Stage stage;
    Entity trainee;
    CombatManager cm;
    PlayerTrain pt;
    SpriteBatch batch;

    boolean stageDraw = true;
    protected boolean isPicked = false;

    float[] timer = new float[5];

    public GameplayHolder(SpriteBatch batch){
        this.batch = batch;
        stage = new Stage(new FitViewport(360, 640), batch);

        stage.addActor(new CharacterChoosing(null));
        stage.setDebugAll(true);

        Gdx.input.setInputProcessor(stage);
    }

    //===============RENDER=====================//

    public void update(float deltaTime){
        if(!isPicked){
            if(trainee == null){
                characterGenerating();
            }else{
                confirmCharacter(deltaTime);
            }
            stage.act(deltaTime);
        }else if(stageDraw){
            stage.act(deltaTime);
        }else if (cm != null){
            cm.combatProcessing(deltaTime);
            if(cm.isDone()){
                timer[0] += deltaTime;

                if(timer[0] >= 2f){
                    timer[0] = 0;
                    cm = null;
                    stageDraw = true;
                    pt.visible = true;
                    Gdx.input.setInputProcessor(stage);
                }
            }
        }

        Particle.updateAll();
    }

    //===================DRAW====================//

    public void draw(float deltaTime){
        if (pt != null && stageDraw) {
            stage.getViewport().apply();
            batch.setProjectionMatrix(stage.getCamera().combined);
            pt.draw(stage.getViewport().getWorldWidth(), stage.getViewport().getWorldHeight());
        }

        if (trainee != null && cm != null) {
            cm.drawCombat(deltaTime, batch);
        }

        Particle.drawAll();
    }

    public void drawStage(){
        if(cm != null) cm.drawStage();

        if(!stageDraw) return;
        stage.draw();
    }

    //===============OTHER FUNCTION==================//

    public void resize(int width, int height){
        stage.getViewport().update(width, height, true);
        if(cm != null) cm.resize(width, height);
    }

    protected void startCombat(Entity enemy){
        cm = new CombatManager(GameScreen.vp.getWorldWidth(), GameScreen.vp.getWorldHeight());
        cm.addEntity(false, enemy);
        cm.addEntity(true, trainee.clone());
        stageDraw = false;
    }

    private void characterGenerating()
    {
        CharacterChoosing selectionTable = stage.getRoot().findActor("SelectionTable");

        if (selectionTable != null) {
            Entity selectedEntity = selectionTable.getEntity();
            if (selectedEntity != null) {
                trainee = selectedEntity;
                selectionTable.remove();
            }
        }
    }

    private void confirmCharacter(float deltaTime){
        CharacterChoosing confirm = stage.getRoot().findActor("InformationTable");

        if (confirm == null) {
            stage.addActor(new CharacterChoosing(trainee));
        } else {
            if (confirm.isConfirm()) {
                if (confirm.confirmDone) {
                    isPicked = true;
                    stage.clear();
                    pt = new PlayerTrain(trainee, this);
                } else {
                    confirm.confirmUpdate(deltaTime, trainee);
                }
            } else if (confirm.isReroll()) {
                trainee = confirm.getEntity();
            }
        }
    }
}
