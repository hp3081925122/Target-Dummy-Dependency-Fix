package org.hp.target_dummy_dependency_fix.compat.util.math;

import com.mojang.serialization.Codec;

public final class ColorUtils {
    public static final Codec<Integer> CODEC = Codec.INT;

    private ColorUtils() {
    }
}
