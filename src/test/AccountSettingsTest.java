package test;

import main.AccountSettings;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AccountSettingsTest {

    @Test
    public void testAccountStartsWithoutSavingsGoal() {
        AccountSettings settings = new AccountSettings();

        assertEquals(0.0, settings.getSavingsGoal(), 0.01);
        assertEquals(0.0, settings.getSavingsGoalProgressPercent(125), 0.01);
    }

    @Test
    public void testSavingsGoalCanBeSetAndChanged() {
        AccountSettings settings = new AccountSettings();

        settings.setSavingsGoal(500);
        assertEquals(500.0, settings.getSavingsGoal(), 0.01);
        assertEquals(25.0, settings.getSavingsGoalProgressPercent(125), 0.01);

        settings.setSavingsGoal(750.50);
        assertEquals(750.50, settings.getSavingsGoal(), 0.01);
    }

    @Test
    public void testInvalidSavingsGoalsAreRejected() {
        AccountSettings settings = new AccountSettings();
        settings.setSavingsGoal(500);
        double[] invalidGoals = {
                0, -50, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY
        };

        for (double goal : invalidGoals) {
            assertThrows(IllegalArgumentException.class, () -> settings.setSavingsGoal(goal));
            assertEquals(500.0, settings.getSavingsGoal(), 0.01);
        }
    }

    @Test
    public void testNoAlertByDefault() {
        AccountSettings settings = new AccountSettings();
        assertFalse(settings.isLowBalance(0));
    }

    @Test
    public void testBalanceBelowThreshold() {
        AccountSettings settings = new AccountSettings();
        settings.setLowBalanceThreshold(50);

        assertTrue(settings.isLowBalance(40));
    }

    @Test
    public void testBalanceAboveThreshold() {
        AccountSettings settings = new AccountSettings();
        settings.setLowBalanceThreshold(50);

        assertFalse(settings.isLowBalance(100));
    }

    @Test
    public void testBalanceEqualToThreshold() {
        AccountSettings settings = new AccountSettings();
        settings.setLowBalanceThreshold(50);

        assertFalse(settings.isLowBalance(50));
    }

    @Test
    public void testUpdateThreshold() {
        AccountSettings settings = new AccountSettings();
        settings.setLowBalanceThreshold(50);
        assertFalse(settings.isLowBalance(75));

        settings.setLowBalanceThreshold(100);
        assertTrue(settings.isLowBalance(75));
    }

    @Test
    public void testDisableAlert() {
        AccountSettings settings = new AccountSettings();
        settings.setLowBalanceThreshold(50);
        assertTrue(settings.isLowBalance(20));

        settings.disableLowBalanceAlert();
        assertFalse(settings.isLowBalance(20));
    }

    @Test
    public void testNegativeThresholdRejected() {
        AccountSettings settings = new AccountSettings();
        settings.setLowBalanceThreshold(50);

        assertThrows(IllegalArgumentException.class, () -> settings.setLowBalanceThreshold(-10));
        assertTrue(settings.isLowBalance(0));
    }

    @Test
    public void testZeroThresholdAllowed() {
        AccountSettings settings = new AccountSettings();

        assertDoesNotThrow(() -> settings.setLowBalanceThreshold(0));
        assertFalse(settings.isLowBalance(0));
    }
}
