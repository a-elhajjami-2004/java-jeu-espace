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

    public SpaceProjectileComponent(double speed, boolean goingUp) {
        this.speed = speed;
        this.goingUp = goingUp;
    }

    public double getSpeed() {
        return speed;
    }

    public boolean isGoingUp() {
        return goingUp;
    }

    @Override
    public void onUpdate(double tpf) {
        // Déplacement vertical
        if (goingUp) {
            // Projectile du joueur : monte vers le haut (Y diminue)
            entity.translateY(-speed * tpf);
            
            // Suppression si sort du haut de l'écran
            if (entity.getY() < -50) {
                entity.removeFromWorld();
            }
        } else {
            // Projectile ennemi : descend vers le bas (Y augmente)
            entity.translateY(speed * tpf);
            
            // Suppression si sort du bas de l'écran
            if (entity.getY() > FXGL.getAppHeight() + 50) {
                entity.removeFromWorld();
            }
        }
    }
}
