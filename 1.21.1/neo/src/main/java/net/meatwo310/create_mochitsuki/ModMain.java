package net.meatwo310.create_mochitsuki;

import net.meatwo310.create_mochitsuki.config.ModConfigs;
import net.meatwo310.create_mochitsuki.mdk.config.PlatformConfigRegistrar;
import net.meatwo310.create_mochitsuki.mdk.config.VersionedConfigSpec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(Constants.MODID)
public class ModMain {
    public ModMain(IEventBus modEventBus, ModContainer modContainer) {
        Constants.LOGGER.debug(Constants.INITIALIZING, ModUtils.loc("1.21.1-neo"));
        ModContent.register(modEventBus);
        PlatformConfigRegistrar.registerAll(modContainer, VersionedConfigSpec.bindAll(ModConfigs.ALL));
    }
}
