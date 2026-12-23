package work.lqdfxnet.extras.menu;

import net.neoforged.neoforge.network.ExtendedMenuSupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import work.lqdfxnet.extras.menu.custom.DuctMenu;
import work.lqdfxnet.extras.menu.custom.FilteredHopperMenu;
import work.lqdfxnet.extras.menu.custom.SawmillMenu;
import work.lqdfxnet.extras.menu.custom.StoneCrusherMenu;
import work.lqdfxnet.extras.lqdfxsextras;

public class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, lqdfxsextras.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<StoneCrusherMenu>> STONE_CRUSHER_MENU =
            registerMenuType("stone_crusher_menu", StoneCrusherMenu::new);

    public static final DeferredHolder<MenuType<?>, MenuType<SawmillMenu>> SAWMILL_MENU =
            registerMenuType("sawmill_menu", SawmillMenu::new);

    public static final DeferredHolder<MenuType<?>, MenuType<FilteredHopperMenu>> FILTERED_HOPPER_MENU =
            registerMenuType("filtered_hopper_menu", FilteredHopperMenu::new);

    public static final DeferredHolder<MenuType<?>, MenuType<DuctMenu>> DUCT_MENU =
            registerMenuType("duct_menu", DuctMenu::new);

    private static <T extends AbstractContainerMenu> DeferredHolder<MenuType<?>, MenuType<T>> registerMenuType(String name,
                                                                                                               ExtendedMenuSupplier<T> factory) {
        return MENUS.register(name, () -> IMenuTypeExtension.create(factory));
    }

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}