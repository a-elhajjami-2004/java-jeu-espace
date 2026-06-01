package com.javaproject.jeuespace;

import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import com.almasb.fxgl.app.scene.FXGLMenu;
import com.almasb.fxgl.app.scene.SceneFactory;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.texture.AnimatedTexture;
import com.almasb.fxgl.texture.AnimationChannel;
import javafx.geometry.Point2D;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.io.InputStream;
import java.util.Map;

import static com.almasb.fxgl.dsl.FXGL.*;

public class SpaceGameApp extends GameApplication {

    private Entity player;

    // ── État du jeu ──
    public static int selectedLevel = 1;
    private javafx.scene.Node hpBar;
    private javafx.scene.shape.Rectangle hpInnerBar;

    private int killsInLevel = 0;
    private int killsRequired = 10;
    private com.almasb.fxgl.time.TimerAction spawnTimerAction;
    private boolean gameOver = false;

    // ════════════════════════════════════════════════════════════════════
    //  SETTINGS
    // ════════════════════════════════════════════════════════════════════

    @Override
    protected void initSettings(GameSettings settings) {
        settings.setWidth(640);
        settings.setHeight(360);
        settings.setTitle("Jeu de l'espace");
        settings.setVersion("1.0");
        settings.setMainMenuEnabled(true);
        settings.setSceneFactory(new SceneFactory() {
            @Override
            public FXGLMenu newMainMenu() {
                return new SpaceMainMenu();
            }
        });
    }

    // ════════════════════════════════════════════════════════════════════
    //  INPUT
    // ════════════════════════════════════════════════════════════════════

    @Override
    protected void initInput() {
        // onKey() appelle le callback à chaque frame tant que la touche est enfoncée.
        // Le déplacement réel se fait dans PlayerComponent.onUpdate() via dx/dy.
        onKey(KeyCode.LEFT,  "Move Left",  () -> { if (player != null && player.isActive() && !gameOver) player.getComponent(PlayerComponent.class).moveLeft();  });
        onKey(KeyCode.RIGHT, "Move Right", () -> { if (player != null && player.isActive() && !gameOver) player.getComponent(PlayerComponent.class).moveRight(); });
        onKey(KeyCode.UP,    "Move Up",    () -> { if (player != null && player.isActive() && !gameOver) player.getComponent(PlayerComponent.class).moveUp();    });
        onKey(KeyCode.DOWN,  "Move Down",  () -> { if (player != null && player.isActive() && !gameOver) player.getComponent(PlayerComponent.class).moveDown();  });

        // ZQSD en alternative (layout AZERTY)
        onKey(KeyCode.Q, "Move Left Q",  () -> { if (player != null && player.isActive() && !gameOver) player.getComponent(PlayerComponent.class).moveLeft();  });
        onKey(KeyCode.D, "Move Right D", () -> { if (player != null && player.isActive() && !gameOver) player.getComponent(PlayerComponent.class).moveRight(); });
        onKey(KeyCode.Z, "Move Up Z",    () -> { if (player != null && player.isActive() && !gameOver) player.getComponent(PlayerComponent.class).moveUp();    });
        onKey(KeyCode.S, "Move Down S",  () -> { if (player != null && player.isActive() && !gameOver) player.getComponent(PlayerComponent.class).moveDown();  });

        // Tir : ESPACE ou F
        onKeyDown(KeyCode.SPACE, "Shoot", () -> {
            if (player != null && player.isActive() && !gameOver) {
                spawn("playerProjectile",
                    player.getX() + player.getWidth() / 2.0 - 2,
                    player.getY() - 5);
                SoundManager.playSound("laser.wav");
            }
        });
        onKeyDown(KeyCode.F, "Shoot F", () -> {
            if (player != null && player.isActive() && !gameOver) {
                spawn("playerProjectile",
                    player.getX() + player.getWidth() / 2.0 - 2,
                    player.getY() - 5);
                SoundManager.playSound("laser.wav");
            }
        });
    }

    // ════════════════════════════════════════════════════════════════════
    //  GAME VARS
    // ════════════════════════════════════════════════════════════════════

    @Override
    protected void initGameVars(Map<String, Object> vars) {
        vars.put("score", 0);
        vars.put("hp", 8);
        vars.put("level", selectedLevel);   // Démarre au niveau sélectionné
    }

    // ════════════════════════════════════════════════════════════════════
    //  INIT GAME
    // ════════════════════════════════════════════════════════════════════

    @Override
    protected void initGame() {
        gameOver = false;
        getGameWorld().addEntityFactory(new SpaceEntityFactory());

        initBackground();

        player = spawn("player", getAppWidth() / 2.0 - 24, getAppHeight() - 60);

        SoundManager.loopMusic("background_music.mp3");

        killsInLevel = 0;
        killsRequired = killsForLevel(selectedLevel);

        // Afficher la bannière du niveau sélectionné au démarrage, puis lancer le spawn
        showLevelBanner(selectedLevel, () -> startEnemySpawning());
    }

    // ════════════════════════════════════════════════════════════════════
    //  SYSTÈME DE SPAWN CONTINU DES ENNEMIS
    // ════════════════════════════════════════════════════════════════════

    /**
     * Kills nécessaires pour passer au niveau suivant.
     * Niveau 1=10, Niveau 2=14, Niveau 3=18, Niveau 4=22
     */
    private int killsForLevel(int level) {
        return 6 + level * 4;
    }

    /**
     * Intervalle de spawn selon le niveau.
     * Niveau 1=2.2s, Niveau 2=1.6s, Niveau 3=1.1s, Niveau 4=0.8s
     */
    private double spawnIntervalForLevel(int level) {
        return Math.max(0.8, 2.5 - (level - 1) * 0.55);
    }

    /**
     * Affiche une bannière "NIVEAU X" au centre de l'écran pendant 2 secondes,
     * puis exécute le callback (démarrage du spawn).
     */
    private void showLevelBanner(int levelNum, Runnable onDone) {
        SoundManager.playSound("level_start.wav");

        // Fond semi-transparent
        javafx.scene.shape.Rectangle overlay = new javafx.scene.shape.Rectangle(
                getAppWidth(), 80, Color.web("#000000", 0.65));
        overlay.setTranslateY(getAppHeight() / 2.0 - 40);
        overlay.setMouseTransparent(true);

        // Texte principal
        Text bannerText = new Text("NIVEAU  " + levelNum);
        bannerText.setFont(loadGameFont(52));
        bannerText.setFill(Color.WHITE);
        bannerText.setEffect(new Glow(1.0));
        bannerText.setTranslateX(getAppWidth() / 2.0 - 110);
        bannerText.setTranslateY(getAppHeight() / 2.0 + 18);
        bannerText.setMouseTransparent(true);

        // Sous-titre kills
        Text subText = new Text("Objectif : " + killsForLevel(levelNum) + " ennemis à détruire");
        subText.setFont(loadGameFont(18));
        subText.setFill(Color.web("#aaccff"));
        subText.setTranslateX(getAppWidth() / 2.0 - 120);
        subText.setTranslateY(getAppHeight() / 2.0 + 38);
        subText.setMouseTransparent(true);

        addUINode(overlay);
        addUINode(bannerText);
        addUINode(subText);

        // Disparaît après 2 secondes
        getGameTimer().runOnceAfter(() -> {
            javafx.animation.FadeTransition ft = new javafx.animation.FadeTransition(
                    Duration.seconds(0.4), overlay);
            ft.setToValue(0);
            ft.setOnFinished(e -> {
                removeUINode(overlay);
                removeUINode(bannerText);
                removeUINode(subText);
                onDone.run();
            });
            javafx.animation.FadeTransition ft2 = new javafx.animation.FadeTransition(
                    Duration.seconds(0.4), bannerText);
            ft2.setToValue(0);
            ft2.play();
            javafx.animation.FadeTransition ft3 = new javafx.animation.FadeTransition(
                    Duration.seconds(0.4), subText);
            ft3.setToValue(0);
            ft3.play();
            ft.play();
        }, Duration.seconds(2.0));
    }

    private void startEnemySpawning() {
        if (spawnTimerAction != null) {
            spawnTimerAction.expire();
        }

        double interval = spawnIntervalForLevel(geti("level"));

        spawnTimerAction = getGameTimer().runAtInterval(() -> {
            if (!gameOver) spawnRandomEnemy();
        }, Duration.seconds(interval));
    }

    private void spawnRandomEnemy() {
        double x = 10 + Math.random() * (getAppWidth() - 70);
        if (Math.random() < 0.65) {
            spawn("fighter", x, -60);
        } else {
            spawn("bomber", x, -70);
        }
    }

    // ════════════════════════════════════════════════════════════════════
    //  BACKGROUND ANIMÉ
    // ════════════════════════════════════════════════════════════════════

    private void initBackground() {
        // Fond noir de base (toujours visible)
        javafx.scene.shape.Rectangle blackBg =
                new javafx.scene.shape.Rectangle(getAppWidth(), getAppHeight(), Color.BLACK);
        entityBuilder().view(blackBg).at(0, 0).zIndex(-20).buildAndAttach();

        // Layers animés (spritesheet 9 frames, 640×360 chacune)
        String[] names = {
            "assets/textures/background/Starry background  - Layer 01 - Void.png",
            "assets/textures/background/Starry background  - Layer 02 - Stars.png",
            "assets/textures/background/Starry background  - Layer 03 - Stars.png"
        };
        for (int i = 0; i < names.length; i++) {
            InputStream is = openStream(names[i]);
            if (is == null) continue;
            try {
                Image img = new Image(is);
                if (img.isError()) continue;
                AnimationChannel anim = new AnimationChannel(img, 9, 640, 360,
                    Duration.seconds(1.0), 0, 8);
                AnimatedTexture texture = new AnimatedTexture(anim);
                texture.loop();
                entityBuilder().view(texture).at(0, 0).zIndex(-10 + i).buildAndAttach();
            } catch (Exception e) {
                System.err.println("[BG] Erreur chargement : " + names[i]);
            }
        }
    }

    private InputStream openStream(String path) {
        InputStream is = Thread.currentThread().getContextClassLoader().getResourceAsStream(path);
        if (is != null) return is;
        is = getClass().getClassLoader().getResourceAsStream(path);
        if (is != null) return is;
        is = ClassLoader.getSystemResourceAsStream(path);
        if (is != null) return is;
        is = getClass().getResourceAsStream("/" + path);
        if (is != null) return is;
        // Si le chemin commence par assets/ et n'a pas été trouvé, essayer sans
        if (path.startsWith("assets/")) {
            String sub = path.substring(7);
            is = openStream(sub);
            if (is != null) return is;
        }
        // Si le chemin ne commence pas par assets/, essayer d'ajouter assets/
        if (!path.startsWith("assets/")) {
            is = openStream("assets/" + path);
            if (is != null) return is;
        }
        return null;
    }

    /** Charge la police Jersey10 avec double chemin + fallback Arial. */
    private Font loadGameFont(double size) {
        String[] paths = {
            "assets/fonts/Jersey10-Regular.ttf",
            "assets/ui/fonts/Jersey10-Regular.ttf"
        };
        for (String path : paths) {
            InputStream is = openStream(path);
            if (is != null) {
                Font f = Font.loadFont(is, size);
                if (f != null) return f;
            }
        }
        return Font.font("Arial", size);
    }

    // ════════════════════════════════════════════════════════════════════
    //  COLLISIONS & GAMEPLAY
    // ════════════════════════════════════════════════════════════════════

    @Override
    protected void initPhysics() {

        // ── Laser joueur → Ennemi ──
        onCollisionBegin(EntityType.PLAYER_PROJECTILE, EntityType.ENEMY, (proj, enemy) -> {
            if (!proj.isActive() || !enemy.isActive()) return;

            Point2D pos = enemy.getCenter();
            proj.removeFromWorld();

            HealthComponent hp = enemy.getComponent(HealthComponent.class);
            hp.takeDamage(1);

            // Petit impact visuel à chaque touche
            VisualEffects.sparks(pos.getX(), pos.getY());

            if (hp.isDead()) {
                enemy.removeFromWorld();
                inc("score", 100);
                killsInLevel++;

                // Grosse explosion + texte flottant
                VisualEffects.explosion(pos.getX(), pos.getY());
                VisualEffects.scorePopup("+100", pos);

                // Passer au niveau suivant ?
                if (killsInLevel >= killsRequired) {
                    nextLevel();
                }
            }
        });

        // ── Tir ennemi → Joueur ──
        onCollisionBegin(EntityType.ENEMY_PROJECTILE, EntityType.PLAYER, (proj, playerEnt) -> {
            if (!proj.isActive() || !playerEnt.isActive() || gameOver) return;

            Point2D pos = proj.getCenter();
            proj.removeFromWorld();

            inc("hp", -1);
            VisualEffects.sparks(pos.getX(), pos.getY());
            VisualEffects.playerHit(hpBar);

            if (geti("hp") <= 0) {
                triggerGameOver();
            }
        });

        // ── Ennemi touche directement le joueur (collision corps-à-corps) ──
        onCollisionBegin(EntityType.ENEMY, EntityType.PLAYER, (enemy, playerEnt) -> {
            if (!enemy.isActive() || !playerEnt.isActive() || gameOver) return;

            Point2D pos = enemy.getCenter();
            enemy.removeFromWorld();
            inc("hp", -2); // Double dégât au contact

            VisualEffects.explosion(pos.getX(), pos.getY());
            VisualEffects.playerHit(hpBar);

            if (geti("hp") <= 0) {
                triggerGameOver();
            }
        });

        // ── Laser joueur intercepte tir ennemi ──
        onCollisionBegin(EntityType.PLAYER_PROJECTILE, EntityType.ENEMY_PROJECTILE, (proj, enemyProj) -> {
            if (!proj.isActive() || !enemyProj.isActive()) return;

            Point2D pos = enemyProj.getCenter();
            proj.removeFromWorld();
            enemyProj.removeFromWorld();

            VisualEffects.sparks(pos.getX(), pos.getY());
        });
    }

    // ════════════════════════════════════════════════════════════════════
    //  GAME OVER & VICTOIRE
    // ════════════════════════════════════════════════════════════════════

    private void triggerGameOver() {
        if (gameOver) return;
        gameOver = true;

        if (spawnTimerAction != null) spawnTimerAction.expire();

        if (player != null && player.isActive())
            VisualEffects.explosion(player.getCenter().getX(), player.getCenter().getY());

        SoundManager.stopMusic();
        SoundManager.playSound("game_over.wav");

        // Supprimer tous les ennemis et projectiles
        getGameWorld().getEntitiesByType(
            EntityType.ENEMY, EntityType.PLAYER_PROJECTILE, EntityType.ENEMY_PROJECTILE
        ).forEach(e -> { if (e.isActive()) e.removeFromWorld(); });

        getGameTimer().runOnceAfter(() ->
            showMessage(
                "╔══════════════════════╗\n" +
                "║      GAME OVER       ║\n" +
                "╠══════════════════════╣\n" +
                "║  Score : " + String.format("%06d", geti("score")) + "      ║\n" +
                "║  Niveau atteint : " + geti("level") + "   ║\n" +
                "╚══════════════════════╝",
                () -> getGameController().gotoMainMenu()),
        Duration.seconds(1.2));
    }

    private void triggerVictory() {
        if (gameOver) return;
        gameOver = true;

        if (spawnTimerAction != null) spawnTimerAction.expire();

        SoundManager.stopMusic();
        SoundManager.playSound("level_start.wav");

        getGameTimer().runOnceAfter(() ->
            showMessage(
                "╔══════════════════════╗\n" +
                "║   FÉLICITATIONS !    ║\n" +
                "║  Invasion repoussée  ║\n" +
                "╠══════════════════════╣\n" +
                "║  Score : " + String.format("%06d", geti("score")) + "      ║\n" +
                "║  Tous les niveaux    ║\n" +
                "║  complétés !         ║\n" +
                "╚══════════════════════╝",
                () -> getGameController().gotoMainMenu()),
        Duration.seconds(0.5));
    }

    private void nextLevel() {
        if (gameOver) return;
        if (spawnTimerAction != null) spawnTimerAction.expire();

        int nextLevelNum = geti("level") + 1;

        if (nextLevelNum > 4) {
            triggerVictory();
            return;
        }

        set("level", nextLevelNum);
        killsInLevel = 0;
        killsRequired = killsForLevel(nextLevelNum);

        // Nettoyer l'écran
        getGameWorld().getEntitiesByType(
            EntityType.ENEMY, EntityType.PLAYER_PROJECTILE, EntityType.ENEMY_PROJECTILE
        ).forEach(e -> { if (e.isActive()) e.removeFromWorld(); });

        // Replacer le joueur
        if (player != null && player.isActive())
            player.setPosition(getAppWidth() / 2.0 - 24, getAppHeight() - 60);

        // Afficher la bannière puis relancer le spawn
        showLevelBanner(nextLevelNum, () -> startEnemySpawning());
    }

    // ════════════════════════════════════════════════════════════════════
    //  HUD CYBERPUNK
    // ════════════════════════════════════════════════════════════════════

    @Override
    protected void initUI() {
        javafx.scene.layout.Pane hudContainer = new javafx.scene.layout.Pane();
        hudContainer.setPrefSize(getAppWidth(), 50);

        // Barre de fond semi-transparente
        javafx.scene.shape.Rectangle bg = new javafx.scene.shape.Rectangle(getAppWidth(), 45);
        bg.setFill(Color.web("#060a16", 0.75));
        bg.setStroke(Color.web("#00d4ff", 0.3));
        bg.setStrokeWidth(1);
        bg.setEffect(new DropShadow(6, Color.web("#00d4ff", 0.25)));

        // Label HP
        Text hpLabel = new Text("HULL");
        Font hpFont = loadGameFont(16);
        hpLabel.setFont(hpFont);
        hpLabel.setFill(Color.web("#00d4ff"));
        hpLabel.setTranslateX(12);
        hpLabel.setTranslateY(18);
        hpLabel.setEffect(new Glow(0.6));

        // Barre HP extérieure
        javafx.scene.shape.Rectangle hpOuterBar = new javafx.scene.shape.Rectangle(120, 10);
        hpOuterBar.setFill(Color.web("#101524", 0.8));
        hpOuterBar.setStroke(Color.web("#00d4ff", 0.2));
        hpOuterBar.setStrokeWidth(1);
        hpOuterBar.setTranslateX(50);
        hpOuterBar.setTranslateY(24);

        // Barre HP intérieure
        hpInnerBar = new javafx.scene.shape.Rectangle(120, 10);
        hpInnerBar.setTranslateX(50);
        hpInnerBar.setTranslateY(24);

        javafx.scene.paint.LinearGradient normalGrad = new javafx.scene.paint.LinearGradient(
            0, 0, 1, 0, true, javafx.scene.paint.CycleMethod.NO_CYCLE,
            new javafx.scene.paint.Stop(0, Color.web("#00f0ff")),
            new javafx.scene.paint.Stop(1, Color.web("#0044ff"))
        );
        hpInnerBar.setFill(normalGrad);
        hpInnerBar.setEffect(new DropShadow(8, Color.web("#00f0ff", 0.8)));

        // Listener dynamique sur la barre de vie
        getip("hp").addListener((obs, oldVal, newVal) -> {
            double hpPercent = Math.max(0.0, Math.min(1.0, newVal.doubleValue() / 8.0));
            hpInnerBar.setWidth(120 * hpPercent);
            if (hpPercent < 0.3) {
                hpInnerBar.setFill(Color.web("#ff2200"));
                hpInnerBar.setEffect(new DropShadow(8, Color.web("#ff2200", 0.8)));
            } else if (hpPercent < 0.6) {
                hpInnerBar.setFill(Color.web("#ffaa00"));
                hpInnerBar.setEffect(new DropShadow(8, Color.web("#ffaa00", 0.8)));
            } else {
                hpInnerBar.setFill(normalGrad);
                hpInnerBar.setEffect(new DropShadow(8, Color.web("#00f0ff", 0.8)));
            }
        });

        hpBar = hpInnerBar;

        // Score
        Text scoreText = new Text();
        Font scoreFont = loadGameFont(22);
        scoreText.setFont(scoreFont);
        scoreText.setFill(Color.web("#ffdd00"));
        scoreText.setTranslateX(getAppWidth() - 260);
        scoreText.setTranslateY(28);
        scoreText.setEffect(new Glow(0.6));
        scoreText.textProperty().bind(getip("score").asString("SCORE: %06d"));

        // Level
        Text levelText = new Text();
        Font levelFont = loadGameFont(22);
        levelText.setFont(levelFont);
        levelText.setFill(Color.web("#00ff66"));
        levelText.setTranslateX(getAppWidth() - 110);
        levelText.setTranslateY(28);
        levelText.setEffect(new Glow(0.6));
        levelText.textProperty().bind(getip("level").asString("LVL: %d"));

        // Kills restants
        Text killsText = new Text();
        killsText.setFont(loadGameFont(20));
        killsText.setFill(Color.web("#ff6666"));
        killsText.setTranslateX(getAppWidth() / 2.0 - 40);
        killsText.setTranslateY(28);
        killsText.setEffect(new Glow(0.4));

        // Mettre à jour le compteur de kills via un timer
        getGameTimer().runAtInterval(() -> {
            int remaining = killsRequired - killsInLevel;
            killsText.setText("KILLS: " + killsInLevel + "/" + killsRequired);
        }, Duration.seconds(0.2));

        hudContainer.getChildren().addAll(bg, hpLabel, hpOuterBar, hpInnerBar, scoreText, levelText, killsText);
        addUINode(hudContainer);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
