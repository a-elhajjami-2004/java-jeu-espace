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
        // Le déplacement et la suppression hors-écran sont maintenant gérés directement
        // dans SpaceGameApp.onUpdate() pour assurer un fonctionnement infaillible.
    }
}
