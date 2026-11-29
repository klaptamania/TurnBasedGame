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
    static float scaleConverter(String scale) {
        return switch (scale) {
            case "S" -> 0.80f; // Max stat (999) ~800 dmg
            case "A+" -> 0.70f; // Max stat (999) ~700 dmg
            case "A" -> 0.60f; // Max stat (999) ~600 dmg
            case "A-" -> 0.52f; // Max stat (999) ~520 dmg
            case "B+" -> 0.44f; // Max stat (999) ~440 dmg
            case "B" -> 0.36f; // Max stat (999) ~360 dmg
            case "B-" -> 0.28f; // Max stat (999) ~280 dmg
            case "C+" -> 0.21f; // Max stat (999) ~210 dmg
            case "C" -> 0.15f; // Max stat (999) ~150 dmg
            case "C-" -> 0.09f; // Max stat (999) ~90 dmg
            case "D" -> 0.04f; // Max stat (999) ~40 dmg

            default -> 0;
        };
    }

    public static int scaleCalculator(int value, String scale) {
        return Math.round(value * scaleConverter(scale));
    }
}
