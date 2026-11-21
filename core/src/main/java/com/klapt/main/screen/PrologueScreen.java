package com.klapt.main.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.klapt.main.Main;
import com.klapt.manager.DialogueManager;

public class PrologueScreen implements Screen {

    protected OrthographicCamera cam;
    protected Viewport vp;

    Stage stage;
    DialogueManager prologueDialog;

    Texture[] textures = new Texture[3];
    int index = 0;
    Image img;
    Main main;
    String fileText;

    public PrologueScreen(Main main) {
        this.main = main;
        fileText = "Text/Prologue" + Main.getLang() +".txt";

        cam = new OrthographicCamera();
        vp = new FitViewport(360, 640, cam);

        textures[0] = Main.getAm().getTexture("[Prologue]First");
        textures[1] = Main.getAm().getTexture("[Prologue]Second");
        textures[2] = Main.getAm().getTexture("[Prologue]Third");

        stage = new Stage(vp, Main.getBatch());

        prologueDialog = new DialogueManager();
        prologueDialog.start(fileText);

        img = new Image(textures[0]);
        img.setDrawable(new TextureRegionDrawable(textures[index++]));
        img.setScaling(Scaling.fit);

        Table rootTable = new Table();
        rootTable.setFillParent(true);

        rootTable.bottom().center();
        rootTable.add(img).width(350).row();
        rootTable.add(prologueDialog).width(350).height(250);

        stage.addActor(rootTable);
    }
    @Override
    public void show() {
    }

    @Override
    public void render(float deltaTime) {
        update(deltaTime);
        draw();
    }

    @Override
    public void resize(int width, int height) {
        vp.update(width, height,true);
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
        stage.dispose();
    }

    private void update(float deltaTime){
        if(prologueDialog.doneOne && Gdx.input.isKeyJustPressed(Input.Keys.SPACE)){
            if(index + 1 <= 3){
                img.setDrawable(new TextureRegionDrawable(textures[index++]));
            }else{
                main.setScreen(new GameScreen(main));
                this.dispose();
            }
        }
        stage.act(deltaTime);
    }

    private void draw(){
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.draw();
    }
}
