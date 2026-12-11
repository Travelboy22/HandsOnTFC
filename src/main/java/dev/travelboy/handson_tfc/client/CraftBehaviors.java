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
                return;
            }
            Optional<Vector3f> at = view.cursorOn(SURFACE);
            if (at.isEmpty()) {
                return;
            }
            float x = at.get().x() / 16.0F;
            float z = at.get().z() / 16.0F;
            if (x < 0 || x >= 1 || z < 0 || z >= 1) {
                return;
            }
            int cell = (int) (x * 4) + 4 * (int) (z * 4);
            if (cell != lastCell) {
                lastCell = cell;
                CompoundTag data = new CompoundTag();
                data.putFloat(CraftStations.X, x);
                data.putFloat(CraftStations.Z, z);
                view.sendAction(CraftStations.ACTION_SCRAPE, data);
            }
        }
    }
}
