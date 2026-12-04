package me.mrCookieSlime.EmeraldEnchants;

// Compile-time stub for the long-defunct EmeraldEnchants 2.0 API (see CHANGELOG).
public class EmeraldEnchants {

    private static final EmeraldEnchants instance = new EmeraldEnchants();
    private final EnchantmentRegistry registry = new EnchantmentRegistry();

    public static EmeraldEnchants getInstance() {
        return instance;
    }

    public EnchantmentRegistry getRegistry() {
        return registry;
    }
}
