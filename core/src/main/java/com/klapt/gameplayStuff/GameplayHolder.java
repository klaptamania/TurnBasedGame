package com.klapt.gameplayStuff;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.klapt.entity.Entity;
import com.klapt.main.GameScreen;
import com.klapt.main.Main;
import com.klapt.manager.CombatManager;
import com.klapt.rendering.EffectRenderer;
import com.klapt.rendering.MoveRendering;
import com.klapt.rendering.TextDamageRenderer;
import com.klapt.skill.Effect;
import lombok.Getter;

@Getter
public class GameplayHolder {
    Stage stage;
    Entity trainee;
    CombatManager cm;
    SpriteBatch batch;

    protected boolean isPicked = false;

    public GameplayHolder(SpriteBatch batch){
        stage = new Stage(new FitViewport(360, 640));
        this.batch = batch;

        stage.addActor(new CharacterChoosing());

        Gdx.input.setInputProcessor(stage);
    }

    //===============RENDER=====================//

    public void update(float deltaTime){
        if(!isPicked || cm == null){
            if(trainee == null){
                characterGenerating();
            }else{
                confirmCharacter();
            }
            stage.act(deltaTime);
        }else{
            combatProcessing(deltaTime);
        }
    }

    //===================DRAW====================//

    public void draw(float deltaTime){
        if(trainee != null){
//            this.batch.draw(trainee.getTexture().getTexture(), 300, 300);
            if(cm != null) drawCombat(deltaTime);
        }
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

    private void drawCombat(float delta) {
        cm.draw(batch, Main.getAm().getTexture("BGTemper"), delta);
        TextDamageRenderer.textDrawer(batch);

        effectsAnimationDrawer();
        moveAnimationDrawer();
    }

    private void effectsAnimationDrawer() {
        if (EffectRenderer.effectsAnim.isEmpty()) return;

        for (Effect e : EffectRenderer.effectsAnim) {
            e.draw(batch);
        }
    }

    private void moveAnimationDrawer() {
        if (MoveRendering.effectsAnim.isEmpty()) return;

        for (Effect e : MoveRendering.effectsAnim.values()) {
            e.draw(batch);
        }
    }

    private void combatProcessing(float deltaTime) {
        cm.update(deltaTime);

        TextDamageRenderer.textProcessor(deltaTime);
        TextDamageRenderer.garbageTextProcessor();

        EffectRenderer.effectsAnimationProcessor(deltaTime);
        EffectRenderer.garbageEffectProcessor();

        MoveRendering.garbageMoveProcessor();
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

    private void confirmCharacter(){

        if(isPicked){
            cm = new CombatManager(GameScreen.vp.getWorldWidth(), GameScreen.vp.getWorldHeight());
            cm.addEntity(false, "Json/Entity/Sample/Archer.json");
            cm.addEntity(true, trainee.clone());
        }else{
            CharacterChoosing confirm = stage.getRoot().findActor("InformationTable");

            if(confirm == null) {
                stage.addActor(new CharacterChoosing(trainee));
            }else{
                if(confirm.isConfirm()){
                    isPicked = true;
                    stage.dispose();
                }else if(confirm.isReroll()){
                    trainee = null;
                    confirm.remove();
                    stage.addActor(new CharacterChoosing());
                }
            }
        }
    }
}
