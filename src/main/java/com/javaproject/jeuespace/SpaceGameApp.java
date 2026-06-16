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

    public static int selectedLevel = 1;
    private javafx.scene.Node hpBar;
    private javafx.scene.shape.Rectangle hpInnerBar;

    private int killsInLevel  = 0;
    private int enemiesSpawned = 0;  // Nombre total d'ennemis créés pour ce niveau
    private int enemiesGone = 0;     // Nombre d'ennemis qui ont quitté l'écran ou été tués
    private com.almasb.fxgl.time.TimerAction spawnTimerAction;
    private boolean gameOver = false;
    private boolean levelStarted = false;
    private double levelTimer = 0;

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
            @Override public FXGLMenu newMainMenu() { return new SpaceMainMenu(); }
        });
    }

    // ════════════════════════════════════════════════════════════════════
    //  INPUT
    //  Flèches/ZQSD → PlayerComponent.onUpdate() fait le déplacement réel.
    //  ESPACE/F/Clic → tirer un laser.
    // ════════════════════════════════════════════════════════════════════

    @Override
    protected void initInput() {
        onKey(KeyCode.LEFT,  "Move Left",  () -> move(-1,  0));
        onKey(KeyCode.RIGHT, "Move Right", () -> move( 1,  0));
        onKey(KeyCode.UP,    "Move Up",    () -> move( 0, -1));
        onKey(KeyCode.DOWN,  "Move Down",  () -> move( 0,  1));
        onKey(KeyCode.Q,     "Move Left Q",  () -> move(-1,  0));
        onKey(KeyCode.D,     "Move Right D", () -> move( 1,  0));
        onKey(KeyCode.Z,     "Move Up Z",    () -> move( 0, -1));
        onKey(KeyCode.S,     "Move Down S",  () -> move( 0,  1));

        onKeyDown(KeyCode.SPACE, "Shoot Space", () -> firePlayerLaser());
        onKeyDown(KeyCode.F,     "Shoot F",     () -> firePlayerLaser());

        // Contrôle manuel des niveaux
        onKeyDown(KeyCode.N, "Next Level", () -> manualNextLevel());
        onKeyDown(KeyCode.R, "Restart Level", () -> restartCurrentLevel());

        getInput().addAction(new com.almasb.fxgl.input.UserAction("Shoot Click") {
            @Override protected void onActionBegin() { firePlayerLaser(); }
        }, javafx.scene.input.MouseButton.PRIMARY);
    }

    private void move(int dx, int dy) {
        if (player == null || !player.isActive() || gameOver) return;
        PlayerComponent pc = player.getComponent(PlayerComponent.class);
        if (dx < 0) pc.moveLeft();
        else if (dx > 0) pc.moveRight();
        if (dy < 0) pc.moveUp();
        else if (dy > 0) pc.moveDown();
    }

    private void firePlayerLaser() {
        if (player == null || !player.isActive() || gameOver) return;
        spawn("playerProjectile",
            player.getX() + player.getWidth() / 2.0 - 2,
            player.getY() - 5);
        SoundManager.playSound("laser.wav");
    }

    private void manualNextLevel() {
        if (gameOver) return;
        
        int next = geti("level") + 1;
        if (next > 4) {
            showMessage("Niveau maximum atteint !\nAppuyez sur R pour recommencer le niveau 4", () -> {});
            return;
        }
        
        // Passer au niveau suivant
        Levels.stopCurrentLevel();
        set("level", next);
        killsInLevel = 0;
        enemiesSpawned = 0;
        enemiesGone = 0;
        
        // Nettoyer l'écran
        getGameWorld().getEntitiesByType(EntityType.ENEMY, EntityType.PLAYER_PROJECTILE, EntityType.ENEMY_PROJECTILE)
                .forEach(e -> { if (e.isActive()) e.removeFromWorld(); });
        
        // Repositionner le joueur
        if (player != null && player.isActive())
            player.setPosition(getAppWidth() / 2.0 - 24, getAppHeight() - 60);
        
        showLevelBanner(next, () -> Levels.startLevel(next));
    }
    
    private void restartCurrentLevel() {
        if (gameOver) return;
        
        int currentLevel = geti("level");
        
        // Redémarrer le niveau actuel
        Levels.stopCurrentLevel();
        killsInLevel = 0;
        enemiesSpawned = 0;
        enemiesGone = 0;
        
        // Nettoyer l'écran
        getGameWorld().getEntitiesByType(EntityType.ENEMY, EntityType.PLAYER_PROJECTILE, EntityType.ENEMY_PROJECTILE)
                .forEach(e -> { if (e.isActive()) e.removeFromWorld(); });
        
        // Repositionner le joueur et restaurer sa vie
        if (player != null && player.isActive()) {
            player.setPosition(getAppWidth() / 2.0 - 24, getAppHeight() - 60);
            set("hp", 8); // Restaurer la vie complète
        }
        
        showLevelBanner(currentLevel, () -> Levels.startLevel(currentLevel));
    }

    // ════════════════════════════════════════════════════════════════════
    //  GAME VARS
    // ════════════════════════════════════════════════════════════════════

    @Override
    protected void initGameVars(Map<String, Object> vars) {
        vars.put("score", 0);
        vars.put("hp",    8);
        vars.put("level", selectedLevel);
    }

    // ════════════════════════════════════════════════════════════════════
    //  INIT GAME
    // ════════════════════════════════════════════════════════════════════

    @Override
    protected void initGame() {
        gameOver = false;
        levelStarted = false;
        levelTimer = 0;
        enemiesSpawned = 0;
        enemiesGone = 0;
        getGameWorld().addEntityFactory(new SpaceEntityFactory());

        initBackground();

        player = spawn("player", getAppWidth() / 2.0 - 24, getAppHeight() - 60);

        SoundManager.loopMusic("background_music.mp3");

        killsInLevel = 0;

        showLevelBanner(selectedLevel, () -> startLevelSpawning(selectedLevel));
    }

    // ════════════════════════════════════════════════════════════════════
    //  GESTION DES ENNEMIS
    // ════════════════════════════════════════════════════════════════════

    public static void enemySpawned() {
        // Méthode statique appelée quand un ennemi est créé
        SpaceGameApp app = (SpaceGameApp) getApp();
        app.enemiesSpawned++;
    }

    public static void enemyGone() {
        // Méthode statique appelée quand un ennemi quitte l'écran ou est tué
        SpaceGameApp app = (SpaceGameApp) getApp();
        app.enemiesGone++;
    }

    // ════════════════════════════════════════════════════════════════════
    //  SPAWN ENNEMIS
    // ════════════════════════════════════════════════════════════════════

    private void startLevelSpawning(int level) {
        levelStarted = true;
        levelTimer = 0;
        
        // Utiliser le nouveau système de vagues continues
        Levels.startLevel(level);
    }



    // ════════════════════════════════════════════════════════════════════
    //  BANNIÈRE DE NIVEAU
    // ════════════════════════════════════════════════════════════════════

    private void showLevelBanner(int levelNum, Runnable onDone) {
        SoundManager.playSound("level_start.wav");

        javafx.scene.shape.Rectangle overlay = new javafx.scene.shape.Rectangle(
                getAppWidth(), 90, Color.web("#000000", 0.70));
        overlay.setTranslateY(getAppHeight() / 2.0 - 45);
        overlay.setMouseTransparent(true);

        Text bannerText = new Text("NIVEAU  " + levelNum);
        bannerText.setFont(loadGameFont(50));
        bannerText.setFill(Color.WHITE);
        bannerText.setEffect(new Glow(1.0));
        bannerText.setTranslateX(getAppWidth() / 2.0 - 105);
        bannerText.setTranslateY(getAppHeight() / 2.0 + 14);
        bannerText.setMouseTransparent(true);

        Text subText = new Text("Vagues infinies - N: Niveau suivant | R: Redémarrer");
        subText.setFont(loadGameFont(14));
        subText.setFill(Color.web("#aaccff"));
        subText.setTranslateX(getAppWidth() / 2.0 - 140);
        subText.setTranslateY(getAppHeight() / 2.0 + 34);
        subText.setMouseTransparent(true);

        addUINode(overlay);
        addUINode(bannerText);
        addUINode(subText);

        getGameTimer().runOnceAfter(() -> {
            javafx.animation.FadeTransition f1 = fade(overlay,    0.4, 0);
            javafx.animation.FadeTransition f2 = fade(bannerText, 0.4, 0);
            javafx.animation.FadeTransition f3 = fade(subText,    0.4, 0);
            f1.setOnFinished(e -> {
                removeUINode(overlay);
                removeUINode(bannerText);
                removeUINode(subText);
                onDone.run();
            });
            f1.play(); f2.play(); f3.play();
        }, Duration.seconds(2.0));
    }

    private javafx.animation.FadeTransition fade(javafx.scene.Node node, double secs, double to) {
        javafx.animation.FadeTransition ft = new javafx.animation.FadeTransition(Duration.seconds(secs), node);
        ft.setToValue(to);
        return ft;
    }

    // ════════════════════════════════════════════════════════════════════
    //  BACKGROUND
    // ════════════════════════════════════════════════════════════════════

    private void initBackground() {
        javafx.scene.shape.Rectangle blackBg =
                new javafx.scene.shape.Rectangle(getAppWidth(), getAppHeight(), Color.BLACK);
        entityBuilder().view(blackBg).at(0, 0).zIndex(-20).buildAndAttach();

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
                AnimationChannel anim = new AnimationChannel(img, 9, 640, 360, Duration.seconds(1.0), 0, 8);
                AnimatedTexture tex = new AnimatedTexture(anim);
                tex.loop();
                entityBuilder().view(tex).at(0, 0).zIndex(-10 + i).buildAndAttach();
            } catch (Exception ignored) {}
        }
    }

    private InputStream openStream(String path) {
        InputStream is = Thread.currentThread().getContextClassLoader().getResourceAsStream(path);
        if (is != null) return is;
        is = getClass().getClassLoader().getResourceAsStream(path);
        if (is != null) return is;
        return getClass().getResourceAsStream("/" + path);
    }

    private Font loadGameFont(double size) {
        for (String p : new String[]{"assets/fonts/Jersey10-Regular.ttf","assets/ui/fonts/Jersey10-Regular.ttf"}) {
            InputStream is = openStream(p);
            if (is != null) { Font f = Font.loadFont(is, size); if (f != null) return f; }
        }
        return Font.font("Arial", size);
    }

    // ════════════════════════════════════════════════════════════════════
    //  UPDATE LOOP
    // ════════════════════════════════════════════════════════════════════

    @Override
    protected void onUpdate(double tpf) {
        // Incrémenter le timer du niveau
        if (levelStarted) {
            levelTimer += tpf;
        }
        
        // Vérifier si le niveau doit se terminer
        checkLevelCompletion();
    }

    private void checkLevelCompletion() {
        // Plus de fin automatique de niveau
        // Le joueur contrôle maintenant le passage au niveau suivant avec la touche N
        // ou peut redémarrer le niveau avec la touche R
    }

    // ════════════════════════════════════════════════════════════════════
    //  COLLISIONS
    // ════════════════════════════════════════════════════════════════════

    @Override
    protected void initPhysics() {

        // Laser joueur → Ennemi
        onCollisionBegin(EntityType.PLAYER_PROJECTILE, EntityType.ENEMY, (proj, enemy) -> {
            if (!proj.isActive() || !enemy.isActive()) return;
            Point2D pos = enemy.getCenter();
            proj.removeFromWorld();

            HealthComponent hp = enemy.getComponent(HealthComponent.class);
            hp.takeDamage(1);
            VisualEffects.sparks(pos.getX(), pos.getY());

            if (hp.isDead()) {
                enemy.removeFromWorld();
                inc("score", 100);
                killsInLevel++;
                enemyGone(); // Notifier qu'un ennemi a été éliminé
                VisualEffects.explosion(pos.getX(), pos.getY());
                VisualEffects.scorePopup("+100", pos);
                // La vérification de fin de niveau se fait maintenant dans onUpdate()
            }
        });

        // Tir ennemi → Joueur
        onCollisionBegin(EntityType.ENEMY_PROJECTILE, EntityType.PLAYER, (proj, playerEnt) -> {
            if (!proj.isActive() || !playerEnt.isActive() || gameOver) return;
            Point2D pos = proj.getCenter();
            proj.removeFromWorld();
            inc("hp", -1);
            VisualEffects.sparks(pos.getX(), pos.getY());
            VisualEffects.playerHit(hpBar);
            if (geti("hp") <= 0) triggerGameOver();
        });

        // Ennemi touche le joueur directement
        onCollisionBegin(EntityType.ENEMY, EntityType.PLAYER, (enemy, playerEnt) -> {
            if (!enemy.isActive() || !playerEnt.isActive() || gameOver) return;
            Point2D pos = enemy.getCenter();
            enemy.removeFromWorld();
            enemyGone(); // Notifier qu'un ennemi a été éliminé
            inc("hp", -2);
            VisualEffects.explosion(pos.getX(), pos.getY());
            VisualEffects.playerHit(hpBar);
            if (geti("hp") <= 0) triggerGameOver();
        });

        // Laser joueur intercepte tir ennemi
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
        Levels.stopCurrentLevel(); // Arrêter les vagues
        if (spawnTimerAction != null) spawnTimerAction.expire();
        if (player != null && player.isActive())
            VisualEffects.explosion(player.getCenter().getX(), player.getCenter().getY());
        SoundManager.stopMusic();
        SoundManager.playSound("game_over.wav");
        getGameWorld().getEntitiesByType(EntityType.ENEMY, EntityType.PLAYER_PROJECTILE, EntityType.ENEMY_PROJECTILE)
                .forEach(e -> { if (e.isActive()) e.removeFromWorld(); });
        getGameTimer().runOnceAfter(() ->
            showMessage("GAME OVER\n\nScore : " + geti("score") + "\nNiveau : " + geti("level"),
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
            showMessage("FÉLICITATIONS !\n\nInvasion repoussée !\nScore final : " + geti("score"),
                () -> getGameController().gotoMainMenu()),
        Duration.seconds(0.5));
    }



    // ════════════════════════════════════════════════════════════════════
    //  HUD
    // ════════════════════════════════════════════════════════════════════

    @Override
    protected void initUI() {
        javafx.scene.layout.Pane hud = new javafx.scene.layout.Pane();
        hud.setPrefSize(getAppWidth(), 45);

        javafx.scene.shape.Rectangle bg = new javafx.scene.shape.Rectangle(getAppWidth(), 45);
        bg.setFill(Color.web("#060a16", 0.75));
        bg.setStroke(Color.web("#00d4ff", 0.3));
        bg.setStrokeWidth(1);
        bg.setEffect(new DropShadow(6, Color.web("#00d4ff", 0.25)));

        Text hpLabel = new Text("HULL");
        hpLabel.setFont(loadGameFont(14));
        hpLabel.setFill(Color.web("#00d4ff"));
        hpLabel.setTranslateX(10); hpLabel.setTranslateY(17);
        hpLabel.setEffect(new Glow(0.6));

        javafx.scene.shape.Rectangle hpOuter = new javafx.scene.shape.Rectangle(120, 10);
        hpOuter.setFill(Color.web("#101524", 0.8));
        hpOuter.setStroke(Color.web("#00d4ff", 0.2));
        hpOuter.setTranslateX(48); hpOuter.setTranslateY(18);

        hpInnerBar = new javafx.scene.shape.Rectangle(120, 10);
        hpInnerBar.setTranslateX(48); hpInnerBar.setTranslateY(18);

        javafx.scene.paint.LinearGradient normalGrad = new javafx.scene.paint.LinearGradient(
            0, 0, 1, 0, true, javafx.scene.paint.CycleMethod.NO_CYCLE,
            new javafx.scene.paint.Stop(0, Color.web("#00f0ff")),
            new javafx.scene.paint.Stop(1, Color.web("#0044ff")));
        hpInnerBar.setFill(normalGrad);
        hpInnerBar.setEffect(new DropShadow(8, Color.web("#00f0ff", 0.8)));

        getip("hp").addListener((obs, o, n) -> {
            double pct = Math.max(0, Math.min(1, n.doubleValue() / 8.0));
            hpInnerBar.setWidth(120 * pct);
            if      (pct < 0.3) { hpInnerBar.setFill(Color.web("#ff2200")); hpInnerBar.setEffect(new DropShadow(8, Color.web("#ff2200", 0.8))); }
            else if (pct < 0.6) { hpInnerBar.setFill(Color.web("#ffaa00")); hpInnerBar.setEffect(new DropShadow(8, Color.web("#ffaa00", 0.8))); }
            else                { hpInnerBar.setFill(normalGrad);            hpInnerBar.setEffect(new DropShadow(8, Color.web("#00f0ff", 0.8))); }
        });
        hpBar = hpInnerBar;

        Text scoreText = new Text();
        scoreText.setFont(loadGameFont(20));
        scoreText.setFill(Color.web("#ffdd00"));
        scoreText.setTranslateX(getAppWidth() - 255); scoreText.setTranslateY(28);
        scoreText.setEffect(new Glow(0.6));
        scoreText.textProperty().bind(getip("score").asString("SCORE: %06d"));

        Text levelText = new Text();
        levelText.setFont(loadGameFont(20));
        levelText.setFill(Color.web("#00ff66"));
        levelText.setTranslateX(getAppWidth() - 105); levelText.setTranslateY(28);
        levelText.setEffect(new Glow(0.6));
        levelText.textProperty().bind(getip("level").asString("LVL: %d"));

        Text killsText = new Text("VAGUE: 1/10");
        killsText.setFont(loadGameFont(18));
        killsText.setFill(Color.web("#ff9966"));
        killsText.setTranslateX(getAppWidth() / 2.0 - 55); killsText.setTranslateY(28);
        killsText.setEffect(new Glow(0.4));
        getGameTimer().runAtInterval(() ->
            killsText.setText("VAGUE: " + Levels.getCurrentWave() + "/" + Levels.getMaxWaves()),
        Duration.seconds(0.1));

        Text controlsText = new Text("N: Niveau suivant | R: Redémarrer");
        controlsText.setFont(loadGameFont(12));
        controlsText.setFill(Color.web("#aaccff"));
        controlsText.setTranslateX(10); controlsText.setTranslateY(getAppHeight() - 10);
        controlsText.setEffect(new Glow(0.3));

        hud.getChildren().addAll(bg, hpLabel, hpOuter, hpInnerBar, scoreText, levelText, killsText, controlsText);
        addUINode(hud);
    }

    public static void main(String[] args) { launch(args); }
}
