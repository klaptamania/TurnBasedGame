package com.klapt.manager;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.klapt.main.Main;
import lombok.Getter;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;

public class DialogueManager extends Table{

    private ArrayList<String> lines = new ArrayList<>();
    public String fullLine = "";
    public String line = "";
    public Color color;
    public boolean doneOne = false;
    int current;
    @Getter
    float textTimer = 0;
    int c = 0;

    Label text;

    public DialogueManager() {
        super();
        text = new Label("", Main.getAm().getSkin());
        text.setWrap(true);
        text.setAlignment(Align.topLeft);

        this.add(text).grow().pad(10);
        this.setVisible(false);
    }

    public static ArrayList<String> loadDialog(String filePath) {
        ArrayList<String> container = new ArrayList<>();

        try (BufferedReader br = Gdx.files.internal(filePath).reader(1024, "UTF-8")) {
            String line;
            while ((line = br.readLine()) != null) {
                container.add(line);
            }
        } catch (IOException e) {
            throw new RuntimeException("Cant not read dialogue: " + filePath, e);
        }
        return container;
    }

    public void start(String filePath) {
        lines.clear();
        lines = loadDialog(filePath);

        current = 0;
        c = 0;
        this.setVisible(true);

        fullLine = getCurrentLine();
    }

    public String getCurrentLine() {
        if (current + 1 > lines.size()) {
            this.setVisible(false);
            return null;
        }
        doneOne = false;
        return lines.get(current++);
    }

    public void setBound(float x, float y, float width, float height) {
        if (this.isVisible()) {
            this.setBounds(x, y, width, height);
        }
    }

    @Override
    public void act(float deltaTime) {
        super.act(deltaTime);
        if (!this.isVisible() || fullLine == null) return;

        textTimer += deltaTime;
        if (textTimer >= 0.02f && c < fullLine.length()) {
            textTimer -= 0.02f;
            c++;
            line = fullLine.substring(0, c);
            text.setText(line);
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            if (c < fullLine.length()) {
                c = fullLine.length();
                line = fullLine;
                text.setText(line);
            } else {
                c = 0;
                line = "";
                text.setText("");
                fullLine = getCurrentLine();
            }
        }

        if(fullLine != null && line.contentEquals(fullLine)){
            doneOne = true;
        }
    }
}
