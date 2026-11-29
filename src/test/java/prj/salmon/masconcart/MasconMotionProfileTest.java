package prj.salmon.masconcart;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MasconMotionProfileTest {
    @Test
    void powerNotchesAccelerateProgressivelyWithGentleLowNotches() {
        MasconMotionProfile profile = new MasconMotionProfile();
        assertEquals(0.005, profile.update(0.0, 1, 0.1), 1e-12);
        assertEquals(0.105, profile.update(0.1, 1, 0.1), 1e-12);
        double[] expectedKmhPerSecond = {4, 8, 12, 14, 16, 18, 20, 22, 24, 26, 28, 30};
        for (int notch = 1; notch <= expectedKmhPerSecond.length; notch++) {
            double speed = 0.0;
            for (int tick = 0; tick < 10; tick++) speed = profile.update(speed, notch, 0.1);
            assertEquals(expectedKmhPerSecond[notch - 1], speed * 80.0, 1e-9);
        }
    }

    @Test
    void everyNotchUses25KmhSpeedStepsWithATopSpeedOf300Kmh() {
        MasconMotionProfile profile = new MasconMotionProfile();
        for (int notch = 1; notch <= MasconMotionProfile.MAX_POWER_NOTCH; notch++) {
            double target = 25.0 * notch / 80.0;
            assertEquals(target, profile.update(0.0, notch, 100.0), 1e-12);
            assertEquals(target, profile.update(target - 0.001, notch, 0.1), 1e-12);
            assertEquals(target * 0.999487, profile.update(target, notch, 0.1), 1e-12);
        }
    }

    @Test
    void extendedPowerNotchesReach300KmhWithoutExceedingIt() {
        MasconMotionProfile profile = new MasconMotionProfile();
        double speed = 0.0;
        double highestSpeed = 0.0;
        for (int step = 0; step < 200; step++) {
            speed = profile.update(speed, 12, 0.1);
            highestSpeed = Math.max(highestSpeed, speed);
            assertTrue(speed * 80.0 <= 300.0);
        }
        assertEquals(300.0, highestSpeed * 80.0, 1e-9);
        assertEquals(12, MasconMotionProfile.MAX_POWER_NOTCH);
        assertEquals(300.0, profile.update(0.0, 12, 100.0) * 80.0, 1e-9);
        assertEquals(profile.update(0.0, 12, 0.1), profile.update(0.0, 13, 0.1), 1e-12);
        assertEquals(300.0 / 80.0 - 0.007, profile.update(300.0 / 80.0, -1, 0.1), 1e-12);
    }

    @Test
    void neutralCoastsGentlyWhileServiceBrakesAndEmergencyStopKeepTheirBehavior() {
        MasconMotionProfile profile = new MasconMotionProfile();
        assertEquals(0.999487, profile.update(1.0, 0, 0.1), 1e-12);
        double coastingSpeed = 1.0;
        for (int step = 0; step < 100; step++) {
            coastingSpeed = profile.update(coastingSpeed, 0, 0.1);
        }
        assertEquals(76.0, coastingSpeed * 80.0, 0.01);
        assertEquals(coastingSpeed, profile.update(1.0, 0, 10.0), 1e-12);
        for (int brake = 1; brake <= 7; brake++) {
            assertEquals(1.0 - 0.007 * brake, profile.update(1.0, -brake, 0.1), 1e-12);
        }
        assertEquals(0.0, profile.update(1.0, -8, 0.1));
        assertEquals(0.0, profile.update(0.001, -7, 0.1));
        assertEquals(0.999487, profile.update(1.0, 1, 0.1), 1e-12);
    }

    @Test
    void loweringPowerNotchAboveTargetOnlyAppliesNaturalCoasting() {
        MasconMotionProfile profile = new MasconMotionProfile();
        double topSpeed = profile.update(0.0, 12, 100.0);
        for (int notch = 1; notch < 12; notch++) {
            assertEquals(profile.update(topSpeed, 0, 0.1),
                    profile.update(topSpeed, notch, 0.1), 1e-12);
        }
        double speed = topSpeed;
        for (int step = 0; step < 100; step++) {
            speed = profile.update(speed, 11, 0.1);
        }
        assertEquals(285.0, speed * 80.0, 0.01);
        assertEquals(profile.update(topSpeed, 0, 10.0), speed, 1e-12);
        assertTrue(speed * 80.0 > 275.0);
        assertTrue(profile.update(274.0 / 80.0, 11, 0.1) > 274.0 / 80.0);
    }

    @Test
    void neutralOrEmergencyStopDoesNotDelayNextPowerApplication() {
        MasconMotionProfile profile = new MasconMotionProfile();
        profile.update(0.5, 0, 0.1);
        assertEquals(0.525, profile.update(0.5, 7, 0.1), 1e-12);
        profile.update(0.5, -8, 0.1);
        assertEquals(0.025, profile.update(0.0, 7, 0.1), 1e-12);
    }
}
