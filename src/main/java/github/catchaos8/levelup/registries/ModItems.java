package github.catchaos8.levelup.registries;

import github.catchaos8.levelup.items.OrbOfReconstruction;
import github.catchaos8.levelup.items.OrbOfTheVoid;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("levelup");

    public static final DeferredItem<OrbOfTheVoid> ORB_OF_THE_VOID =
            ITEMS.registerItem("orb_of_the_void", OrbOfTheVoid::new);
    public static final DeferredItem<OrbOfReconstruction> ORB_OF_RECONSTRUCTION =
            ITEMS.registerItem("orb_of_reconstruction", OrbOfReconstruction::new);
}
