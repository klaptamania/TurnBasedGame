package com.klapt.main;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Json;
import com.klapt.main.screen.GameScreen;
import com.klapt.main.screen.PrologueScreen;
import com.klapt.manager.CombatManager;
import com.klapt.rendering.TextDamageRenderer;
import com.klapt.utilityTool.*;
import lombok.Getter;

@Getter
public class Main extends Game {
    @Getter
    private static SpriteBatch batch;
    @Getter
    private static AssetManager am;
    public static final Json json = new Json();
    @Getter
    private static String lang;
    LaunchConfig cfg;

    public Main(LaunchConfig cfg){
        this.cfg = cfg;
        lang = cfg.lang;
    }

    @Override
    public void create() {
        batch = new SpriteBatch();
        am = AssetManager.getInstance();
        LineDrawer.create();
        AnimationHolder.loadAllAnimations();
        TextDamageRenderer.loadFont(new Color(255, 255, 255, 1));
        json.setIgnoreUnknownFields(true);

        switch(cfg.mode){
            case "Normal":
                setScreen(new PrologueScreen(this));
                break;
            case "Debug":
                setScreen(new GameScreen(this));
                break;
        }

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
        Particle.clearAll();
    }

}
