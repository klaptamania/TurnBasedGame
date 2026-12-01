package com.klapt.utilityTool;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.klapt.main.Main;

import java.util.HashMap;

public class AnimationHolder {
    public static final HashMap<String, Animation<TextureRegion>> container = new HashMap<>();
    static float frameDuration = 0.155f;
    // Constructor
    public static void loadAllAnimations() {
        // Load Bleed Animation
        container.put("BLEED", new Animation<>(frameDuration, loadFrames("[Sheet]Bleed")));
        container.put("SEVERED_BLEED", new Animation<>(frameDuration, loadFrames("[Sheet]SeveredBleed")));
        container.put("FIRE_BALL", new Animation<>(frameDuration, loadFrames("[Sheet]FireBall")));
        container.put("DODGE", new Animation<>(frameDuration, loadFrames("[Sheet]Dodge")));
        container.put("SELF_HEAL", new Animation<>(frameDuration, loadFrames("[Sheet]SelfHeal")));
        container.put("IGNITED", new Animation<>(frameDuration, loadFrames("[Sheet]Ignited")));
        container.put("THUNDERBOLT", new Animation<>(frameDuration, loadFrames("[Sheet]Thunderbolt")));
        container.put("IAIDO", new Animation<>(frameDuration, loadFrames("[Sheet]Iaido")));
        container.put("REFLECTING", new Animation<>(frameDuration, loadFrames("[Sheet]Reflecting")));
        container.put("REFLECT", new Animation<>(frameDuration, loadFrames("[Sheet]Reflect")));
        container.put("STR_BUFF", new Animation<>(frameDuration, loadFrames("[Sheet]STRBuff")));
        container.put("STR_UN_BUFF", new Animation<>(frameDuration, loadFrames("[Sheet]STRUnBuff")));
        container.put("STR_BUFF_ACTIVATE", new Animation<>(frameDuration, loadFrames("[Sheet]STRBuffActivate")));
        container.put("THRUST", new Animation<>(frameDuration, loadFrames("[Sheet]Thrust")));
        container.put("QUICK_SNAP", new Animation<>(frameDuration, loadFrames("[Sheet]QuickSnap")));
        container.put("REVIVE", new Animation<>(frameDuration, loadFrames("[Sheet]Revive")));
        container.put("STAGGERED", new Animation<>(frameDuration, loadFrames("[Sheet]Staggered")));
        container.put("PENETRATE_ARROW", new Animation<>(frameDuration, loadFrames("[Sheet]PenetrateArrow")));
        container.put("PERFECT_BLOCK", new Animation<>(frameDuration, loadFrames("[Sheet]PerfectBlock")));

//MOVE
        container.put("Straight Punch", new Animation<>(frameDuration, loadFrames("[Sheet]StraightPunch")));
        container.put("Sweep", new Animation<>(frameDuration, loadFrames("[Sheet]Sweep")));
        container.put("Smash", new Animation<>(frameDuration, loadFrames("[Sheet]Smash")));
        container.put("Shooting Arrow", new Animation<>(frameDuration, loadFrames("[Sheet]ShootingArrow")));
        container.put("Waiting", new Animation<>(frameDuration, loadFrames("[Sheet]Waiting")));
        container.put("Block", new Animation<>(frameDuration, loadFrames("[Sheet]Block")));
        container.put("Fireball", new Animation<>(frameDuration, loadFrames("[Sheet]Fireball")));
        container.put("Thunderbolt", new Animation<>(frameDuration, loadFrames("[Sheet]ThunderboltMove")));
    }

    public static Animation<TextureRegion> get(String key) {
        return container.get(key);
    }


    private static TextureRegion[][] getSheet(String fileName){
        return TextureRegion.split(Main.getAm().getTexture(fileName), 64, 64);
    }

    private static TextureRegion[] loadFrames(String sheetName) {
        TextureRegion[][] tmp = getSheet(sheetName);
        TextureRegion[] frames = new TextureRegion[5];

        int index = 0;
        for (int i = 0; i < tmp.length && index < 1; i++) {
            for (int j = 0; j < tmp[i].length && index < 5; j++) {
                frames[index++] = tmp[i][j];
            }
        }
        return frames;
    }
}
