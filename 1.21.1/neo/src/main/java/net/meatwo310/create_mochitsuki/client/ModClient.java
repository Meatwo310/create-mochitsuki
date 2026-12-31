package net.meatwo310.create_mochitsuki.client;

import net.createmod.ponder.foundation.PonderIndex;
import net.meatwo310.create_mochitsuki.Constants;
import net.meatwo310.create_mochitsuki.client.mdk.config.KeyedConfigScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = Constants.MODID, dist = Dist.CLIENT)
public class ModClient {
    public ModClient(IEventBus modEventBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) ->
                new ConfigurationScreen(mod, parent, KeyedConfigScreen::new)
        );
        modEventBus.addListener(FMLClientSetupEvent.class, event ->
                event.enqueueWork(() -> PonderIndex.addPlugin(new MochitsukiPonderPlugin()))
        );
    }
}
