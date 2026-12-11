package com.rhythm.dragon_vehicle_deployer.menu;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenuTypes {
   public static final DeferredRegister<MenuType<?>> REGISTRY = DeferredRegister.create(Registries.MENU, "dragonrise_reforge");
   public static final DeferredHolder<MenuType<?>, MenuType<DeployerConfigMenu>> DEPLOYER_CONFIG_MENU = REGISTRY.register(
      "deployer_config_menu", () -> IMenuTypeExtension.create((windowId, inv, data) -> {
         BlockPos pos = data.readBlockPos();
         return new DeployerConfigMenu(windowId, inv, pos);
      })
   );
}
