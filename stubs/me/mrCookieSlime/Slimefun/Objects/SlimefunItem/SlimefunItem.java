package me.mrCookieSlime.Slimefun.Objects.SlimefunItem;

import org.bukkit.inventory.ItemStack;

import me.mrCookieSlime.Slimefun.Lists.RecipeType;
import me.mrCookieSlime.Slimefun.Objects.Category;
import me.mrCookieSlime.Slimefun.Objects.SlimefunItem.handlers.ItemInteractionHandler;

// Compile-time stub for the long-defunct Slimefun 3.6 API (see CHANGELOG).
public class SlimefunItem {

    private final String name;

    public SlimefunItem(Category category, ItemStack item, String name, RecipeType recipeType, ItemStack[] recipe) {
        this.name = name;
    }

    public SlimefunItem(Category category, ItemStack item, String name, RecipeType recipeType, ItemStack[] recipe, ItemStack output) {
        this.name = name;
    }

    public void register() {
    }

    public void register(ItemInteractionHandler handler) {
    }

    public String getName() {
        return this.name;
    }

    public ItemStack getItem() {
        return null;
    }

    public static ItemStack getItem(String name) {
        return null;
    }

    public static SlimefunItem getByName(String name) {
        return null;
    }
}
