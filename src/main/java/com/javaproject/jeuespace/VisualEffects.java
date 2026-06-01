package com.javaproject.jeuespace;

import com.almasb.fxgl.entity.Entity;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.effect.Glow;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.util.Duration;

import static com.almasb.fxgl.dsl.FXGL.*;

/**
 * Effets visuels centralisés du jeu.
 * Toutes les méthodes sont statiques et appelables depuis SpaceGameApp.
 */
public class VisualEffects {

    // ─── Explosion ennemi ─────────────────────────────────────────────
    public static void explosion(double x, double y) {
        SoundManager.playSound("explosion.wav");
        getGameScene().getViewport().shake(3.0, 0.15);

        spawn("explosion", new Point2D(x - 18, y - 18));
        spawn("sparks",    new Point2D(x - 8,  y - 8));

        screenFlash(Color.web("#ffdd00", 0.35), 0.15);
    }

    // ─── Étincelles seules (interception projectile/projectile) ──────
    public static void sparks(double x, double y) {
        spawn("sparks", new Point2D(x - 8, y - 8));
    }

    // ─── Impact sur le joueur ─────────────────────────────────────────
    public static void playerHit(Node hpBar) {
        SoundManager.playSound("hit.wav");

        spawn("hitSparks", new Point2D(
                getAppWidth() / 2.0 - 8,
                getAppHeight() - 60));

        screenFlash(Color.web("#ff0000", 0.4), 0.1);

        if (hpBar != null) {
            javafx.animation.FadeTransition blink =
                    new javafx.animation.FadeTransition(Duration.seconds(0.08), hpBar);
            blink.setFromValue(1.0);
            blink.setToValue(0.15);
            blink.setAutoReverse(true);
            blink.setCycleCount(6);
            blink.play();
        }
    }

    // ─── Texte flottant score ─────────────────────────────────────────
    public static void scorePopup(String text, Point2D position) {
        Text popup = new Text(text);
        popup.setFont(Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 18));
        popup.setFill(Color.web("#ffdd00"));
        popup.setEffect(new Glow(0.6));
        popup.setTranslateX(position.getX() - 15);
        popup.setTranslateY(position.getY());
        popup.setMouseTransparent(true);
        addUINode(popup);

        javafx.animation.TranslateTransition move =
                new javafx.animation.TranslateTransition(Duration.seconds(0.8), popup);
        move.setByY(-40);

        javafx.animation.FadeTransition fade =
                new javafx.animation.FadeTransition(Duration.seconds(0.8), popup);
        fade.setDelay(Duration.seconds(0.1));
        fade.setFromValue(1.0);
        fade.setToValue(0.0);
        fade.setOnFinished(e -> removeUINode(popup));

        move.play();
        fade.play();
    }

    // ─── Transition de niveau (fondu noir + texte + callback) ────────
    public static void levelTransition(int levelNum, Entity player, Runnable onMidpoint) {
        javafx.scene.shape.Rectangle overlay = new javafx.scene.shape.Rectangle(
                getAppWidth(), getAppHeight(), Color.BLACK);
        overlay.setOpacity(0.0);
        overlay.setMouseTransparent(true);
        addUINode(overlay);

        javafx.animation.FadeTransition fadeIn =
                new javafx.animation.FadeTransition(Duration.seconds(0.5), overlay);
        fadeIn.setToValue(1.0);
        fadeIn.setOnFinished(e -> {
            // Exécuter le callback (nettoyer + spawner nouveaux ennemis)
            onMidpoint.run();

            // Repositionner le vaisseau au centre-bas
            if (player != null && player.isActive()) {
                player.setPosition(getAppWidth() / 2.0 - 24, getAppHeight() - 70);
            }

            SoundManager.playSound("level_start.wav");

            // Texte "NIVEAU X"
            Text levelText = new Text("NIVEAU " + levelNum);
            levelText.setFont(Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 48));
            levelText.setFill(Color.WHITE);
            levelText.setEffect(new Glow(0.8));
            levelText.setTranslateX(getAppWidth() / 2.0 - 90);
            levelText.setTranslateY(getAppHeight() / 2.0);
            addUINode(levelText);

            javafx.animation.FadeTransition textFade =
                    new javafx.animation.FadeTransition(Duration.seconds(1.0), levelText);
            textFade.setDelay(Duration.seconds(0.5));
            textFade.setToValue(0.0);
            textFade.setOnFinished(ev -> removeUINode(levelText));
            textFade.play();

            // Fade depuis le noir
            javafx.animation.FadeTransition fadeOut =
                    new javafx.animation.FadeTransition(Duration.seconds(0.5), overlay);
            fadeOut.setToValue(0.0);
            fadeOut.setOnFinished(ev -> removeUINode(overlay));
            fadeOut.play();
        });
        fadeIn.play();
    }

    // ─── Flash plein écran ────────────────────────────────────────────
    private static void screenFlash(Color color, double durationSec) {
        javafx.scene.shape.Rectangle flash = new javafx.scene.shape.Rectangle(
                getAppWidth(), getAppHeight(), color);
        flash.setMouseTransparent(true);
        addUINode(flash);

        javafx.animation.FadeTransition ft =
                new javafx.animation.FadeTransition(Duration.seconds(durationSec), flash);
        ft.setFromValue(1.0);
        ft.setToValue(0.0);
        ft.setOnFinished(e -> removeUINode(flash));
        ft.play();
    }
}
