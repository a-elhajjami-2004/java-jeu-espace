package com.javaproject.jeuespace;

import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.component.Component;

/**
 * Déplace un projectile verticalement à chaque frame.
 * goingUp=true  → laser joueur (monte, Y diminue)
 * goingUp=false → tir ennemi  (descend, Y augmente)
 */
public class SpaceProjectileComponent extends Component {

    private final double speed;
    private final boolean goingUp;
    private boolean firstFrame = true;

    public SpaceProjectileComponent(double speed, boolean goingUp) {
        this.speed = speed;
        this.goingUp = goingUp;
    }

    @Override
    public void onUpdate(double tpf) {
        // Log de la première frame pour confirmer que onUpdate est appelé
        if (firstFrame) {
            firstFrame = false;
            System.out.println("[Projectile] onUpdate démarré — goingUp=" + goingUp
                + " speed=" + speed + " pos=(" + entity.getX() + "," + entity.getY() + ")");
        }

        if (goingUp) {
            entity.translateY(-speed * tpf);
        } else {
            entity.translateY(speed * tpf);
        }

        // Suppression hors écran
        double y = entity.getY();
        if (y < -80 || y > FXGL.getAppHeight() + 80) {
            entity.removeFromWorld();
        }
    }
}
