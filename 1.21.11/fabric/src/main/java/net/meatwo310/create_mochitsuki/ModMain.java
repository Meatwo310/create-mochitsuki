package net.meatwo310.create_mochitsuki;

import net.fabricmc.api.ModInitializer;
import net.meatwo310.create_mochitsuki.config.ModConfigs;
import net.meatwo310.create_mochitsuki.mdk.config.PlatformConfigRegistrar;
import net.meatwo310.create_mochitsuki.mdk.config.VersionedConfigSpec;

public class ModMain implements ModInitializer {
    @Override
    public void onInitialize() {
        Constants.LOGGER.debug(Constants.INITIALIZING, ModUtils.loc("1.21.11-fabric"));
        PlatformConfigRegistrar.registerAll(Constants.MODID, VersionedConfigSpec.bindAll(ModConfigs.ALL));
    }
}
