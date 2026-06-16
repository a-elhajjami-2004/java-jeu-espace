package com.javaproject.jeuespace;

import static com.almasb.fxgl.dsl.FXGL.*;
import javafx.util.Duration;

public class Levels {

    // Variables pour gérer les vagues continues
    private static com.almasb.fxgl.time.TimerAction waveTimer;
    private static int currentWave = 0;
    private static int maxWaves = 10; // Nombre de vagues par niveau

    public static void startLevel(int level) {
        currentWave = 0;
        stopCurrentLevel(); // Arrêter les vagues précédentes
        
        switch (level) {
            case 1: startLevel1Waves(); break;
            case 2: startLevel2Waves(); break;
            case 3: startLevel3Waves(); break;
            case 4: startLevel4Waves(); break;
        }
    }

    public static void stopCurrentLevel() {
        if (waveTimer != null) {
            waveTimer.expire();
            waveTimer = null;
        }
        currentWave = 0;
    }

    // ═══════════════════════════════════════════════════════════════════
    //  NIVEAU 1 : Vagues de Fighters simples
    // ═══════════════════════════════════════════════════════════════════
    
    private static void startLevel1Waves() {
        spawnLevel1Wave();
        
        // Programmer les vagues suivantes toutes les 8 secondes
        waveTimer = getGameTimer().runAtInterval(() -> {
            currentWave++;
            if (currentWave < maxWaves) {
                spawnLevel1Wave();
            }
        }, Duration.seconds(8.0));
    }
    
    private static void spawnLevel1Wave() {
        // Vague simple : 2-3 fighters
        int numFighters = 2 + (int)(Math.random() * 2); // 2 ou 3
        
        for (int i = 0; i < numFighters; i++) {
            final int index = i;
            runOnce(() -> {
                double x = 100 + index * 150 + Math.random() * 50;
                spawn("fighter", x, -50);
            }, Duration.seconds(i * 1.0));
        }
    }

    // ═══════════════════════════════════════════════════════════════════
    //  NIVEAU 2 : Fighters + Bombers
    // ═══════════════════════════════════════════════════════════════════
    
    private static void startLevel2Waves() {
        spawnLevel2Wave();
        
        waveTimer = getGameTimer().runAtInterval(() -> {
            currentWave++;
            if (currentWave < maxWaves) {
                spawnLevel2Wave();
            }
        }, Duration.seconds(7.0));
    }
    
    private static void spawnLevel2Wave() {
        // Vague mixte : 2 fighters + 1 bomber
        spawn("fighter", 120, -50);
        spawn("fighter", 380, -50);
        
        runOnce(() -> {
            spawn("bomber", 250, -50);
        }, Duration.seconds(2.0));
    }

    // ═══════════════════════════════════════════════════════════════════
    //  NIVEAU 3 : Formations plus complexes
    // ═══════════════════════════════════════════════════════════════════
    
    private static void startLevel3Waves() {
        spawnLevel3Wave();
        
        waveTimer = getGameTimer().runAtInterval(() -> {
            currentWave++;
            if (currentWave < maxWaves) {
                spawnLevel3Wave();
            }
        }, Duration.seconds(6.0));
    }
    
    private static void spawnLevel3Wave() {
        // Formation en V + bombers
        spawn("fighter", getAppWidth() / 2 - 24, -30);  // Centre
        spawn("fighter", getAppWidth() / 2 - 100, -60); // Gauche
        spawn("fighter", getAppWidth() / 2 + 50, -60);  // Droite
        
        // Bombers qui arrivent plus tard
        runOnce(() -> {
            spawn("bomber", 100, -50);
            spawn("bomber", 400, -50);
        }, Duration.seconds(3.0));
    }

    // ═══════════════════════════════════════════════════════════════════
    //  NIVEAU 4 : Vagues massives
    // ═══════════════════════════════════════════════════════════════════
    
    private static void startLevel4Waves() {
        spawnLevel4Wave();
        
        waveTimer = getGameTimer().runAtInterval(() -> {
            currentWave++;
            if (currentWave < maxWaves) {
                spawnLevel4Wave();
            }
        }, Duration.seconds(5.0));
    }
    
    private static void spawnLevel4Wave() {
        // Vague massive : 4 fighters + 2 bombers
        for (int i = 0; i < 4; i++) {
            final int index = i;
            runOnce(() -> {
                spawn("fighter", 80 + index * 120, -50);
            }, Duration.seconds(index * 0.5));
        }
        
        // Bombers plus tard
        runOnce(() -> {
            spawn("bomber", 150, -50);
            spawn("bomber", 350, -50);
        }, Duration.seconds(2.5));
    }

    // ═══════════════════════════════════════════════════════════════════
    //  MÉTHODES UTILITAIRES
    // ═══════════════════════════════════════════════════════════════════
    
    public static int getCurrentWave() {
        return currentWave + 1; // +1 pour affichage (commence à 1 au lieu de 0)
    }
    
    public static int getMaxWaves() {
        return maxWaves;
    }
}
