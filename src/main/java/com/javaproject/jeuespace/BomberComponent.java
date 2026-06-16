package com.javaproject.jeuespace;

import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.SpawnData;
import com.almasb.fxgl.entity.component.Component;

/**
 * Comportement du vaisseau Bomber ennemi.
 * Plus lent que le Fighter mais tire plus souvent et a plus de HP.
 * Vitesse et cadence s'adaptent au niveau courant.
 */
public class BomberComponent extends Component {

    private double speedY;
    private double speedX = 0;
    private double driftTimer = 0;
    private double driftInterval = 1.4;
    private double shootCooldown = 0;
    private double shootInterval;

    @Override
    public void onAdded() {
        int level = FXGL.geti("level");
        speedY       = 70 + level * 25;    // niv1=95, niv2=120, niv3=145, niv4=170 px/s
        shootInterval = Math.max(0.8, 2.0 - level * 0.25); // niv1=1.75s, niv4=1.0s
        shootCooldown = Math.random() * shootInterval; // Tirs désynchronisés
    }

    @Override
    public void onUpdate(double tpf) {
        // Descente
        entity.translateY(speedY * tpf);

        // Dérive horizontale
        driftTimer += tpf;
        if (driftTimer >= driftInterval) {
            driftTimer = 0;
            driftInterval = 0.9 + Math.random() * 1.2;
            speedX = (Math.random() - 0.5) * 180;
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
                FXGL.spawn("ray", new SpawnData(
                    entity.getX() + entity.getWidth() / 2.0 - 1.5,
                    entity.getBottomY()));
            }
        }
    }
}
