package com.klapt.skill;

import com.klapt.entity.Entity;

public class MoveEffect extends Effect {

    private final Entity owner;

    public MoveEffect(float x, float y, String type, Entity owner) {
        super(x, y, type);
        this.owner = owner;
        stateTime = 0.155f;
    }

    @Override
    public void update(float deltaTime) {
        if (finished) return;

        Entity.State currentState = owner.getCurrentState();

        if (currentState == Entity.State.CASTING) {
            if (stateTime <= 3 * 0.155f) {
                stateTime += (deltaTime * 15);
            }

            if(stateTime > 3 * 0.155f) stateTime = 3 * 0.155f;
        } else if (currentState == Entity.State.RECOVERY) {
            if (stateTime <= 5 * 0.155f) {
                stateTime += deltaTime;
            }
        } else {
            stateTime = 5 * 0.155f;
        }
    }

    public void checking() {
        if (owner == null || owner.getCurrentState() == Entity.State.IDLE
            || owner.getCurrentPoise() <= 0 || !owner.isAlive()) {
            finished = true;
        }
    }

    @Override
    public void updateByHand(float time) {
        update(time);
    }
}
