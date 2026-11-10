package com.klapt.manager;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.klapt.entity.Entity;
import com.klapt.entity.EntityBehavior;
import com.klapt.main.GameScreen;
import com.klapt.main.Main;

public class MoveSetTable extends Table {
    Button[] button;

    public MoveSetTable(Entity user, CombatManager manager){
        this.bottom();
        this.setFillParent(true);
        this.setName(user.getName() + "SelectMove");
        this.bottom().pad(15);

        button = new Button[4];

        button[0] = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("AttackIcon"))));
        button[0].addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y){
                manager.executeNormalMove();
            }
        });
        button[1] = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("SkillsIcon"))));
        button[1].addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y){
                if(!user.containStatus("SILENCE")){
                    manager.setPlayerMoveSkillAct();
                }else{
                    manager.executeNormalMove();
                }
            }
        });
        button[2] = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("WaitingIcon"))));
        button[2].addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y){
                user.setCurrentAction(new CombatAction(CombatAction.ActionType.WAITING, -1));
                Gdx.app.log("P WAITING","");
                manager.executePlayerMoveActivation();
            }
        });
        button[3] = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("BlockIcon"))));
        button[3].addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y){
                user.setCurrentAction(new CombatAction(CombatAction.ActionType.WAITING, -2));
                Gdx.app.log("P BLOCKING","");
                manager.executePlayerMoveActivation();
            }
        });

        for (Button butt : button) {
            if (butt != null) this.add(butt).size(64, 64).pad(15);
        }
    }
}
