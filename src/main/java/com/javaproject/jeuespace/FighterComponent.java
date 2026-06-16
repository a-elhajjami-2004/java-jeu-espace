package com.javaproject.jeuespace;

import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.SpawnData;
import com.almasb.fxgl.entity.component.Component;

/**
 * Comportement du vaisseau Fighter ennemi.
 * Vitesse et cadence de tir s'adaptent au niveau courant.
 */
public class FighterComponent extends Component {

    private double speedY;
    private double speedX = 0;
    private double zigzagTimer = 0;
    private double zigzagInterval = 0.9;
    private double shootCooldown = 0;
    private double shootInterval;

    @Override
    public void onAdded() {
        // Adapter la vitesse au niveau courant (1→4)
        int level = FXGL.geti("level");
        speedY       = 100 + level * 40;   // niv1=140, niv2=180, niv3=220, niv4=260 px/s
        shootInterval = Math.max(0.6, 1.5 - level * 0.2); // niv1=1.3s, niv4=0.7s
        shootCooldown = Math.random() * shootInterval; // Tirs désynchronisés
    }

    @Override
    public void onUpdate(double tpf) {
        // Descente
        entity.translateY(speedY * tpf);

        // Zigzag horizontal
        zigzagTimer += tpf;
        if (zigzagTimer >= zigzagInterval) {
            zigzagTimer = 0;
            zigzagInterval = 0.5 + Math.random() * 0.8;
            speedX = (Math.random() - 0.5) * 280;
        }
        entity.translateX(speedX * tpf);

        // Rester dans l'écran
        if (entity.getX() < 0) { entity.setX(0); speedX = Math.abs(speedX); }
        if (entity.getRightX() > FXGL.getAppWidth()) { entity.setX(FXGL.getAppWidth() - entity.getWidth()); speedX = -Math.abs(speedX); }

        // Sortie par le bas -> supprimer l'entité et notifier
        if (entity.getY() > FXGL.getAppHeight() + 10) {
            SpaceGameApp.enemyGone();
            entity.removeFromWorld();
        }

        // Tir
        shootCooldown += tpf;
        if (shootCooldown >= shootInterval) {
            shootCooldown = 0;
            if (entity.isActive()) {
                FXGL.spawn("rocket", new SpawnData(
                    entity.getX() + entity.getWidth() / 2.0 - 2.5,
                    entity.getBottomY()));
            }
        }
    }
}
