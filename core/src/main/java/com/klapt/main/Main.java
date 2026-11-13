package com.klapt.main;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Json;
import com.klapt.rendering.TextDamageRenderer;
import com.klapt.utilityTool.AnimationHolder;
import com.klapt.utilityTool.AssetManager;
import com.klapt.utilityTool.LineDrawer;
import com.klapt.utilityTool.Pattern;
import lombok.Getter;

@Getter
public class Main extends Game {
    private SpriteBatch batch;
    @Getter
    private static AssetManager am;
    public static final Json json = new Json();


    @Override
    public void create() {
        batch = new SpriteBatch();
        am = AssetManager.getInstance();
        LineDrawer.create();
        AnimationHolder.loadAllAnimations();
        TextDamageRenderer.loadFont(new Color(255, 255, 255, 1));
        json.setIgnoreUnknownFields(true);
        setScreen(new GameScreen(this));
        Pattern.loadAll();
    }

    @Override
    public void render() {
        super.render();
    }

    @Override
    public void dispose() {
        batch.dispose();
        am.dispose();
        LineDrawer.dispose();
    }

}
