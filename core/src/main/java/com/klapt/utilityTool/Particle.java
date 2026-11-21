package com.klapt.utilityTool;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.klapt.main.Main;
import com.klapt.main.screen.GameScreen;

import java.util.ArrayList;
import java.util.List;

public class Particle {
    protected Vector2 position, velocity;
    protected boolean isAlive = true;
    protected float lifeTime, maxLifeTime, size;
    protected Texture texture;

    private static final List<Particle> particleList = new ArrayList<>();

    public Particle(){
    }

    public Particle(float x, float y, Vector2 velocity, Texture texture, float size, float lifeTime){
        this.velocity = velocity;
        position = new Vector2(x,y);
        this.texture = texture;
        this.lifeTime = lifeTime;
        maxLifeTime = lifeTime;
        this.size = size;
    }

    public void update(){
        if(texture != null){
            float deltaTime = Gdx.graphics.getDeltaTime();
            lifeTime -= deltaTime;

            position.mulAdd(velocity, deltaTime);

            float damping = (float) Math.pow(0.05f, deltaTime);
            velocity.scl(damping);

            if(lifeTime <= 0){
                isAlive = false;
            }
        }
    }

    public static void updateAll(){
        for(int i = particleList.size() - 1; i >= 0; i--){
            Particle p = particleList.get(i);
            p.update();
            if(!p.isAlive) particleList.remove(i);
        }
    }

    public void draw(SpriteBatch batch){
        if(texture != null){
            float alpha = lifeTime / maxLifeTime;

            batch.setColor(1, 1, 1, alpha);

            batch.draw(
                texture,
                position.x - size / 2f,
                position.y - size / 2f,
                size,
                size
            );

            batch.setColor(Color.WHITE);
        }
    }

    public static void drawAll(){
        if (particleList.isEmpty()) return;

        for (Particle p : particleList) {
            if (p.isAlive) p.draw(Main.getBatch());
        }
        Main.getBatch().setColor(Color.WHITE);
    }

    public static void clearAll() {
        particleList.clear();
    }

    public static void create(float radius, float x, float y, String textureName, int number, int maxSpeed, float lifeTime){
        create(radius, x, y, textureName, number, maxSpeed, lifeTime, GameScreen.imageTile);
    }

    public static void create(float radius, float x, float y, String textureName, int number, int maxSpeed, float lifeTime, float size){
        for(int i = 0; i <= number; i++){

            float angle = MathUtils.random(0, 360);
            float speed = MathUtils.random(15f, maxSpeed);

            Vector2 vel = new Vector2(MathUtils.cosDeg(angle), MathUtils.sinDeg(angle)).scl(speed);

            float dist = MathUtils.random(0f, radius / 2f);

            Vector2 offset = new Vector2(MathUtils.cosDeg(angle), MathUtils.sinDeg(angle)).scl(dist);

            particleList.add(new Particle(x + offset.x,y + offset.y, vel,Main.getAm().getTexture(textureName),size,lifeTime));
        }
    }
    public static void create(float radius, float x, float y,Texture texture, int number, int maxSpeed, float lifeTime, float size){
        for(int i = 0; i <= number; i++){

            float angle = MathUtils.random(0, 360);
            float speed = MathUtils.random(15f, maxSpeed);

            Vector2 vel = new Vector2(MathUtils.cosDeg(angle), MathUtils.sinDeg(angle)).scl(speed);

            float dist = MathUtils.random(0f, radius / 2f);

            Vector2 offset = new Vector2(MathUtils.cosDeg(angle), MathUtils.sinDeg(angle)).scl(dist);

            particleList.add(new Particle(x + offset.x,y + offset.y, vel, texture,size,lifeTime));
        }
    }
}
