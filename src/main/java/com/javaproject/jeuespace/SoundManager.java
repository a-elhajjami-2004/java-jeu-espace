package com.javaproject.jeuespace;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.net.URL;

/**
 * Gestionnaire de sons utilisant JavaFX AudioClip et MediaPlayer directement.
 * Contourne le chargeur d'assets FXGL qui ne trouve pas les fichiers
 * dans notre module JPMS.
 */
public class SoundManager {

    private static MediaPlayer musicPlayer;

    /**
     * Joue un effet sonore court (WAV) depuis assets/sounds/
     */
    public static void playSound(String filename) {
        try {
            URL url = SoundManager.class.getResource("/assets/sounds/" + filename);
            if (url == null) {
                url = SoundManager.class.getClassLoader().getResource("assets/sounds/" + filename);
            }
            if (url == null) {
                url = Thread.currentThread().getContextClassLoader().getResource("assets/sounds/" + filename);
            }
            if (url == null) {
                url = ClassLoader.getSystemResource("assets/sounds/" + filename);
            }

            if (url != null) {
                AudioClip clip = new AudioClip(url.toExternalForm());
                clip.play();
            } else {
                System.err.println("[SoundManager] Son introuvable : " + filename);
            }
        } catch (Exception e) {
            System.err.println("[SoundManager] Erreur lecture son " + filename + " : " + e.getMessage());
        }
    }

    /**
     * Lance la musique de fond en boucle depuis assets/music/
     */
    public static void loopMusic(String filename) {
        try {
            stopMusic(); // arrêter la musique précédente

            URL url = SoundManager.class.getResource("/assets/music/" + filename);
            if (url == null) {
                url = SoundManager.class.getClassLoader().getResource("assets/music/" + filename);
            }
            if (url == null) {
                url = Thread.currentThread().getContextClassLoader().getResource("assets/music/" + filename);
            }
            if (url == null) {
                url = ClassLoader.getSystemResource("assets/music/" + filename);
            }

            if (url != null) {
                Media media = new Media(url.toExternalForm());
                musicPlayer = new MediaPlayer(media);
                musicPlayer.setCycleCount(MediaPlayer.INDEFINITE);
                musicPlayer.setVolume(0.5);
                musicPlayer.play();
            } else {
                System.err.println("[SoundManager] Musique introuvable : " + filename);
            }
        } catch (Exception e) {
            System.err.println("[SoundManager] Erreur lecture musique " + filename + " : " + e.getMessage());
        }
    }

    /**
     * Arrête la musique de fond en cours.
     */
    public static void stopMusic() {
        if (musicPlayer != null) {
            musicPlayer.stop();
            musicPlayer.dispose();
            musicPlayer = null;
        }
    }
}
