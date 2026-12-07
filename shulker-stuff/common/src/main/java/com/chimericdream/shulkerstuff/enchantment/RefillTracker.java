package com.chimericdream.shulkerstuff.enchantment;

/** Implemented on {@code ServerPlayer} by a mixin. */
public interface RefillTracker {
    /** Runs an inventory change that must not cause a refill if it empties a hand. */
    void ss$changeWithoutRefill(Runnable change);
}
