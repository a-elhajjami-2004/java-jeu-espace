package com.javaproject.jeuespace;

import static com.almasb.fxgl.dsl.FXGL.*;
import javafx.util.Duration;

public class Levels {

    public static void level1() {
        // Niveau 1 : 3 fighters simples en ligne
        for (int i = 0; i < 3; i++) {
            spawn("fighter", 150 + i * 120, 50);
        }
    }

    public static void level2() {
        // Niveau 2 : 2 fighters + 2 bombers avec délai
        spawn("fighter", 100, 50);
        spawn("fighter", 400, 50);
        
        runOnce(() -> {
            spawn("bomber", 200, -50);
            spawn("bomber", 350, -50);
        }, Duration.seconds(2));
    }

    public static void level3() {
        // Niveau 3 : Formation en V + bombers retardés
        spawn("fighter", getAppWidth() / 2 - 24, 30);  // Centre
        spawn("fighter", getAppWidth() / 2 - 100, 60); // Gauche
        spawn("fighter", getAppWidth() / 2 + 50, 60);  // Droite
        
        // Bombers qui arrivent plus tard
        for (int i = 0; i < 3; i++) {
            final int index = i;
            runOnce(() -> {
                spawn("bomber", 80 + index * 150, -50);
            }, Duration.seconds(3 + i * 1.5));
        }
    }

    public static void level4() {
        // Niveau 4 : Vague massive - le plus difficile
        // Première vague de fighters
        for (int i = 0; i < 4; i++) {
            spawn("fighter", 50 + i * 130, 40);
        }
        
        // Deuxième vague de bombers
        for (int i = 0; i < 4; i++) {
            final int index = i;
            runOnce(() -> {
                spawn("bomber", 100 + index * 120, -50);
            }, Duration.seconds(2 + i * 0.8));
        }
        
        // Troisième vague finale
        runOnce(() -> {
            spawn("fighter", 150, -50);
            spawn("fighter", 350, -50);
        }, Duration.seconds(6));
    }
}
