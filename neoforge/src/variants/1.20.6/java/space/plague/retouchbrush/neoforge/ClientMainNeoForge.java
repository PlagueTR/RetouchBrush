package space.plague.retouchbrush.neoforge;

import space.plague.retouchbrush.ClientMain;
import space.plague.retouchbrush.Main;
import space.plague.retouchbrush.config.gui.GeneralOptionsScreen;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = Main.MOD_ID, dist = Dist.CLIENT)
public final class ClientMainNeoForge {

    public ClientMainNeoForge(ModContainer container) {
        ClientMain.init();

        if (ModList.get().isLoaded("cloth_config")) {
            container.registerExtensionPoint(IConfigScreenFactory.class,
                    (modContainer, parent) -> GeneralOptionsScreen.getConfigBuilder().build());
        }
    }

}
