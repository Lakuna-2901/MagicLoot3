package me.mrCookieSlime.EmeraldEnchants;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.inventory.ItemStack;

// Compile-time stub for the long-defunct EmeraldEnchants 2.0 API (see CHANGELOG).
public class EnchantmentRegistry {
    public List<CustomEnchantment> getEnchantments() {
        return new ArrayList<>();
    }

    public boolean isApplicable(ItemStack item, CustomEnchantment enchantment) {
        return false;
    }

    public void applyEnchantment(ItemStack item, CustomEnchantment enchantment, int level) {
    }
}
