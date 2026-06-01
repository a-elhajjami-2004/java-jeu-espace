package com.javaproject.jeuespace;

import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.component.Component;

/**
 * Gère le mouvement du joueur via les touches clavier.
 * moveLeft/Right/Up/Down() sont appelés depuis initInput() à chaque frame.
 * Le déplacement réel se fait ici dans onUpdate().
 */
public class PlayerComponent extends Component {

    private static final double SPEED = 300;
    private double dx = 0;
    private double dy = 0;

    @Override
    public void onUpdate(double tpf) {
        if (dx != 0) entity.translateX(dx * SPEED * tpf);
        if (dy != 0) entity.translateY(dy * SPEED * tpf);

        // Garder dans l'écran
        if (entity.getX() < 0)                         entity.setX(0);
        if (entity.getRightX()  > FXGL.getAppWidth())  entity.setX(FXGL.getAppWidth()  - entity.getWidth());
        if (entity.getY() < 0)                         entity.setY(0);
        if (entity.getBottomY() > FXGL.getAppHeight()) entity.setY(FXGL.getAppHeight() - entity.getHeight());

        // Réinitialiser — onKey() rappelle moveX() chaque frame tant que la touche est enfoncée
        dx = 0;
        dy = 0;
    }

    public void moveLeft()  { dx = -1; }
    public void moveRight() { dx =  1; }
    public void moveUp()    { dy = -1; }
    public void moveDown()  { dy =  1; }
}
