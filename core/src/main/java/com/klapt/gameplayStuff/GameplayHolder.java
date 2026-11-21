package com.klapt.gameplayStuff;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.klapt.entity.Entity;
import com.klapt.main.Main;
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

    protected boolean isPicked = false;

    public GameplayHolder(SpriteBatch batch){
        stage = new Stage(new FitViewport(360, 640));
        this.batch = batch;

        stage.addActor(new CharacterChoosing(null));

        Gdx.input.setInputProcessor(stage);
    }

    //===============RENDER=====================//

    public void update(float deltaTime){
        if(!isPicked || cm == null){
            if(trainee == null){
                characterGenerating();
            }else{
                confirmCharacter(deltaTime);
            }
            stage.act(deltaTime);
        }else{

        }

        Particle.updateAll();
    }

    //===================DRAW====================//

    public void draw(float deltaTime){
        if(trainee != null){
//            this.batch.draw(trainee.getTexture().getTexture(), 300, 300);
            if(cm != null) cm.drawCombat(deltaTime, Main.getBatch());
        }

        if(pt != null) pt.draw(stage.getViewport().getWorldWidth(), stage.getViewport().getWorldHeight());

        Particle.drawAll();
    }

    public void drawStage(){
        stage.draw();
        if(cm != null) cm.drawStage();
    }

    //===============OTHER FUNCTION==================//

    public void resize(int width, int height){
        stage.getViewport().update(width, height, true);
        if(cm != null) cm.resize(width, height);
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
        if(isPicked){
//            cm = new CombatManager(GameScreen.vp.getWorldWidth(), GameScreen.vp.getWorldHeight());
//            cm.addEntity(false, "Json/Entity/Sample/Archer.json");
//            cm.addEntity(true, trainee.clone());

            if(pt == null) pt = new PlayerTrain(trainee, stage);
        }else{
            CharacterChoosing confirm = stage.getRoot().findActor("InformationTable");

            if(confirm == null) {
                stage.addActor(new CharacterChoosing(trainee));
            }else{
                if(confirm.isConfirm()){
                    if(confirm.confirmDone){
                        isPicked = true;
                        stage.clear();
                    }else{
                        confirm.confirmUpdate(deltaTime, trainee);
                    }
                }else if(confirm.isReroll()){
                    trainee = confirm.getEntity();
                }
            }
        }
    }
}
