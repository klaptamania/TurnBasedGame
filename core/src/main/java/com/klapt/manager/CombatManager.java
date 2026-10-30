package com.klapt.manager;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.klapt.entity.Enemy;
import com.klapt.entity.Entity;
import com.klapt.entity.EntityBehavior;
import com.klapt.factory.EntityFactory;
import com.klapt.main.GameScreen;
import com.klapt.main.Main;
import com.klapt.movement.Move;
import com.klapt.rendering.EntityRenderer;
import com.klapt.rendering.MoveRendering;
import com.klapt.skill.MoveEffect;
import com.klapt.skill.Skill;
import com.klapt.utilityTool.QuickGacha;

import java.util.ArrayList;
import java.util.List;


public class CombatManager {

    Entity player;
    Entity opponent;
    Entity firstTake, secondTake;
    boolean isTurnPrepared = false;
    Stage stage;
    float delayedProcessing = 0;
    boolean progress1 = false, progress2 = false;
    boolean both = false;
    CombatState currentState = CombatState.START_TURN;
    float width, height;

    Table actionTimeTable;
    Label pTimeLabel, oTimeLabel;
    Label pStateLabel, oStateLabel;

    public CombatManager(float width, float height) {
        this.width = width;
        this.height = height;


        stage = new Stage(new FitViewport(width, height));
        stage.setDebugAll(true);

        Skin skin = Main.getAm().getSkin();

        pTimeLabel = new Label("Player: 0.00", skin);
        oTimeLabel = new Label("Opponent: 0.00", skin);
        pStateLabel = new Label("IDLE", skin);
        oStateLabel = new Label("IDLE", skin);

        actionTimeTable = new Table();
        actionTimeTable.setFillParent(true);
        actionTimeTable.top().right().pad(10);

        actionTimeTable.add(pTimeLabel).right().padRight(20);
        actionTimeTable.add(new Label("|", skin));
        actionTimeTable.add(oTimeLabel).left();
        actionTimeTable.row().padTop(5);

        actionTimeTable.add(pStateLabel).center();
        actionTimeTable.add(new Label("|", skin));
        actionTimeTable.add(oStateLabel).center();

        stage.addActor(actionTimeTable);

        Gdx.input.setInputProcessor(stage);
        stage.addListener(new ClickListener(Input.Buttons.RIGHT) {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (stage.getRoot().findActor("SkillSelection") != null) {
                    showPlayerUI();
                } else if (stage.getRoot().findActor("MoveSelectionTable") != null) {
                    showPlayerUI();
                }
            }
        });
    }

    public static int getRandomAliveIndex(List<Entity> listed) {
        List<Integer> aliveIndices = new ArrayList<>();
        for (int i = 0; i < listed.size(); i++) {
            if (listed.get(i).isAlive()) aliveIndices.add(i);
        }
        if (aliveIndices.isEmpty()) return -1;
        return aliveIndices.get(MathUtils.random(0, aliveIndices.size() - 1));
    }

    public void addEntity(boolean isAlly, String filePath) {
        Entity currentEntity = EntityFactory.getEntityFromJson(filePath, 1, isAlly);

        float divided = width / (2);

        if (isAlly) {
            divided -= 50f;
        } else divided += 50f;

        currentEntity.setX(divided - (GameScreen.imageTile / 2f));
        currentEntity.setY(isAlly ? 250 : 400);

        if (isAlly) {
            player = currentEntity;
            player.setName("Player");
        } else opponent = currentEntity;

        System.out.printf("%s have %d HP!\n", currentEntity.getName(), currentEntity.getHp());

    }

    private void reduceCooldown(float time, Move pException, Move oException) {
        MoveManager.onCDSkill(player, time, pException);
        MoveManager.onCDSkill(opponent, time, oException);
    }

    private void updateLabelText() {
        if (pTimeLabel != null && player != null && opponent != null) {
            pTimeLabel.setText(String.format("Player: %.2f", player.getActionTime()));
            oTimeLabel.setText(String.format("Opponent: %.2f", opponent.getActionTime()));

            pStateLabel.setText(player.getCurrentState().toString());
            oStateLabel.setText(opponent.getCurrentState().toString());
        }
    }
/*
    private void actionTimeProcessor(float deltaTime) {

//        String pMoveStr = player.getMove();
//        String oMoveStr = opponent.getMove();

        CombatAction pCA = player.getCurrentAction();
        CombatAction oCA = opponent.getCurrentAction();

        if (pCA != null && pCA.getType() == CombatAction.ActionType.MOVE_ACTIVATION) {
            Move pSkillCheck = EntityBehavior.getSkillFromMove(player);
            if (pSkillCheck != null && "Move".equals(pSkillCheck.getType()) && !MoveRendering.effectsAnim.containsKey("P")) {
                MoveRendering.effectsAnim.put("P", new MoveEffect(player.getX(), player.getY(), pSkillCheck.getName(), player));
            }
        }

        if (oCA != null && oCA.getType() == CombatAction.ActionType.MOVE_ACTIVATION) {
            Move oSkillCheck = EntityBehavior.getSkillFromMove(opponent);
            if (oSkillCheck != null && "Move".equals(oSkillCheck.getType()) && !MoveRendering.effectsAnim.containsKey("O")) {
                MoveRendering.effectsAnim.put("O", new MoveEffect(opponent.getX(), opponent.getY(), oSkillCheck.getName(), opponent));
            }
        }

        firstTake = player;
        secondTake = opponent;

        Gdx.app.log("[ATTENTION first]",String.format("Player: %f | Opponent: %f\n", player.getActionTime(), opponent.getActionTime()));
        updateLabelText();
        //Get skill of two
        Move pSkill = null, oSkill = null;
        float pActionTime = player.getActionTime(), oActionTime = opponent.getActionTime();

        if (pActionTime <= 0 && player.getCurrentState() == Entity.State.CASTING) {
            pSkill = EntityBehavior.getSkillFromMove(player);
        }
        if (oActionTime <= 0 && opponent.getCurrentState() == Entity.State.CASTING) {
            oSkill = EntityBehavior.getSkillFromMove(opponent);
        }

        //Get cast time
        float pSCastTime = (pSkill != null) ? pSkill.getSkillCastSpeed() + pActionTime : 0;
        float oSCastTime = (oSkill != null) ? oSkill.getSkillCastSpeed() + oActionTime : 0;

        System.out.printf("[ATTENTION cast Time] Player cast time: %f | Opponent cast time: %f\n", pSCastTime, oSCastTime);

        //Comparing
        if (player.isThisState(Entity.State.CASTING) && opponent.isThisState(Entity.State.CASTING)) {// if both are casting skill at the same time
            if (pSCastTime < oSCastTime) { //if player faster than opponent
                firstTake = player;
                secondTake = opponent;
            } else if (pSCastTime > oSCastTime) { //if player slower than opponent
                firstTake = opponent;
                secondTake = player;
            } else {                            //if both
                if (MathUtils.randomBoolean()) {
                    firstTake = player;
                    secondTake = opponent;
                } else {
                    firstTake = opponent;
                    secondTake = player;
                }

                reduceCooldown(pSCastTime, pSkill, oSkill);

                firstTake.setActionTime((pSkill != null) ? pSkill.getSkillRecoverTime() : 1.0f);
                secondTake.setActionTime(0);

                isTurnPrepared = true;
                return;
            }
        } else {
            // Check if both are recovery
            if (player.isThisState(Entity.State.RECOVERY) && opponent.isThisState(Entity.State.RECOVERY)) {
                float min = Math.min(player.getActionTime(), opponent.getActionTime());
                player.setActionTime(player.getActionTime() - min);
                opponent.setActionTime(opponent.getActionTime() - min);

                if (player.getActionTime() == 0 && opponent.getActionTime() != 0) {
                    currentState = CombatState.START_TURN;
                    player.setCurrentState(Entity.State.IDLE);
                } else if (player.getActionTime() != 0 && opponent.getActionTime() == 0) {
                    currentState = CombatState.ENEMY_THINKING;
                    opponent.setCurrentState(Entity.State.IDLE);
                } else {
                    currentState = CombatState.START_TURN;
                    opponent.setCurrentState(Entity.State.IDLE);
                    player.setCurrentState(Entity.State.IDLE);
                }

                reduceCooldown(min, null, null);

                System.out.printf("[ATTENTION recovery] Player: %f | Opponent: %f\n", player.getActionTime(), opponent.getActionTime());
                updateLabelText();
                return;
            }
            pActionTime = player.getActionTime();
            oActionTime = opponent.getActionTime();

            // Check if opponent recovered while player is still casting
            if (player.isThisState(Entity.State.CASTING) && opponent.isThisState(Entity.State.RECOVERY)) {
                if (pActionTime == 0) {
                    pActionTime = EntityBehavior.getSkillFromMove(player).getSkillCastSpeed();
                }

                if (oActionTime - pActionTime <= 0) {
                    currentState = CombatState.ENEMY_THINKING;
                    player.setActionTime(player.getActionTime() - Math.abs(oActionTime));

                    reduceCooldown(oActionTime, pSkill, oSkill);

                    oActionTime = 0;
                    opponent.setActionTime(oActionTime);
                    opponent.setCurrentState(Entity.State.IDLE);
                    isTurnPrepared = false;
                    Gdx.app.log("[ATTENTION recovered before!]", String.format(" Player: %f | Opponent: %f\n", player.getActionTime(), opponent.getActionTime()));
                    updateLabelText();
                    return;
                }
            }
            // Check if player recovered while opponent is still casting
            if (player.isThisState(Entity.State.RECOVERY) && opponent.isThisState(Entity.State.CASTING)) {
                if (oActionTime == 0) {
                    oActionTime = EntityBehavior.getSkillFromMove(opponent).getSkillCastSpeed();
                }

                if (pActionTime - oActionTime <= 0) {
                    currentState = CombatState.START_TURN;
                    opponent.setActionTime(opponent.getActionTime() - Math.abs(pActionTime));

                    reduceCooldown(pActionTime, pSkill, oSkill);

                    pActionTime = 0;
                    player.setActionTime(pActionTime);
                    player.setCurrentState(Entity.State.IDLE);
                    isTurnPrepared = false;
                    System.out.printf("[ATTENTION recovered before!] Player: %f | Opponent: %f\n", player.getActionTime(), opponent.getActionTime());
                    updateLabelText();
                    return;
                }
            }

            if (player.isThisState(Entity.State.CASTING)) {
                firstTake = player;
                secondTake = opponent;
            }
            if (opponent.isThisState(Entity.State.CASTING)) {
                firstTake = opponent;
                secondTake = player;
            }
        }

        Move fSkill = EntityBehavior.getSkillFromMove(firstTake);
        Move sSkill = EntityBehavior.getSkillFromMove(secondTake);

        if (sSkill != null && fSkill != null) { //reduce action time due to player's cast speed
            System.out.println(sSkill.getName());
            if (secondTake.isThisState(Entity.State.RECOVERY)) {
                secondTake.setActionTime((secondTake.getActionTime()) - (fSkill.getSkillCastSpeed() + firstTake.getActionTime()));
            } else
                secondTake.setActionTime((sSkill.getSkillCastSpeed() + secondTake.getActionTime()) - (fSkill.getSkillCastSpeed() + firstTake.getActionTime()));

            reduceCooldown(fSkill.getSkillCastSpeed() + firstTake.getActionTime(), fSkill, sSkill);
        } else {
            secondTake.setActionTime(0f);
        }

        firstTake.setActionTime((fSkill != null) ? fSkill.getSkillRecoverTime() : 1.0f);

        isTurnPrepared = true;
        System.out.printf("[ATTENTION end] Player: %f %b | Opponent: %f %b\n", player.getActionTime(), player.isThisState(Entity.State.RECOVERY), opponent.getActionTime(), opponent.isThisState(Entity.State.RECOVERY));
        updateLabelText();

    }
*/

    private void actionTimeProcessor(float deltaTime){

        CombatAction pCA = player.getCurrentAction();
        CombatAction oCA = opponent.getCurrentAction();

        if (pCA != null && pCA.getType() == CombatAction.ActionType.MOVE_ACTIVATION) {
            Move pSkillCheck = EntityBehavior.getSkillFromMove(player);
            if (pSkillCheck != null && "Move".equals(pSkillCheck.getType()) && !MoveRendering.effectsAnim.containsKey("P")) {
                MoveRendering.effectsAnim.put("P", new MoveEffect(player.getX(), player.getY(), pSkillCheck.getName(), player));
            }
        }

        if (oCA != null && oCA.getType() == CombatAction.ActionType.MOVE_ACTIVATION) {
            Move oSkillCheck = EntityBehavior.getSkillFromMove(opponent);
            if (oSkillCheck != null && "Move".equals(oSkillCheck.getType()) && !MoveRendering.effectsAnim.containsKey("O")) {
                MoveRendering.effectsAnim.put("O", new MoveEffect(opponent.getX(), opponent.getY(), oSkillCheck.getName(), opponent));
            }
        }

        //Get Skill
        Move pSkill = player.isThisState(Entity.State.CASTING) ? EntityBehavior.getSkillFromMove(player) : null;
        Move oSkill = opponent.isThisState(Entity.State.CASTING) ? EntityBehavior.getSkillFromMove(opponent) : null;

        //Get actionTime
        float pActionTime = player.getActionTime();
        float oActionTime = opponent.getActionTime();

        float pCastSpeed = (pSkill != null) ? pSkill.getSkillCastSpeed() : 0f;
        float oCastSpeed = (oSkill != null) ? oSkill.getSkillCastSpeed() : 0f;

        float pCurrentActionTime = pCastSpeed + pActionTime;
        float oCurrentActionTime = oCastSpeed + oActionTime;

        Gdx.app.log("[CHECKING]", String.format("Player actionTime: %f, Opponent actionTime: %f\nPlayer castingTime: %f, Opponent castingTime: %f\n", pActionTime, oActionTime, pCurrentActionTime, oCurrentActionTime));
        both = false;
        //If both are casting
        if (player.isThisState(Entity.State.CASTING) && opponent.isThisState(Entity.State.CASTING)) {
            if (pCurrentActionTime < oCurrentActionTime) {
                firstTake = player;
                secondTake = opponent;
            } else if (pCurrentActionTime > oCurrentActionTime) {
                firstTake = opponent;
                secondTake = player;
            } else {
                firstTake = MathUtils.randomBoolean() ? player : opponent;
                secondTake = (firstTake == player) ? opponent : player;
                both = true;
                reduceCooldown(pCurrentActionTime, pSkill, oSkill);

                firstTake.setActionTime((pSkill != null) ? pSkill.getSkillRecoverTime() : 1.0f);
                secondTake.setActionTime(0);

                isTurnPrepared = true;
                return;
            }

            Move fSkill = EntityBehavior.getSkillFromMove(firstTake);
            Move sSkill = EntityBehavior.getSkillFromMove(secondTake);

            float fCast = (fSkill != null) ? fSkill.getSkillCastSpeed() : 0f;
            float sCast = (sSkill != null) ? sSkill.getSkillCastSpeed() : 0f;
            float fRecover = (fSkill != null) ? fSkill.getSkillRecoverTime() : 1.0f;

            secondTake.setActionTime((sCast + secondTake.getActionTime()) - (fCast + firstTake.getActionTime()));
            firstTake.setActionTime(fRecover);

            reduceCooldown(fCast + firstTake.getActionTime(), fSkill, sSkill);
            isTurnPrepared = true;
            updateLabelText();
            firstTake.setCurrentState(Entity.State.RECOVERY);
            Gdx.app.log("AFTER ATTACK", String.format("Player actionTime: %f %s, Opponent actionTime: %f %s\n",
                player.getActionTime(),
                player.isThisState(Entity.State.RECOVERY) ? "RECOVER" : "BUSY",
                opponent.getActionTime(),
                opponent.isThisState(Entity.State.RECOVERY) ? "RECOVER" : "BUSY"
            ));

            return;
        }

        //If both are recovery
        if (player.isThisState(Entity.State.RECOVERY) && opponent.isThisState(Entity.State.RECOVERY)) {
            float min = Math.min(pActionTime, oActionTime);
            player.setActionTime(pActionTime - min);
            opponent.setActionTime(oActionTime - min);

            if (player.getActionTime() == 0) {
                player.setCurrentState(Entity.State.IDLE);
                currentState = CombatState.START_TURN;
            }
            if (opponent.getActionTime() == 0) {
                opponent.setCurrentState(Entity.State.IDLE);
                if (currentState != CombatState.START_TURN) currentState = CombatState.ENEMY_THINKING;
            }

            reduceCooldown(min, null, null);
            updateLabelText();
            Gdx.app.log("CHECKING RECOVER", String.format("Player actionTime: %f, Opponent actionTime: %f\n", player.getActionTime(), opponent.getActionTime()));

            return;
        }

        //If player is casting while opponent are recovering
        if (player.isThisState(Entity.State.CASTING) && opponent.isThisState(Entity.State.RECOVERY)) {
            //If opponent recover faster than player casting
            if (oCurrentActionTime <= pCurrentActionTime) {
                player.setActionTime(-oCurrentActionTime);
                opponent.setActionTime(0);
                opponent.setCurrentState(Entity.State.IDLE);
                currentState = CombatState.ENEMY_THINKING;
                reduceCooldown(oCurrentActionTime, pSkill, null);
            } else { //If player casting faster than opponent recover
                firstTake = player;
                secondTake = opponent;
                opponent.setActionTime(oActionTime - pCastSpeed);
                player.setActionTime((pSkill != null) ? pSkill.getSkillRecoverTime() : 1.0f);
                reduceCooldown(pCastSpeed, pSkill, null);
                isTurnPrepared = true;
            }
            Gdx.app.log("CHECKING RECOVER", String.format("Player actionTime: %f, Opponent actionTime: %f\n", player.getActionTime(), opponent.getActionTime()));

            updateLabelText();
            return;
        }
        //If player is recovering while opponent is casting
        if (player.isThisState(Entity.State.RECOVERY) && opponent.isThisState(Entity.State.CASTING)) {
            if (pCurrentActionTime <= oCurrentActionTime) {
                opponent.setActionTime(-pCurrentActionTime);
                player.setActionTime(0);
                player.setCurrentState(Entity.State.IDLE);
                currentState = CombatState.START_TURN;
                reduceCooldown(pCurrentActionTime, null, oSkill);
            } else {
                firstTake = opponent;
                secondTake = player;
                player.setActionTime(pActionTime - oCastSpeed);
                opponent.setActionTime((oSkill != null) ? oSkill.getSkillRecoverTime() : 1.0f);
                reduceCooldown(oCastSpeed, null, oSkill);
                isTurnPrepared = true;
            }
            Gdx.app.log("CHECKING RECOVER", String.format("Player actionTime: %f, Opponent actionTime: %f\n", player.getActionTime(), opponent.getActionTime()));

            updateLabelText();
            return;
        }
    }
    private void executing(Entity first, Entity second, float deltaTime) {
        delayedProcessing += deltaTime;
        if (!progress1) {
            progress1 = true;
            if (first.isThisState(Entity.State.CASTING)) {
                moveProcessing(first);
            }
        }

        if (!progress2 && delayedProcessing >= 0.4f) {
            progress2 = true;
            if (second.isThisState(Entity.State.CASTING) && second.isAlive()) {

                if(second.getCurrentPoise() <= 0){
                    EntityBehavior.breakPoisePenalty(second);
                    Gdx.app.log("POISE BREAK", second.getName() + '\n');
                }else{
                    Move s = EntityBehavior.getSkillFromMove(second);
                    float fullTime = s.getSkillCastSpeed() - second.getActionTime();

                    if (fullTime >= s.getSkillCastNeed()) {
                        moveProcessing(second);
                        second.setActionTime(s.getSkillRecoverTime());
                        Gdx.app.log("SECOND ATTACK", "");
                    }else{
                        second.setCurrentState(Entity.State.RECOVERY);
                        Gdx.app.log("SKILL BREAK", String.format("Player: %f | Opponent: %f\n", player.getActionTime(), opponent.getActionTime()));
                    }
                    second.setCurrentState(Entity.State.RECOVERY);
                }

                updateLabelText();
            }
        }
//
        if (delayedProcessing >= 1f) {
            progress1 = false;
            progress2 = false;

            if (first.getActionTime() == 0 && first.getCurrentState() == Entity.State.RECOVERY) {
                first.setCurrentAction(CombatAction.none());
                first.setCurrentState(Entity.State.IDLE);
            }
            if (second.getActionTime() == 0 && second.getCurrentState() == Entity.State.RECOVERY) {
                second.setCurrentAction(CombatAction.none());
                second.setCurrentState(Entity.State.IDLE);
            }

            delayedProcessing = 0f;
            isTurnPrepared = false;
            currentState = CombatState.CHECK_WIN_LOSE;
        }
    }

    private void overTime() {
        EntityBehavior.statusProcessing(player);
        EntityBehavior.statusProcessing(opponent);

        EntityBehavior.clearingStatus(player);
        EntityBehavior.clearingStatus(opponent);

        EntityBehavior.stunProgress(player);
        EntityBehavior.stunProgress(opponent);

        EntityBehavior.regenSP(player);
        EntityBehavior.regenSP(opponent);

        player.setAlreadyAttack(false);
        opponent.setAlreadyAttack(false);

        player.setCastSkill(false);
        opponent.setCastSkill(false);

        player.setBeingHit(false);
        opponent.setBeingHit(false);

        player.setCurrentPoise(player.getMaxPoise());
        opponent.setCurrentPoise(opponent.getMaxPoise());
    }

    private void moveProcessing(Entity entity) {
        CombatAction action = entity.getCurrentAction();
        switch (action.getType()) {
            case CombatAction.ActionType.MOVE_ACTIVATION:
                if (action.getIndex() < 0) return;
                MoveManager.moveActivation(entity, entity == player ? opponent : player, action.getIndex(), entity == player);
                break;
            case CombatAction.ActionType.SKILL_ACTIVATION:
                if (action.getIndex() < 0) return;
                MoveManager.skillActivation(entity, entity == player ? opponent : player, action.getIndex(), entity == player);
                break;
            case CombatAction.ActionType.WAITING:
                entity.addStatusCondition("STUN", 1);
                break;
        }
        entity.setCurrentAction(CombatAction.none());
    }

    private void opponentThinking() {
        opponent.setAlreadyAttack(false);

        List<Move> moveList = List.of(((Enemy) opponent).getMoves());
        List<Move> activeList = new ArrayList<>();
        for (Move move : moveList) {
            String[] arr = move.getName().split(" ");
            if (arr.length < 2) continue;

            try {
                int index = Integer.parseInt(arr[1]);
                if (arr[0].equals("M") && index < opponent.getMoveSet().size() && !opponent.getMoveSet().get(index).isUsed()) {
                    activeList.add(move);
                } else if (arr[0].equals("S") && index < opponent.getAllSkill().size() && !opponent.getAllSkill().get(index).isUsed()) {
                    activeList.add(move);
                }
            } catch (NumberFormatException ignored) {}
        }

        QuickGacha<Move> moves = new QuickGacha<>(activeList);

        Move move = moves.roll();
        String[] arr = move.getName().split(" ");
        int index = Integer.parseInt(arr[1]);
        switch (arr[0]) {
            case "M":

                opponent.setCurrentAction(new CombatAction(CombatAction.ActionType.MOVE_ACTIVATION, index));

                Gdx.app.log("O MOVE_ACTIVATION", EntityBehavior.getSkillFromMove(opponent).getName());

                break;
            case "S":
                opponent.setCurrentAction(new CombatAction(CombatAction.ActionType.SKILL_ACTIVATION, index));

                Gdx.app.log("O SKILL_ACTIVATION", EntityBehavior.getSkillFromMove(opponent).getName());
                break;
            default:
                opponent.setCurrentAction(new CombatAction(CombatAction.ActionType.WAITING));

                break;
        }
    }

    public void setPlayerMoveSkillAct() {
        clearUI();

        List<Skill> skillLst = player.getAllSkill();

        if (skillLst.isEmpty()) {
            showPlayerUI();
            return;
        }

        stage.addActor(new SkillSelectionTable(player, this));
    }

    public void executeNormalMove() {
        clearUI();

        List<Move> moveSetLst = player.getMoveSet();
        if (moveSetLst.isEmpty()) {
            showPlayerUI();
            return;
        }
        stage.addActor(new MoveSelectionTable(moveSetLst, player, this));
    }

    public void executePlayerSkillActivation() {
        clearUI();
        currentState = CombatState.ENEMY_THINKING;
    }

    public void executePlayerMoveActivation() {
        clearUI();
        currentState = CombatState.ENEMY_THINKING;
    }

    public void showPlayerUI() {
        clearUI();

        stage.addActor(new MoveSetTable(player, this));
    }

    private void clearUI() {
        stage.getRoot().clearChildren();
        stage.addActor(actionTimeTable);
    }

    public void draw(SpriteBatch batch, Texture bg, float deltaTime) {
        batch.draw(bg, 0, 0, width, height);

        EntityRenderer.draw(batch, player, player.getX(), player.getY(), deltaTime);

        EntityRenderer.draw(batch, opponent, opponent.getX(), opponent.getY(), deltaTime);
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public void drawStage() {
        stage.draw();
    }

    public void update(float deltaTime) {
        stage.act(deltaTime);

        if(player == null || opponent == null) return;
        switch (currentState) {
            case START_TURN:
                if (player.isAlive() && opponent.isAlive()) {
                    if (player.containStatus("STUN")) {
                        currentState = CombatState.ENEMY_THINKING;
                        break;
                    }

                    if (player.isThisState(Entity.State.IDLE)) {
                        Gdx.app.log("==========PLAYER===========","");
                        showPlayerUI();
                        player.setCurrentState(Entity.State.CASTING);
                        currentState = CombatState.WAIT_FOR_INPUT;
                    } else currentState = CombatState.ENEMY_THINKING;

                }
                break;
            case WAIT_FOR_INPUT:
                break;
            case ENEMY_THINKING:
                if (opponent.isThisState(Entity.State.IDLE)) {
                    opponentThinking();
                    Gdx.app.log("==========OPPONENT===========","");
                    opponent.setCurrentState(Entity.State.CASTING);
                }

                currentState = CombatState.EXECUTE_ACTION;

                break;
            case EXECUTE_ACTION:
                if (!isTurnPrepared) {
                    actionTimeProcessor(deltaTime);
                }
                if (isTurnPrepared) executing(firstTake, secondTake, deltaTime);

                break;
            case CHECK_WIN_LOSE:
                if (player.getHp() > 0 && opponent.getHp() > 0) {
                    currentState = CombatState.START_TURN;
                    overTime();
                } else {
                    if (player.getHp() <= 0 && player.isAlive()) {
                        player.callOfDeath();
                        System.out.println(player.getName() + " fainted.");
                    }
                    if (opponent.getHp() <= 0 && opponent.isAlive()) {
                        opponent.callOfDeath();
                        System.out.println(opponent.getName() + " fainted.");
                    }
                }
                break;
        }

        if (player != null && player.getCurrentAction() != null && player.getCurrentAction().getType() != CombatAction.ActionType.NONE) {
            MoveRendering.moveAnimationProcessor("P", player.getActionTime());
        }
        if (opponent != null && opponent.getCurrentAction() != null && opponent.getCurrentAction().getType() != CombatAction.ActionType.NONE) {
            MoveRendering.moveAnimationProcessor("O", opponent.getActionTime());
        }

    }

    public enum CombatState {
        START_TURN,
        WAIT_FOR_INPUT,
        ENEMY_THINKING,
        EXECUTE_ACTION,
        CHECK_WIN_LOSE
    }
}
