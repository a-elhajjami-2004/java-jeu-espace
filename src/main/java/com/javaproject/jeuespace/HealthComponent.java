package com.javaproject.jeuespace;

import com.almasb.fxgl.entity.component.Component;

/**
 * Points de vie d'une entité.
 * NE supprime PAS automatiquement l'entité — c'est le code appelant
 * (dans initPhysics) qui décide quoi faire quand isDead() est vrai.
 */
public class HealthComponent extends Component {
    private int hp;
    private int maxHp;

    public HealthComponent(int hp) {
        this.hp = hp;
        this.maxHp = hp;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public void takeDamage(int damage) {
        hp -= damage;
        if (hp < 0) hp = 0;
        // NE PAS appeler removeFromWorld ici !
    }

    public boolean isDead() {
        return hp <= 0;
    }
}
