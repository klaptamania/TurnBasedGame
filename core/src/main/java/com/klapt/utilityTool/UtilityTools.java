package com.klapt.utilityTool;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.MathUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;

public class UtilityTools {
    public static String getRandomStringFromJson(String filePath){
        ArrayList<String> container = new ArrayList<>();

        try (BufferedReader br = Gdx.files.internal(filePath).reader(1024, "UTF-8")) {
            String line;
            while ((line = br.readLine()) != null) {
                container.add(line);
            }
        } catch (IOException e) {
            throw new RuntimeException("Cant not read file: " + filePath, e);
        }
        return container.get(MathUtils.random(0, container.size() - 1));
    }
}
