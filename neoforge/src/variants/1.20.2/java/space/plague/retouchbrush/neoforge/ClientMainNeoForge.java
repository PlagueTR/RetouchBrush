package space.plague.retouchbrush.neoforge;

import space.plague.retouchbrush.ClientMain;
import space.plague.retouchbrush.config.gui.GeneralOptionsScreen;

import net.neoforged.fml.ModList;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.neoforge.client.ConfigScreenHandler;

final class ClientMainNeoForge {

    private ClientMainNeoForge() {
    }

    static void init() {
        ClientMain.init();

        if (ModList.get().isLoaded("cloth_config")) {
            ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                    () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> GeneralOptionsScreen.getConfigBuilder().build()));
        }
    }

}
