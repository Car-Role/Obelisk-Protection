package com.obeliskprotection;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import net.runelite.api.SkullIcon;
import org.junit.Test;

public class RiskCalculatorTest
{
    private static final int M = 1_000_000;

    @Test
    public void keepsTheThreeMostValuableItems()
    {
        RiskCalculator risk = new RiskCalculator(3);
        risk.add(5, 1);
        risk.add(100, 1);
        risk.add(7, 1);
        risk.add(300, 1);
        risk.add(200, 1);
        assertEquals(12, risk.getRisk());
    }

    @Test
    public void smallStacksAreNotKeptAsOneItem()
    {
        // Three stacks of 3 noted items: only 3 of the 9 are kept
        RiskCalculator risk = new RiskCalculator(3);
        risk.add(50 * M, 3);
        risk.add(50 * M, 3);
        risk.add(50 * M, 3);
        assertEquals(300L * M, risk.getRisk());
    }

    @Test
    public void largeStackLosesAllButThree()
    {
        RiskCalculator risk = new RiskCalculator(3);
        risk.add(1000, 10);
        assertEquals(7000, risk.getRisk());
    }

    @Test
    public void skulledKeepsNothing()
    {
        RiskCalculator risk = new RiskCalculator(0);
        risk.add(1000, 2);
        assertEquals(2000, risk.getRisk());
        assertTrue(ObeliskProtectionPlugin.keepsNothing(SkullIcon.SKULL));
        assertFalse(ObeliskProtectionPlugin.keepsNothing(SkullIcon.SKULL_FIGHT_PIT));
        assertFalse(ObeliskProtectionPlugin.keepsNothing(SkullIcon.NONE));
    }

    @Test
    public void pouchRunesAreNeverKept()
    {
        RiskCalculator risk = new RiskCalculator(3);
        risk.add(10, 1);
        risk.addAlwaysLost(400, 1000);
        assertEquals(400_000, risk.getRisk());
    }

    @Test
    public void doesNotOverflow()
    {
        RiskCalculator risk = new RiskCalculator(3);
        risk.add(2_000_000_000, 5);
        assertEquals(4_000_000_000L, risk.getRisk());
    }
}
