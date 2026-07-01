package com.stablium.entity;

import com.stablium.Stablium;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;

import java.util.Comparator;
import java.util.List;

public final class EntityPrioritizer {
    private EntityPrioritizer() {}

    public static final Comparator<Entity> ENTITY_PRIORITY_COMPARATOR = (a, b) ->
        Integer.compare(getPriority(a), getPriority(b));

    public static void sort(List<Entity> list) {
        if (!Stablium.CONFIG.enableEntityPrioritizer.get()) return;
        if (list.size() < 2) return;
        list.sort(ENTITY_PRIORITY_COMPARATOR);
    }

    private static int getPriority(Entity entity) {
        if (entity instanceof Player) return 0;
        if (entity instanceof Enemy) return 1;
        if (entity instanceof Animal || entity instanceof AmbientCreature) return 2;
        if (entity instanceof ItemEntity) return 3;
        if (entity instanceof ExperienceOrb) return 4;
        if (entity instanceof FallingBlockEntity) return 5;
        if (entity instanceof Projectile) return 6;
        if (entity instanceof ArmorStand || entity instanceof Painting) return 7;
        if (entity instanceof EndCrystal || entity instanceof EnderDragonPart) return 8;
        return 9;
    }
}
