package com.redabysslucia.dragonrise_reforge.item;

import com.atsuishio.superbwarfare.item.misc.AbstractDeployerItem;
import com.redabysslucia.dragonrise_reforge.entities.special.AttackDroneEntity;
import com.redabysslucia.dragonrise_reforge.init.ModEntities;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;

public class AttackDroneDeployerItem extends AbstractDeployerItem {
   public AttackDroneDeployerItem(Properties properties) {
      super(properties);
   }

   public Entity spawnDeployedEntity(Level level, Player player) {
      return new AttackDroneEntity((EntityType<? extends AttackDroneEntity>)ModEntities.ATTACK_DRONE.get(), level);
   }
}
