package com.javaproject.jeuespace;

import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.component.Component;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/**
 * Gère le mouvement du joueur.
 * La traînée de particules est retirée — elle causait une
 * ConcurrentModificationException silencieuse dans onAdded()
 * qui corrompait la boucle onUpdate() de TOUS les composants.
 */
public class PlayerComponent extends Component {

    private static final double SPEED = 300;
    private double dx = 0;
    private double dy = 0;

    @Override
    public void onUpdate(double tpf) {
        // Déplacement
        if (dx != 0) entity.translateX(dx * SPEED * tpf);
        if (dy != 0) entity.translateY(dy * SPEED * tpf);

        // Garder dans l'écran
        if (entity.getX() < 0)                                    entity.setX(0);
        if (entity.getRightX()  > FXGL.getAppWidth())             entity.setX(FXGL.getAppWidth()  - entity.getWidth());
        if (entity.getY() < 0)                                    entity.setY(0);
        if (entity.getBottomY() > FXGL.getAppHeight())            entity.setY(FXGL.getAppHeight() - entity.getHeight());

        // Réinitialiser à chaque frame (onKey appelle moveX chaque frame)
        dx = 0;
        dy = 0;
    }

    public void moveLeft()  { dx = -1; }
    public void moveRight() { dx =  1; }
    public void moveUp()    { dy = -1; }
    public void moveDown()  { dy =  1; }
}
