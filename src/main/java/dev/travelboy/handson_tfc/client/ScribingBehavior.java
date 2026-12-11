package dev.travelboy.handson_tfc.client;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

import com.pockyl.diegesis.api.client.StationBehavior;
import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.state.SlotRef;
import org.lwjgl.glfw.GLFW;

import dev.travelboy.handson_tfc.station.ScribingStation;

/**
 * Writing at the scribing table: typed letters become the name, Backspace takes one back, and the name shows on the page node
 * as it is written. The quill bobs with each letter.
 */
final class ScribingBehavior implements StationBehavior {
    private static final String PAGE = "page";
    private static final String QUILL = "quill";
    private final StringBuilder name = new StringBuilder();

    ScribingBehavior(StationView view) {
    }

    @Override
    public boolean onChar(StationView view, char character, int modifiers) {
        if (character < ' ' || name.length() >= ScribingStation.MOST) {
            return false;
        }
        name.append(character);
        changed(view);
        return true;
    }

    @Override
    public boolean onKey(StationView view, int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !name.isEmpty()) {
            name.setLength(name.length() - 1);
            changed(view);
            return true;
        }
        return false;
    }

    private void changed(StationView view) {
        CompoundTag data = new CompoundTag();
        data.putString(ScribingStation.TEXT, name.toString());
        view.sendAction(ScribingStation.ACTION_NAME, data);
        view.node(QUILL).ifPresent(node -> node.shake(0.4F, 0.15F));
        show(view);
    }

    @Override
    public void tick(StationView view) {
        show(view);
    }

    private void show(StationView view) {
        boolean item = !view.state().getItem(SlotRef.of(ScribingStation.ITEM, 0)).isEmpty();
        Component text = name.isEmpty()
                ? Component.translatable(item ? "handson_tfc.scribing.type" : "handson_tfc.scribing.lay")
                : Component.literal(name.toString());
        view.node(PAGE).ifPresent(node -> node.setTooltip(text));
    }
}
