# 🎵 Références des Effets Sonores & Musiques — Space Game

Ce document regroupe toutes les ressources audio (effets sonores et pistes musicales) utilisées au sein du projet **Jeu de l'espace**, ainsi que leurs caractéristiques et modalités d'utilisation technique dans l'application.

---

## 🎧 Liste des Ressources Audio

| Nom du Fichier | Type | Dossier Source | Description | Contexte d'Utilisation |
| :--- | :---: | :---: | :--- | :--- |
| **`background_music.mp3`** | Musique | `assets/music/` | Thème cyberpunk / spatial d'ambiance en boucle. | Musique de fond principale pendant le gameplay. |
| **`laser.wav`** | Son (SFX) | `assets/sounds/` | Bruit de tir laser aigu et rapide. | Déclenché à chaque tir de projectile du joueur. |
| **`explosion.wav`** | Son (SFX) | `assets/sounds/` | Détonation grave avec réverbération. | Destruction d'un vaisseau ennemi ou du joueur. |
| **`hit.wav`** | Son (SFX) | `assets/sounds/` | Impact métallique sec. | Dégâts reçus par le joueur (collision projectile/vaisseau). |
| **`level_start.wav`** | Son (SFX) | `assets/sounds/` | Jingle de transition ascendant et triomphant. | Affichage d'une bannière de niveau ou victoire finale. |
| **`game_over.wav`** | Son (SFX) | `assets/sounds/` | Jingle descendant mélancolique en synthétiseur. | Défaite du joueur (Hull HP tombant à 0). |
| **`menu_click.wav`** | Son (SFX) | `assets/sounds/` | Clic digital futuriste discret. | Interaction avec les boutons du menu principal. |

---

## 🛠️ Intégration Technique dans l'Application

Les fichiers audio sont gérés de manière centralisée par la classe utilitaire `SoundManager.java` qui s'appuie sur le moteur audio de **FXGL 11** :

### 1. Lecture de la musique de fond
```java
// Lance la musique en boucle (loop)
SoundManager.loopMusic("background_music.mp3");

// Arrête la musique proprement
SoundManager.stopMusic();
```

### 2. Déclenchement d'un effet sonore (SFX)
```java
// Joue le son une seule fois au moment de l'action
SoundManager.playSound("laser.wav");
```

---

> [!TIP]
> **Optimisation des performances :** Les fichiers `.wav` sont recommandés pour les effets sonores courts (SFX) car ils se décodent instantanément sans surcharge CPU, tandis que les fichiers `.mp3` compressés conviennent parfaitement pour les boucles musicales plus longues.
