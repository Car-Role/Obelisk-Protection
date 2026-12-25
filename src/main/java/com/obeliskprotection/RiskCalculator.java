package com.obeliskprotection;

import java.util.Comparator;
import java.util.PriorityQueue;

/**
 * Adds up what a player would lose on death: everything carried, minus the most
 * valuable items that are kept. Items of a stack are kept one by one, the same way
 * the game does it, so a stack never counts as a single kept item.
 */
class RiskCalculator
{
    private final int keptItems;
    // The unit prices of the items kept so far, cheapest first
    private final PriorityQueue<Long> kept = new PriorityQueue<>(Comparator.naturalOrder());
    // A long, because a maxed account can carry more than Integer.MAX_VALUE gp
    private long total;

    RiskCalculator(int keptItems)
    {
        this.keptItems = keptItems;
    }

    void add(long unitPrice, int quantity)
    {
        if (unitPrice <= 0 || quantity <= 0)
        {
            return;
        }

        total += unitPrice * quantity;
        for (int i = 0; i < Math.min(quantity, keptItems); i++)
        {
            kept.add(unitPrice);
            if (kept.size() > keptItems)
            {
                kept.poll();
            }
        }
    }

    /**
     * Adds something that is always lost, such as the runes in a rune pouch
     */
    void addAlwaysLost(long unitPrice, int quantity)
    {
        total += Math.max(0, unitPrice) * Math.max(0, quantity);
    }

    long getRisk()
    {
        return total - kept.stream().mapToLong(Long::longValue).sum();
    }
}
