package com.klapt.main;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.klapt.gameplayStuff.GameplayHolder;
import com.klapt.manager.CombatManager;
import com.klapt.rendering.EffectRenderer;
import com.klapt.rendering.MoveRendering;
import com.klapt.rendering.TextDamageRenderer;
import com.klapt.skill.Effect;
import com.klapt.utilityTool.AnimationHolder;
import com.klapt.utilityTool.LineDrawer;

public class GameScreen implements Screen {
    public static final int imageTile = 78;
    protected OrthographicCamera cam;
    public static Viewport vp;
    SpriteBatch batch;
    private final GameplayHolder gHolder;

    public GameScreen(Main main) {
        batch = main.getBatch();
        gHolder = new GameplayHolder(batch);
        cam = new OrthographicCamera();
        vp = new FitViewport(360, 640, cam);
    }

    @Override
    public void show() {
        cam.position.set(vp.getWorldWidth() / 2f, vp.getWorldHeight() / 2f, 0);
    }

    @Override
    public void render(float delta) {
        update(delta);
        draw(delta);
    }

    @Override
    public void resize(int width, int height) {
        vp.update(width, height, true);
        gHolder.resize(width, height);
    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void hide() {

    }

    @Override
    public void dispose() {
    }

    //=========================DRAW=================================//

    private void draw(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        cam.update();
        batch.setProjectionMatrix(cam.combined);

        batch.begin();

        gHolder.draw(delta);

        batch.end();

        gHolder.drawStage();

        LineDrawer.render(delta, cam.combined);
    }

    //==========================RENDER================================//

    private void update(float deltaTime) {

        gHolder.update(deltaTime);
    }

    //=========================Extra Function==========================//

}
