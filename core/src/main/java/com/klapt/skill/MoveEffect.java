package com.klapt.skill;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.klapt.entity.Entity;
import com.klapt.main.GameScreen;
import com.klapt.utilityTool.AnimationHolder;

public class MoveEffect extends Effect {

    private final Entity owner;
    private Entity.State lastState;

    public MoveEffect(float x, float y, String type, Entity owner) {
        super(x, y, type);
        this.owner = owner;
        this.lastState = owner.getCurrentState();
    }

    @Override
    public void update(float deltaTime) {
        if (finished) return;

        Entity.State currentState = owner.getCurrentState();

        if (lastState == Entity.State.CASTING && currentState == Entity.State.RECOVERY) {
            stateTime = 0f;
        }
        lastState = currentState;

        stateTime += deltaTime;
    }

    @Override
    public void updateByHand(float time) {
        update(time);
    }

    @Override
    public void draw(SpriteBatch batch) {
        Animation<TextureRegion> anim = AnimationHolder.get(type);
        if (anim == null) {
            finished = true;
            return;
        }

        TextureRegion[] frames = anim.getKeyFrames();
        if (frames.length < 5) {
            super.draw(batch);
            return;
        }

        TextureRegion currentFrame = null;
        float frameDuration = anim.getFrameDuration();

        if (owner.isThisState(Entity.State.CASTING)) {

            int frameIdx = (int) (stateTime / frameDuration);

            frameIdx = Math.min(frameIdx, 2);
            currentFrame = frames[frameIdx];

        } else if (owner.isThisState(Entity.State.RECOVERY)) {

            int frameIdx = 2 + (int) (stateTime / frameDuration);
            if (frameIdx >= frames.length) {
                frameIdx = frames.length - 1;
                finished = true;
            }
            currentFrame = frames[frameIdx];

        } else {

            finished = true;
            return;
        }

        if (currentFrame != null) {
            batch.draw(currentFrame, x, y, GameScreen.imageTile, GameScreen.imageTile);
        }
    }
}
