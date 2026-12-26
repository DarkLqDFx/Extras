package work.lqdfxnet.extras.menu;

import net.blay09.mods.balm.core.BalmHolderRegistration;
import net.blay09.mods.balm.core.BalmRegistrar;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import work.lqdfxnet.extras.menu.custom.BackpackMenu;
import work.lqdfxnet.extras.menu.custom.DuctMenu;
import work.lqdfxnet.extras.menu.custom.FilteredHopperMenu;
import work.lqdfxnet.extras.menu.custom.MagnetFilterMenu;
import work.lqdfxnet.extras.menu.custom.SawmillMenu;
import work.lqdfxnet.extras.menu.custom.StoneCrusherMenu;

import java.util.function.BiFunction;
import java.util.function.Supplier;

/**
 * Plain vanilla menu types: the client side menu gets everything it needs from slots and data slots,
 * so nothing extra is sent when a menu opens.
 */
public class ModMenuTypes {
    public static Supplier<MenuType<StoneCrusherMenu>> STONE_CRUSHER_MENU;
    public static Supplier<MenuType<SawmillMenu>> SAWMILL_MENU;
    public static Supplier<MenuType<FilteredHopperMenu>> FILTERED_HOPPER_MENU;
    public static Supplier<MenuType<DuctMenu>> DUCT_MENU;
    public static Supplier<MenuType<MagnetFilterMenu>> MAGNET_FILTER_MENU;
    public static Supplier<MenuType<BackpackMenu>> BACKPACK_MENU;
    public static Supplier<MenuType<BackpackMenu>> UPGRADED_BACKPACK_MENU;
    public static Supplier<MenuType<BackpackMenu>> ENDER_PACK_MENU;

    public static void initialize(BalmRegistrar.Scoped<MenuType<?>> menus) {
        STONE_CRUSHER_MENU = registerMenuType(menus, "stone_crusher_menu", StoneCrusherMenu::new);
        SAWMILL_MENU = registerMenuType(menus, "sawmill_menu", SawmillMenu::new);
        FILTERED_HOPPER_MENU = registerMenuType(menus, "filtered_hopper_menu", FilteredHopperMenu::new);
        DUCT_MENU = registerMenuType(menus, "duct_menu", DuctMenu::new);
        MAGNET_FILTER_MENU = registerMenuType(menus, "magnet_filter_menu", MagnetFilterMenu::new);
        BACKPACK_MENU = registerMenuType(menus, "backpack_menu", BackpackMenu::basic);
        UPGRADED_BACKPACK_MENU = registerMenuType(menus, "upgraded_backpack_menu", BackpackMenu::upgraded);
        ENDER_PACK_MENU = registerMenuType(menus, "ender_pack_menu", BackpackMenu::ender);
    }

    @SuppressWarnings("unchecked")
    private static <T extends AbstractContainerMenu> Supplier<MenuType<T>> registerMenuType(BalmRegistrar.Scoped<MenuType<?>> menus, String name,
                                                                                            BiFunction<Integer, Inventory, T> factory) {
        BalmHolderRegistration<MenuType<?>> registration = menus.register(name,
                id -> new MenuType<>(factory::apply, FeatureFlags.VANILLA_SET));
        Holder<MenuType<?>> holder = registration.asHolder();
        return () -> (MenuType<T>) holder.value();
    }
}
