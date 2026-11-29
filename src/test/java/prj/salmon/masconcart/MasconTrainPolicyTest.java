package prj.salmon.masconcart;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class MasconTrainPolicyTest {
    @Test
    void onlyConvertedAndClickToMinecartCartsGoBackToVanilla() {
        assertTrue(MasconTrainPolicy.isPlayerCart(Set.of(MasconTrainPolicy.CONVERTED_TAG)));
        assertTrue(MasconTrainPolicy.isPlayerCart(Set.of(MasconTrainPolicy.CLICK_TO_MINECART_TAG, "other")));
        assertFalse(MasconTrainPolicy.isPlayerCart(Set.of()));
        assertFalse(MasconTrainPolicy.isPlayerCart(Set.of("other", "mascon")));
    }
}
