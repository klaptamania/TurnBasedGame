package com.klapt.manager;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.klapt.entity.Enemy;
import com.klapt.entity.Entity;
import com.klapt.entity.EntityBehavior;
import com.klapt.factory.EntityFactory;
import com.klapt.main.screen.GameScreen;
import com.klapt.main.Main;
import com.klapt.model.Status;
import com.klapt.movement.Move;
import com.klapt.rendering.EffectRenderer;
import com.klapt.rendering.EntityRenderer;
import com.klapt.rendering.MoveRendering;
import com.klapt.rendering.TextDamageRenderer;
import com.klapt.skill.Effect;
import com.klapt.skill.MoveEffect;
import com.klapt.skill.Skill;
import com.klapt.utilityTool.QuickGacha;
import lombok.Getter;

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

    @Getter
    boolean isDone = false;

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

    public void addEntity(boolean isAlly, Entity entity){
        float stageWidth = stage.getViewport().getWorldWidth();
        float centerX = stageWidth / 2f + (isAlly ? -50f : 50f);

        entity.setX(centerX - (GameScreen.imageTile / 2f));
        entity.setY(isAlly ? 250 : 400);

        if (isAlly) {
            player = entity;
            player.setName("Player");
        } else {
            opponent = entity;
            if (opponent.getName() == null) opponent.setName("Opponent");
        }

        System.out.printf("%s have %d HP!\n", entity.getName(), entity.getHp());

        Actor invisibleButton = new Actor();
        invisibleButton.setName(entity.getName());
        invisibleButton.setBounds(entity.getX(), entity.getY(),GameScreen.imageTile,GameScreen.imageTile);
        invisibleButton.addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y) {
                showStatusTable(entity);
                Gdx.app.log("Entity_Click",entity.getName());
            }
        });
        stage.addActor(invisibleButton);
    }

    public void addEntity(boolean isAlly, String filePath) {
        Entity currentEntity;
        if(!filePath.isEmpty()) currentEntity = EntityFactory.getEntityFromJson(filePath, 1, isAlly);
        else currentEntity = EntityFactory.generate();

        addEntity(isAlly, currentEntity);
    }
    private void showStatusTable(Entity entity){
        boolean isPlayer = entity == player;
        String name = isPlayer ? "Player Status" : "Opponent Status" ;

        Table statusTable = this.stage.getRoot().findActor(name);
        if(statusTable != null ){
            statusTable.remove();
            return;
        }else {
            if(entity.getStatus() == null || entity.getStatus().isEmpty()) return;

            if(isPlayer && stage.getRoot().findActor("Opponent Status") != null) stage.getRoot().findActor("Opponent Status").remove();
            if(!isPlayer && stage.getRoot().findActor("Player Status") != null) stage.getRoot().findActor("Player Status").remove();

            statusTable = new Table();
            statusTable.setName(name);
            statusTable.setFillParent(true);
            statusTable.setDebug(true);
            statusTable.top().left();
            statusTable.padTop(150f);
            stage.addActor(statusTable);
        }

        for(String statusName : entity.getStatus().keySet()){
            Status status = entity.getStatus().get(statusName);

            String str = "%s : %.2f";
            Label statusLabel = new Label(String.format(str, statusName, status.getDuration()), Main.getAm().getSkin());
            statusTable.add(statusLabel).left();
            statusTable.row();
        }
    }

    private void reduceCooldown(float time) {
        MoveManager.onCDSkill(player, time);
        MoveManager.onCDSkill(opponent, time);
    }

    private void updateLabelText() {
        if (pTimeLabel != null && player != null && opponent != null) {
            float pTime = player.getActionTime();
            float oTime = opponent.getActionTime();

            Move pSkill = EntityBehavior.getSkillFromMove(player);
            Move oSkill = EntityBehavior.getSkillFromMove(opponent);

            float pCastSpeed = (pSkill != null) ? pSkill.getSkillCastSpeed(player) : 0f;
            float oCastSpeed = (oSkill != null) ? oSkill.getSkillCastSpeed(opponent) : 0f;

            float pCurrentActionTime = pCastSpeed + pTime;
            float oCurrentActionTime = oCastSpeed + oTime;

            pTimeLabel.setText(String.format("Player: %.2f", pCurrentActionTime));
            oTimeLabel.setText(String.format("Opponent: %.2f", oCurrentActionTime));

            pStateLabel.setText(player.getCurrentState().toString());
            oStateLabel.setText(opponent.getCurrentState().toString());
        }
    }

    private void actionTimeProcessor(){
        CombatAction pCA = player.getCurrentAction();
        CombatAction oCA = opponent.getCurrentAction();

        if (pCA != null) {
            Move pSkillCheck = EntityBehavior.getSkillFromMove(player);
            if (pSkillCheck != null && !MoveRendering.effectsAnim.containsKey("P")) {
                MoveRendering.effectsAnim.put("P", new MoveEffect(player.getX(), player.getY(), pSkillCheck.getName(), player));
            }
        }

        if (oCA != null) {
            Move oSkillCheck = EntityBehavior.getSkillFromMove(opponent);
            if (oSkillCheck != null && !MoveRendering.effectsAnim.containsKey("O")) {
                MoveRendering.effectsAnim.put("O", new MoveEffect(opponent.getX(), opponent.getY(), oSkillCheck.getName(), opponent));
            }
        }

        //Get Skill
        Move pSkill = player.isThisState(Entity.State.CASTING) ? EntityBehavior.getSkillFromMove(player) : null;
        Move oSkill = opponent.isThisState(Entity.State.CASTING) ? EntityBehavior.getSkillFromMove(opponent) : null;

        //Get actionTime
        float pActionTime = player.getActionTime();
        float oActionTime = opponent.getActionTime();

        float pCastSpeed = (pSkill != null) ? pSkill.getSkillCastSpeed(player) : 0f;
        float oCastSpeed = (oSkill != null) ? oSkill.getSkillCastSpeed(opponent) : 0f;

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
                reduceCooldown(pCurrentActionTime);

                EntityBehavior.statusProcessing(player, pCurrentActionTime);
                EntityBehavior.statusProcessing(opponent, pCurrentActionTime);

                firstTake.setActionTime((pSkill != null) ? pSkill.getSkillRecoverTime(firstTake) : 1.0f);
                secondTake.setActionTime(0);

                isTurnPrepared = true;
                return;
            }

            Move fSkill = EntityBehavior.getSkillFromMove(firstTake);
            Move sSkill = EntityBehavior.getSkillFromMove(secondTake);

            float fCast = (fSkill != null) ? fSkill.getSkillCastSpeed(firstTake) : 0f;
            float sCast = (sSkill != null) ? sSkill.getSkillCastSpeed(secondTake) : 0f;
            float fRecover = (fSkill != null) ? fSkill.getSkillRecoverTime(firstTake) : 1.0f;

            secondTake.setActionTime((sCast + secondTake.getActionTime()) - (fCast + firstTake.getActionTime()));
            firstTake.setActionTime(fRecover);

            reduceCooldown(fCast + firstTake.getActionTime());
            EntityBehavior.statusProcessing(firstTake, fCast + firstTake.getActionTime());
            EntityBehavior.statusProcessing(secondTake, fCast + firstTake.getActionTime());

            isTurnPrepared = true;
            updateLabelText();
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

            reduceCooldown(min);
            EntityBehavior.statusProcessing(firstTake, min);
            EntityBehavior.statusProcessing(secondTake, min);
            updateLabelText();
            Gdx.app.log("CHECKING RECOVER", String.format("Player actionTime: %f, Opponent actionTime: %f\n", player.getActionTime(), opponent.getActionTime()));

            return;
        }

        //If player is casting while opponent are recovering
        if (player.isThisState(Entity.State.CASTING) && opponent.isThisState(Entity.State.RECOVERY)) {
            //If opponent recover faster than player casting
            if (oCurrentActionTime <= pCurrentActionTime) {
                player.setActionTime(pActionTime - oCurrentActionTime);
                opponent.setActionTime(0);
                opponent.setCurrentState(Entity.State.IDLE);
                currentState = CombatState.ENEMY_THINKING;
                reduceCooldown(oCurrentActionTime);
                EntityBehavior.statusProcessing(player, oCurrentActionTime);
                EntityBehavior.statusProcessing(opponent, oCurrentActionTime);
            } else { //If player casting faster than opponent recover
                firstTake = player;
                secondTake = opponent;
                opponent.setActionTime(oActionTime - pCurrentActionTime);
                player.setActionTime((pSkill != null) ? pSkill.getSkillRecoverTime(player) : 1.0f);
                EntityBehavior.statusProcessing(opponent, pCurrentActionTime);
                EntityBehavior.statusProcessing(player, pCurrentActionTime);
                reduceCooldown(pCurrentActionTime);
                isTurnPrepared = true;
            }
            Gdx.app.log("CHECKING RECOVER", String.format("Player actionTime: %f, Opponent actionTime: %f\n", player.getActionTime(), opponent.getActionTime()));

            updateLabelText();
            return;
        }
        //If player is recovering while opponent is casting
        if (player.isThisState(Entity.State.RECOVERY) && opponent.isThisState(Entity.State.CASTING)) {
            if (pCurrentActionTime <= oCurrentActionTime) {
                opponent.setActionTime(oActionTime - pCurrentActionTime);
                player.setActionTime(0);
                player.setCurrentState(Entity.State.IDLE);
                currentState = CombatState.START_TURN;
                reduceCooldown(pCurrentActionTime);
                EntityBehavior.statusProcessing(player, pCurrentActionTime);
                EntityBehavior.statusProcessing(opponent, pCurrentActionTime);
            } else {
                firstTake = opponent;
                secondTake = player;
                player.setActionTime(pActionTime - oCurrentActionTime);
                opponent.setActionTime((oSkill != null) ? oSkill.getSkillRecoverTime(opponent) : 1.0f);
                reduceCooldown(oCurrentActionTime);
                EntityBehavior.statusProcessing(player, oCurrentActionTime);
                EntityBehavior.statusProcessing(opponent, oCurrentActionTime);
                isTurnPrepared = true;
            }
            Gdx.app.log("CHECKING RECOVER", String.format("Player actionTime: %f, Opponent actionTime: %f\n", player.getActionTime(), opponent.getActionTime()));

            updateLabelText();
        }
    }
    private void executing(Entity first, Entity second, float deltaTime) {
        delayedProcessing += deltaTime;
        if (!progress1) {
            progress1 = true;
            if (first.isThisState(Entity.State.CASTING)) {
                Gdx.app.log("ATTACK", "FIRST ATTACK!");
                moveProcessing(first);
                if(second.getCurrentPoise() <= 0) EffectRenderer.effectsAnim.add(new Effect(second.getX(), second.getY(),"STAGGERED"));
                first.setCurrentState(Entity.State.RECOVERY);
            }
        }

        if (!progress2 && delayedProcessing >= 0.4f) {
            progress2 = true;
            if (second.isThisState(Entity.State.CASTING) && second.isAlive()) {
                Move sMove = EntityBehavior.getSkillFromMove(second);
                //Get skill
                Move s = EntityBehavior.getSkillFromMove(second);
                float fullTime = s.getSkillCastSpeed(second) - second.getActionTime();


                if(second.getCurrentPoise() <= 0 && fullTime < s.getSkillCastNeed(second)){
                    EntityBehavior.breakPoisePenalty(second);
                    Gdx.app.log("POISE BREAK", second.getName() + '\n');
                    sMove.startCD();
                }else{
                    if(second.containStatus("SILENCE")){
                        s.startCD();
                        second.setCastSkill(false);
                    }else{
                        System.out.printf("[TEST] Time: %f | CurrentTime: %f\n", s.getSkillCastSpeed(second), fullTime);
                        if (fullTime >= s.getSkillCastNeed(second) && first.getCurrentAction().type()!= CombatAction.ActionType.WAITING) {
                            if(fullTime < s.getSkillCastSpeed(second)){
                                second.setHalfCast(true);
                                second.setHalfCastBonus(fullTime);
                                Gdx.app.log("HALF!",second.getName());
                            }
                            moveProcessing(second);
                            second.setActionTime(s.getSkillRecoverTime(second));
                            second.setCurrentState(Entity.State.RECOVERY);
                            Gdx.app.log("SECOND ATTACK", "");
                        }else{
                            second.setActionTime(second.getActionTime() - s.getSkillCastSpeed(second));
                        }
                    }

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

        player.setHalfCast(false);
        opponent.setHalfCast(false);

        player.setCurrentPoise(player.getMaxPoise());
        opponent.setCurrentPoise(opponent.getMaxPoise());
    }

    private void moveProcessing(Entity entity) {
        CombatAction action = entity.getCurrentAction();
        switch (action.type()) {
            case CombatAction.ActionType.MOVE_ACTIVATION:
                if (action.index() < 0) return;
                MoveManager.moveActivation(entity, entity == player ? opponent : player, action.index(), entity == player);
                break;
            case CombatAction.ActionType.SKILL_ACTIVATION:
                Gdx.app.log("SKILL", EntityBehavior.getSkillFromMove(entity).getName());
                if (action.index() < 0) return;
                MoveManager.skillActivation(entity, entity == player ? opponent : player, action.index(), entity == player);
                break;
            case CombatAction.ActionType.WAITING:
                if(action.index() == -1){
                    break;
                }else if(action.index() == -2){
                    Status status = new Status(Move.getBlockSkill().getCooldown(), 1, null, null);
                    entity.addStatusCondition("Blocking", status);
                }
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
        player.setCurrentState(Entity.State.CASTING);
        currentState = CombatState.ENEMY_THINKING;
    }

    public void executePlayerMoveActivation() {
        clearUI();
        player.setCurrentState(Entity.State.CASTING);
        currentState = CombatState.ENEMY_THINKING;
    }

    public void showPlayerUI() {
        clearUI();

        stage.addActor(new MoveSetTable(player, this));
    }

    private void clearUI() {
        Array<Actor> actors = stage.getActors();

        for (int i = actors.size - 1; i >= 0; i--) {
            Actor actor = actors.get(i);

            if (actor.getName() == null ||
                (!actor.getName().contentEquals(player.getName()) &&
                    !actor.getName().contentEquals(opponent.getName()) &&
                    !actor.getName().contentEquals("Player Status")) &&
                    !actor.getName().contentEquals("Opponent Status")) {
                actor.remove();
            }
        }
        stage.addActor(actionTimeTable);
    }

    public void draw(SpriteBatch batch, Texture bg, float deltaTime) {
        batch.draw(bg, 0, 0, width, height);

        if(player != null) EntityRenderer.draw(batch, player, player.getX(), player.getY(), deltaTime);

        if(opponent != null) EntityRenderer.draw(batch, opponent, opponent.getX(), opponent.getY(), deltaTime);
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
                    actionTimeProcessor();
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
                    isDone = true;
                }
                break;
        }

        if (player != null && player.getCurrentAction() != null) {
            MoveRendering.moveAnimationProcessor("P", deltaTime);
        }
        if (opponent != null && opponent.getCurrentAction() != null) {
            MoveRendering.moveAnimationProcessor("O", deltaTime);
        }

    }

    public void drawCombat(float delta, SpriteBatch batch) {
        draw(batch, Main.getAm().getTexture("BGTemper"), delta);
        TextDamageRenderer.textDrawer(batch);

        effectsAnimationDrawer(batch);
        moveAnimationDrawer(batch);
    }

    private void effectsAnimationDrawer(SpriteBatch batch) {
        if (EffectRenderer.effectsAnim.isEmpty()) return;

        for (Effect e : EffectRenderer.effectsAnim) {
            e.draw(batch);
        }
    }

    private void moveAnimationDrawer(SpriteBatch batch) {
        if (MoveRendering.effectsAnim.isEmpty()) return;

        for (Effect e : MoveRendering.effectsAnim.values()) {
            e.draw(batch);
        }
    }
    public void combatProcessing(float deltaTime) {
        update(deltaTime);

        TextDamageRenderer.textProcessor(deltaTime);
        TextDamageRenderer.garbageTextProcessor();

        EffectRenderer.effectsAnimationProcessor(deltaTime);
        EffectRenderer.garbageEffectProcessor();

        MoveRendering.garbageMoveProcessor();
    }

    public enum CombatState {
        START_TURN,
        WAIT_FOR_INPUT,
        ENEMY_THINKING,
        EXECUTE_ACTION,
        CHECK_WIN_LOSE
    }
}
