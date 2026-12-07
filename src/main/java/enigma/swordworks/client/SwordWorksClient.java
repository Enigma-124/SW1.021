package enigma.swordworks.client;

import enigma.swordworks.SwordWorks;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.MenuScreens;

public final class SwordWorksClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MenuScreens.register(SwordWorks.ALLOY_FURNACE_MENU,AlloyFurnaceScreen::new);
    }
}