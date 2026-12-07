package enigma.swordworks.client;

import enigma.swordworks.block.AlloyFurnaceMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public final class AlloyFurnaceScreen extends AbstractContainerScreen<AlloyFurnaceMenu> {

    private final Button[] buttons = new Button[1];

    public AlloyFurnaceScreen(AlloyFurnaceMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 198);
        inventoryLabelY = 104;
    }

    @Override
    protected void init() {
        super.init();
        addButton(AlloyFurnaceMenu.START, "Start", 120, 72, 48);
        updateButtons();
    }
    private void addButton(int id, String label, int x, int y, int width) {
        buttons[id] = addRenderableWidget(
                Button.builder(Component.literal(label), button -> {
                    if (minecraft.gameMode != null) {
                        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
                    }
                }).bounds(leftPos + x, topPos + y, width, 18).build()
        );
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        updateButtons();
    }

    private void updateButtons() {
        for (int id = 0; id < buttons.length; id++) {
            buttons[id].active = menu.canPress(id);
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractBackground(graphics, mouseX, mouseY, delta);

        int x = leftPos;
        int y = topPos;
        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFF494541);
        graphics.fill(x + 2, y + 2, x + imageWidth - 2, y + imageHeight - 2, 0xFFD7CFC3);

        for (Slot slot : menu.slots) {
            int sx = x + slot.x;
            int sy = y + slot.y;
            graphics.fill(sx - 1, sy - 1, sx + 17, sy + 17, 0xFFF4EDE3);
            graphics.fill(sx - 1, sy - 1, sx + 16, sy + 16, 0xFF726C65);
        }

        int pipe = 0xFF645D54;

        for (int rowY : new int[]{28, 50, 72}) {
            graphics.fill(x + 28, y + rowY - 1, x + 53, y + rowY + 2, pipe);
        }
        graphics.fill(x + 51, y + 28, x + 54, y + 74, pipe);
        graphics.fill(x + 53, y + 49, x + 63, y + 52, pipe);

        int arrowX = x + 63;
        int arrowY = y + 50;
        int arrowWidth = 78;
        int filled = arrowWidth * menu.progress() / 100;

        for (int column = 0; column < arrowWidth; column++) {
            int halfHeight = column < 61 ? 4 : 17 - (column - 61);
            int color = column < filled ? 0xFFEBA345 : 0xFF81786C;
            graphics.fill(arrowX + column, arrowY - halfHeight, arrowX + column + 1, arrowY + halfHeight + 1, color);
        }

        int outer = menu.isLit() ? 0xFFDA6C25 : 0xFF797168;
        int inner = menu.isLit() ? 0xFFFFCE59 : 0xFFAAA195;
        graphics.fill(x + 94, y + 59, x + 100, y + 67, outer);
        graphics.fill(x + 96, y + 56, x + 99, y + 64, outer);
        graphics.fill(x + 96, y + 62, x + 99, y + 67, inner);
    }
}