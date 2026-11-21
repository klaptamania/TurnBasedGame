package com.klapt.main.lwjgl3;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;
import com.klapt.main.LaunchConfig;
import com.klapt.main.Main;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

/** Launches the desktop (LWJGL3) application. */
public class Lwjgl3Launcher {
    public static void main(String[] args) {
        if (StartupHelper.startNewJvmIfRequired()) return; // This handles macOS support and helps on Windows.
        createApplication();
    }

    private static Lwjgl3Application createApplication() {
        LaunchConfig cfg = loadOrCreateConfig();

        Lwjgl3ApplicationConfiguration configuration = new Lwjgl3ApplicationConfiguration();
        configuration.setTitle(cfg.title);
        configuration.useVsync(cfg.vsync);
        configuration.setForegroundFPS(cfg.fps);

        if (cfg.fullscreen) {
            configuration.setFullscreenMode(Lwjgl3ApplicationConfiguration.getDisplayMode());
        } else {
            configuration.setWindowedMode(cfg.width, cfg.height);
        }
        return new Lwjgl3Application(new Main(cfg), configuration);
    }
    private static LaunchConfig loadOrCreateConfig() {
        File file = new File("config.json");
        Json json = new Json();
        json.setOutputType(JsonWriter.OutputType.json);

        if (!file.exists()) {
            LaunchConfig defaultCfg = new LaunchConfig();
            try (FileWriter writer = new FileWriter(file)) {
                writer.write(json.prettyPrint(defaultCfg));
            } catch (Exception e) {
                e.printStackTrace();
            }
            return defaultCfg;
        }

        try (FileReader reader = new FileReader(file)) {
            return json.fromJson(LaunchConfig.class, reader);
        } catch (Exception e) {
            e.printStackTrace();
            return new LaunchConfig();
        }
    }

    private static Lwjgl3ApplicationConfiguration getDefaultConfiguration() {
        Lwjgl3ApplicationConfiguration configuration = new Lwjgl3ApplicationConfiguration();
        configuration.setTitle("Dicve");
        //// Vsync limits the frames per second to what your hardware can display, and helps eliminate
        //// gameplayStuff tearing. This setting doesn't always work on Linux, so the line after is a safeguard.
        configuration.useVsync(true);
        //// Limits FPS to the refresh rate of the currently active monitor, plus 1 to try to match fractional
        //// refresh rates. The Vsync setting above should limit the actual FPS to match the monitor.
        configuration.setForegroundFPS(Lwjgl3ApplicationConfiguration.getDisplayMode().refreshRate + 1);
        //// If you remove the above line and set Vsync to false, you can get unlimited FPS, which can be
        //// useful for testing performance, but can also be very stressful to some hardware.
        //// You may also need to configure GPU drivers to fully disable Vsync; this can cause gameplayStuff tearing.

        configuration.setWindowedMode(720, 1280);
        //// You can change these files; they are in lwjgl3/src/main/resources/ .
        //// They can also be loaded from the root of assets/ .
        configuration.setWindowIcon("libgdx128.png", "libgdx64.png", "libgdx32.png", "libgdx16.png");

        //// This could improve compatibility with Windows machines with buggy OpenGL drivers, Macs
        //// with Apple Silicon that have to emulate compatibility with OpenGL anyway, and more.
        //// This uses the dependency `com.badlogicgames.gdx:gdx-lwjgl3-angle` to function.
        //// You would need to add this line to lwjgl3/build.gradle , below the dependency on `gdx-backend-lwjgl3`:
        ////     implementation "com.badlogicgames.gdx:gdx-lwjgl3-angle:$gdxVersion"
        //// You can choose to add the following line and the mentioned dependency if you want; they
        //// are not intended for games that use GL30 (which is compatibility with OpenGL ES 3.0).
        //// Know that it might not work well in some cases.
//        configuration.setOpenGLEmulation(Lwjgl3ApplicationConfiguration.GLEmulation.ANGLE_GLES20, 0, 0);

        return configuration;
    }
}
