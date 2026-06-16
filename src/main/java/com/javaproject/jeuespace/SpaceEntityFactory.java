package com.javaproject.jeuespace;

import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.entity.EntityFactory;
import com.almasb.fxgl.entity.SpawnData;
import com.almasb.fxgl.entity.Spawns;
import com.almasb.fxgl.entity.components.CollidableComponent;
import com.almasb.fxgl.physics.BoundingShape;
import com.almasb.fxgl.physics.HitBox;
import com.almasb.fxgl.texture.AnimatedTexture;
import com.almasb.fxgl.texture.AnimationChannel;
import com.almasb.fxgl.texture.Texture;
import javafx.geometry.Point2D;
import javafx.scene.effect.Glow;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.io.InputStream;

import static com.almasb.fxgl.dsl.FXGL.*;

public class SpaceEntityFactory implements EntityFactory {

    // ─── Chargement robuste ───────────────────────────────────────────
    private static InputStream openStream(String rel) {
        String p = "assets/textures/" + rel;
        InputStream is = Thread.currentThread().getContextClassLoader().getResourceAsStream(p);
        if (is != null) return is;
        is = SpaceEntityFactory.class.getClassLoader().getResourceAsStream(p);
        if (is != null) return is;
        return SpaceEntityFactory.class.getResourceAsStream("/" + p);
    }

    private static Texture safeTexture(String path, double w, double h, Color fallback) {
        InputStream is = openStream(path);
        if (is != null) {
            try {
                Image img = new Image(is);
                if (!img.isError()) return new Texture(img);
            } catch (Exception ignored) {}
        }
        Rectangle rect = new Rectangle(w, h, fallback);
        return new Texture(rect.snapshot(null, null));
    }

    private static AnimatedTexture safeEngine(String path, int cols, int rows, int fw, int fh) {
        InputStream is = openStream(path);
        Image img = null;
        if (is != null) {
            try { img = new Image(is); if (img.isError()) img = null; }
            catch (Exception ignored) {}
        }
        if (img == null) {
            img = new Rectangle(fw, fh, Color.TRANSPARENT).snapshot(null, null);
            cols = 1; rows = 1;
        }
        AnimationChannel anim = new AnimationChannel(img, cols, fw, fh,
                Duration.seconds(0.5), 0, cols * rows - 1);
        AnimatedTexture tex = new AnimatedTexture(anim);
        tex.loop();
        return tex;
    }

    // ════════════════════════════════════════════════════════════════
    //  JOUEUR
    // ════════════════════════════════════════════════════════════════

    @Spawns("player")
    public Entity newPlayer(SpawnData data) {
        Texture body = safeTexture(
                "playerShip/bases/fullHealth.png", 48, 48, Color.web("#4488ff"));
        AnimatedTexture engine = safeEngine(
                "playerShip/engines/Main Ship - Engines - Base Engine - Spritesheet.png",
                4, 2, 48, 48);

        Entity e = entityBuilder(data)
                .type(EntityType.PLAYER)
                .view(body)
                .bbox(new HitBox(BoundingShape.box(48, 48)))
                .with(new CollidableComponent(true))
                .with(new HealthComponent(8))
                .with(new PlayerComponent())
                .build();

        e.getViewComponent().addChild(engine);
        engine.setTranslateY(30);
        return e;
    }

    // ════════════════════════════════════════════════════════════════
    //  ENNEMIS
    // ════════════════════════════════════════════════════════════════

    @Spawns("fighter")
    public Entity newFighter(SpawnData data) {
        Texture body = safeTexture(
                "enemyShip/bases/Nairan - Fighter - Base.png", 48, 48, Color.web("#ff4444"));

        Entity e = entityBuilder(data)
                .type(EntityType.ENEMY)
                .view(body)
                .bbox(new HitBox(BoundingShape.box(48, 48)))
                .with(new CollidableComponent(true))
                .with(new HealthComponent(3))
                .with(new FighterComponent())
                .build();

        e.setRotation(180);
        
        // Notifier qu'un ennemi a été créé
        SpaceGameApp.enemySpawned();
        
        return e;
    }

    @Spawns("bomber")
    public Entity newBomber(SpawnData data) {
        Texture body = safeTexture(
                "enemyShip/bases/Nairan - Bomber - Base.png", 56, 56, Color.web("#ff8800"));

        Entity e = entityBuilder(data)
                .type(EntityType.ENEMY)
                .view(body)
                .bbox(new HitBox(BoundingShape.box(56, 56)))
                .with(new CollidableComponent(true))
                .with(new HealthComponent(4))
                .with(new BomberComponent())
                .build();

        e.setRotation(180);
        
        // Notifier qu'un ennemi a été créé
        SpaceGameApp.enemySpawned();
        
        return e;
    }

    // ════════════════════════════════════════════════════════════════
    //  PROJECTILES
    //  Règle : view() + bbox() séparés, jamais viewWithBBox() avec Node brut
    // ════════════════════════════════════════════════════════════════

    @Spawns("playerProjectile")
    public Entity newPlayerProjectile(SpawnData data) {
        // Rectangle cyan lumineux — forme géométrique pure, pas d'image
        Rectangle laser = new Rectangle(4, 22, Color.web("#00ffff"));
        laser.setEffect(new Glow(1.0));

        return entityBuilder(data)
                .type(EntityType.PLAYER_PROJECTILE)
                .view(laser)
                .bbox(new HitBox(BoundingShape.box(4, 22)))
                .with(new CollidableComponent(true))
                .with(new SpaceProjectileComponent(600, true))
                .build();
    }

    @Spawns("rocket")
    public Entity newRocket(SpawnData data) {
        Rectangle r = new Rectangle(5, 14, Color.web("#ff4400"));
        r.setEffect(new Glow(0.8));

        return entityBuilder(data)
                .type(EntityType.ENEMY_PROJECTILE)
                .view(r)
                .bbox(new HitBox(BoundingShape.box(5, 14)))
                .with(new CollidableComponent(true))
                .with(new SpaceProjectileComponent(350, false))
                .build();
    }

    @Spawns("ray")
    public Entity newRay(SpawnData data) {
        Rectangle r = new Rectangle(3, 20, Color.web("#cc00ff"));
        r.setEffect(new Glow(1.0));

        return entityBuilder(data)
                .type(EntityType.ENEMY_PROJECTILE)
                .view(r)
                .bbox(new HitBox(BoundingShape.box(3, 20)))
                .with(new CollidableComponent(true))
                .with(new SpaceProjectileComponent(450, false))
                .build();
    }

    // ════════════════════════════════════════════════════════════════
    //  EFFETS VISUELS
    // ════════════════════════════════════════════════════════════════

    @Spawns("explosion")
    public Entity newExplosion(SpawnData data) {
        Circle circle = new Circle(0);
        circle.setFill(new RadialGradient(
            0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#ffe066")),
            new Stop(0.5, Color.web("#ff6600")),
            new Stop(1, Color.RED)));

        Entity entity = entityBuilder(data)
                .view(circle)
                .with(new com.almasb.fxgl.dsl.components.ExpireCleanComponent(Duration.seconds(0.4)))
                .build();

        entity.addComponent(new com.almasb.fxgl.entity.component.Component() {
            private double t = 0;
            @Override public void onUpdate(double tpf) {
                t += tpf;
                double p = Math.min(t / 0.4, 1.0);
                circle.setRadius(p * 36);
                entity.setOpacity(1.0 - p * p);
            }
        });
        return entity;
    }

    @Spawns("sparks")
    public Entity newSparks(SpawnData data) {
        var emitter = com.almasb.fxgl.particle.ParticleEmitters.newSparkEmitter();
        emitter.setStartColor(Color.web("#ffe066"));
        emitter.setEndColor(Color.web("#ffffff", 0.0));
        emitter.setSize(1.5, 4);
        emitter.setExpireFunction(i -> Duration.seconds(0.3 + Math.random() * 0.2));
        emitter.setVelocityFunction(i -> {
            double a = Math.random() * 2 * Math.PI;
            double s = 60 + Math.random() * 80;
            return new Point2D(Math.cos(a) * s, Math.sin(a) * s);
        });
        emitter.setMaxEmissions(1);
        emitter.setNumParticles(12);

        return entityBuilder(data)
                .with(new com.almasb.fxgl.particle.ParticleComponent(emitter))
                .with(new com.almasb.fxgl.dsl.components.ExpireCleanComponent(Duration.seconds(0.6)))
                .build();
    }

    @Spawns("hitSparks")
    public Entity newHitSparks(SpawnData data) {
        var emitter = com.almasb.fxgl.particle.ParticleEmitters.newSparkEmitter();
        emitter.setStartColor(Color.web("#ff4400"));
        emitter.setEndColor(Color.web("#ffaa00", 0.0));
        emitter.setSize(1, 3);
        emitter.setExpireFunction(i -> Duration.seconds(0.2 + Math.random() * 0.15));
        emitter.setVelocityFunction(i -> {
            double a = Math.random() * 2 * Math.PI;
            double s = 40 + Math.random() * 60;
            return new Point2D(Math.cos(a) * s, Math.sin(a) * s);
        });
        emitter.setMaxEmissions(1);
        emitter.setNumParticles(8);

        return entityBuilder(data)
                .with(new com.almasb.fxgl.particle.ParticleComponent(emitter))
                .with(new com.almasb.fxgl.dsl.components.ExpireCleanComponent(Duration.seconds(0.4)))
                .build();
    }
}
