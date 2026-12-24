package org.hp.target_dummy_dependency_fix;

import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import org.hp.target_dummy_dependency_fix.compat.platform.PlatHelper;

@Mod(TargetDummyDependencyFix.MOD_ID)
public final class TargetDummyDependencyFix {
    public static final String MOD_ID = "target_dummy_dependency_fix";

    public TargetDummyDependencyFix() {
        if (PlatHelper.getPhysicalSide() == PlatHelper.Side.CLIENT && PlatHelper.isModLoaded("moonlight")) {
            LegacyColorConfig.migrate(FMLPaths.CONFIGDIR.get().resolve("dummmmmmy-client.toml"));
        }
    }
}
