package prj.salmon.masconcart;

import java.util.Collection;

/** Identifies carts that should return to vanilla when mascon stops. */
final class MasconTrainPolicy {
    /** Scoreboard tag put on a vanilla minecart when this plugin converts it for mascon. */
    static final String CONVERTED_TAG = "masconcart_converted";
    /** Scoreboard tag Click-to-Minecart puts on the minecart it spawns for one rider. */
    static final String CLICK_TO_MINECART_TAG = "cminecart";
    private MasconTrainPolicy() {}

    /**
     * Only these carts go back to vanilla when mascon is off. TrainCarts converts every spawned minecart when
     * allMinecartsAreTrainCarts is on, so Click-to-Minecart carts are TrainCarts members before anyone boards them.
     * Everything else is a TrainCarts train, which keeps its group and properties.
     */
    static boolean isPlayerCart(Collection<String> scoreboardTags) {
        return scoreboardTags.contains(CONVERTED_TAG) || scoreboardTags.contains(CLICK_TO_MINECART_TAG);
    }

}
