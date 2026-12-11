package com.ntmspace.jei;

//? if jei && fabric {
/*import com.ntmspace.NtmSpace;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;

/^* NTM: Space's JEI plugin on Fabric (the {@code jei_mod_plugin} entrypoint); the body is {@link SpaceJeiCommon}. ^/
@JeiPlugin
public class SpaceJeiPluginFabric implements IModPlugin {

    private static final ResourceLocation UID = dev.golem.core.Ids.of(NtmSpace.MOD_ID, "jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        SpaceJeiCommon.registerCategories(registration);
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        SpaceJeiCommon.registerRecipes(registration);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        SpaceJeiCommon.registerCatalysts(registration);
    }
}
*///?}
