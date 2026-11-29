package space.plague.retouchbrush.fabric;

import space.plague.retouchbrush.ClientMain;

import net.fabricmc.api.ClientModInitializer;

public final class ClientMainFabric implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientMain.init();
    }

}
