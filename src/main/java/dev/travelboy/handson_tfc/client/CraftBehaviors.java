package dev.travelboy.handson_tfc.client;

import java.util.Optional;

import net.minecraft.nbt.CompoundTag;

import com.pockyl.diegesis.api.client.StationBehavior;
import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.event.SceneEvent;
import org.joml.Vector3f;

import dev.travelboy.handson_tfc.station.CraftStations;

/** The hands at the loom and at the hide. */
final class CraftBehaviors {
    private CraftBehaviors() {
    }

    /** The shuttle: held and drawn across the warp, at least eight pixels one way, is one pass. */
    static final class Loom implements StationBehavior {
        private static final String SHUTTLE = "shuttle";
        private static final float ACROSS = 8.0F;
        private float startX = Float.NaN;

        Loom(StationView view) {
        }

        @Override
        public void onEvent(StationView view, SceneEvent event) {
            if (!(event instanceof SceneEvent.Stroke stroke) || !SHUTTLE.equals(stroke.node())) {
                return;
            }
            switch (stroke.phase()) {
                case START -> startX = stroke.point().x();
                case MOVE -> {
                    if (!Float.isNaN(startX) && Math.abs(stroke.point().x() - startX) >= ACROSS) {
                        view.sendAction(CraftStations.ACTION_WEAVE, new CompoundTag());
                        view.playGesture("press");
                        startX = stroke.point().x();
                    }
                }
                case END -> startX = Float.NaN;
                default -> {
                }
            }
        }
    }

    /** The knife over the hide: every patch of TFC's four by four the cursor crosses while the button is held is scraped. */
    static final class Scraping implements StationBehavior {
        private static final String HIDE = "hide";
        private static final float SURFACE = 1.0F;
        private boolean scraping;
        private int lastCell = -1;
        private float lastX = Float.NaN;
        private float lastZ = Float.NaN;

        Scraping(StationView view) {
        }

        @Override
        public void onEvent(StationView view, SceneEvent event) {
            if (event instanceof SceneEvent.Stroke stroke && HIDE.equals(stroke.node())) {
                switch (stroke.phase()) {
                    case START -> scraping = true;
                    case END -> {
                        scraping = false;
                        lastCell = -1;
                    }
                    default -> {
                    }
                }
            }
        }

        @Override
        public void frame(StationView view, float deltaSeconds) {
            if (!scraping) {
                lastX = Float.NaN;
                return;
            }
            Optional<Vector3f> at = view.cursorOn(SURFACE);
            if (at.isEmpty()) {
                return;
            }
            float x = at.get().x() / 16.0F;
            float z = at.get().z() / 16.0F;
            // A quick stroke crosses several patches between two frames: every patch on the way is scraped.
            float fromX = Float.isNaN(lastX) ? x : lastX;
            float fromZ = Float.isNaN(lastX) ? z : lastZ;
            int steps = Math.max(1, (int) Math.ceil(Math.max(Math.abs(x - fromX), Math.abs(z - fromZ)) * 16.0F));
            for (int i = 1; i <= steps; i++) {
                float px = fromX + (x - fromX) * i / steps;
                float pz = fromZ + (z - fromZ) * i / steps;
                if (px < 0 || px >= 1 || pz < 0 || pz >= 1) {
                    continue;
                }
                int cell = (int) (px * 4) + 4 * (int) (pz * 4);
                if (cell != lastCell) {
                    lastCell = cell;
                    CompoundTag data = new CompoundTag();
                    data.putFloat(CraftStations.X, px);
                    data.putFloat(CraftStations.Z, pz);
                    view.sendAction(CraftStations.ACTION_SCRAPE, data);
                }
            }
            lastX = x;
            lastZ = z;
        }
    }
}
