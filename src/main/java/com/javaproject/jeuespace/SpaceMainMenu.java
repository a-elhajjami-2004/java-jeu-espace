package com.javaproject.jeuespace;

import com.almasb.fxgl.app.scene.FXGLMenu;
import com.almasb.fxgl.app.scene.MenuType;
import com.almasb.fxgl.dsl.FXGL;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

import java.io.InputStream;

import static com.almasb.fxgl.dsl.FXGL.*;

/**
 * Menu principal Cyberpunk avec transition entre l'accueil et la sélection de niveau.
 */
public class SpaceMainMenu extends FXGLMenu {

    private final VBox mainMenuBox;
    private final VBox levelMenuBox;

    public SpaceMainMenu() {
        super(MenuType.MAIN_MENU);

        Font titleFont  = loadFont(42);
        Font buttonFont = loadFont(20);
        Font subFont    = loadFont(16);

        // ════════════════════════════════════════════════════════════════════
        //  1. ÉCRAN D'ACCUEIL (MAIN MENU)
        // ════════════════════════════════════════════════════════════════════
        Text mainTitle = new Text("JEU DE L'ESPACE");
        mainTitle.setFont(titleFont != null ? titleFont : Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 36));
        mainTitle.setFill(Color.WHITE);
        mainTitle.setEffect(new Glow(0.95));

        Text mainSubtitle = new Text("FXGL EDITION");
        mainSubtitle.setFont(subFont != null ? subFont : Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 14));
        mainSubtitle.setFill(Color.web("#00d4ff"));
        mainSubtitle.setEffect(new Glow(0.6));

        Button btnPlay = createButton("▶  Jouer", buttonFont, "#00ff88");
        btnPlay.setPrefWidth(200);
        btnPlay.setOnAction(e -> {
            SoundManager.playSound("menu_click.wav");
            showLevelMenu();
        });

        Button btnCredits = createButton("★  Crédits", buttonFont, "#00d4ff");
        btnCredits.setPrefWidth(200);
        btnCredits.setOnAction(e -> {
            SoundManager.playSound("menu_click.wav");
            FXGL.getDialogService().showMessageBox(
                "Jeu de l'Espace — FXGL Edition\n\n" +
                "Développé avec FXGL 11.17\n" +
                "Sons & Sprites : Kenney.nl (CC0)\n" +
                "Musique : FunkyRobot (CC0)");
        });

        Button btnQuit = createButton("✕  Quitter", buttonFont, "#ff4466");
        btnQuit.setPrefWidth(200);
        btnQuit.setOnAction(e -> {
            SoundManager.playSound("menu_click.wav");
            getGameController().exit();
        });

        mainMenuBox = new VBox(14, mainTitle, mainSubtitle, btnPlay, btnCredits, btnQuit);
        mainMenuBox.setAlignment(Pos.CENTER);
        mainMenuBox.setPadding(new Insets(20));

        // ════════════════════════════════════════════════════════════════════
        //  2. ÉCRAN DE SÉLECTION DES NIVEAUX
        // ════════════════════════════════════════════════════════════════════
        Text levelTitle = new Text("SÉLECTIONNER LA DIFFICULTÉ");
        levelTitle.setFont(titleFont != null ? titleFont : Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 30));
        levelTitle.setFill(Color.WHITE);
        levelTitle.setEffect(new Glow(0.95));

        HBox levelRow = new HBox(12);
        levelRow.setAlignment(Pos.CENTER);

        String[] labels = { "NIV 1\nFACILE", "NIV 2\nNORMAL", "NIV 3\nDIFFICILE", "NIV 4\nEXTRÊME" };
        String[] colors = { "#00ff88", "#ffdd00", "#ff8800", "#ff3344" };

        for (int i = 0; i < 4; i++) {
            final int lvl = i + 1;
            Button btnLvl = createLevelButton(labels[i], buttonFont, colors[i], lvl);
            levelRow.getChildren().add(btnLvl);
        }

        Button btnBack = createButton("◀  Retour", buttonFont, "#8899bb");
        btnBack.setPrefWidth(160);
        btnBack.setOnAction(e -> {
            SoundManager.playSound("menu_click.wav");
            showMainMenu();
        });

        levelMenuBox = new VBox(20, levelTitle, levelRow, btnBack);
        levelMenuBox.setAlignment(Pos.CENTER);
        levelMenuBox.setPadding(new Insets(20));
        levelMenuBox.setVisible(false);

        // ── Conteneur de Cartes ──
        javafx.scene.shape.Rectangle card = new javafx.scene.shape.Rectangle(540, 270);
        card.setArcWidth(24);
        card.setArcHeight(24);
        card.setFill(Color.web("#060a16", 0.85));
        card.setStroke(Color.web("#00d4ff", 0.4));
        card.setStrokeWidth(1.5);
        card.setEffect(new DropShadow(22, Color.web("#00d4ff", 0.35)));

        StackPane container = new StackPane(card, mainMenuBox, levelMenuBox);
        container.setPrefSize(540, 270);
        container.setTranslateX(FXGL.getAppWidth() / 2.0 - 270);
        container.setTranslateY(FXGL.getAppHeight() / 2.0 - 135);

        getContentRoot().getChildren().add(container);
    }

    private void showLevelMenu() {
        mainMenuBox.setVisible(false);
        levelMenuBox.setVisible(true);
    }

    private void showMainMenu() {
        levelMenuBox.setVisible(false);
        mainMenuBox.setVisible(true);
    }

    private Button createLevelButton(String text, Font font, String hexColor, int level) {
        Button btn = new Button(text);
        if (font != null) btn.setFont(font);
        btn.setPrefSize(110, 75);
        btn.setWrapText(true);
        btn.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        styleBtn(btn, hexColor, false);
        btn.setOnMouseEntered(e -> styleBtn(btn, hexColor, true));
        btn.setOnMouseExited(e  -> styleBtn(btn, hexColor, false));

        btn.setOnAction(e -> {
            SoundManager.playSound("menu_click.wav");
            SpaceGameApp.selectedLevel = level;
            fireNewGame();
        });

        return btn;
    }

    private Button createButton(String text, Font font, String accentHex) {
        Button btn = new Button(text);
        if (font != null) btn.setFont(font);
        styleBtn(btn, accentHex, false);
        btn.setOnMouseEntered(e -> styleBtn(btn, accentHex, true));
        btn.setOnMouseExited(e  -> styleBtn(btn, accentHex, false));
        return btn;
    }

    private void styleBtn(Button btn, String hex, boolean hover) {
        String rgb = hexToRgb(hex);
        if (hover) {
            btn.setStyle(
                "-fx-background-color: rgba(" + rgb + ",0.22);" +
                "-fx-text-fill: " + hex + ";" +
                "-fx-border-color: " + hex + ";" +
                "-fx-border-width: 1.5px; -fx-border-radius: 6px;" +
                "-fx-padding: 6 18 6 18;");
            btn.setEffect(new Glow(0.85));
        } else {
            btn.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: white;" +
                "-fx-border-color: rgba(" + rgb + ",0.45);" +
                "-fx-border-width: 1.2px; -fx-border-radius: 6px;" +
                "-fx-padding: 6 18 6 18;");
            btn.setEffect(new DropShadow(6, Color.web(hex, 0.35)));
        }
    }

    private Font loadFont(double size) {
        String[] paths = {
            "/assets/fonts/Jersey10-Regular.ttf",
            "/assets/ui/fonts/Jersey10-Regular.ttf"
        };
        for (String path : paths) {
            try {
                InputStream is = getClass().getResourceAsStream(path);
                if (is == null)
                    is = Thread.currentThread().getContextClassLoader()
                            .getResourceAsStream(path.substring(1));
                if (is != null) {
                    Font f = Font.loadFont(is, size);
                    if (f != null) return f;
                }
            } catch (Exception ignored) {}
        }
        return null;
    }

    private String hexToRgb(String hex) {
        try {
            Color c = Color.web(hex);
            return (int)(c.getRed()*255)+","+(int)(c.getGreen()*255)+","+(int)(c.getBlue()*255);
        } catch (Exception e) {
            return "0,212,255";
        }
    }
}
