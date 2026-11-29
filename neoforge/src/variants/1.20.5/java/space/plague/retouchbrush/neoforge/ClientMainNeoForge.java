package space.plague.retouchbrush.neoforge;

import space.plague.retouchbrush.ClientMain;
import space.plague.retouchbrush.config.gui.GeneralOptionsScreen;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

final class ClientMainNeoForge {

    private ClientMainNeoForge() {
    }

    static void init(ModContainer container) {
        ClientMain.init();

        if (ModList.get().isLoaded("cloth_config")) {
            container.registerExtensionPoint(IConfigScreenFactory.class,
                    (minecraft, parent) -> GeneralOptionsScreen.getConfigBuilder().build());
        }
    }

}
