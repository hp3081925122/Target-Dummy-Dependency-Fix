package org.hp.target_dummy_dependency_fix.compat.util.math;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.Locale;

public final class ColorUtils {
    // 提供 Target Dummy 2.1.2 当前访问的 RGB_CODEC，并保持 Moonlight 颜色配置格式。
    public static final Codec<Integer> RGB_CODEC = Codec.either(
            Codec.INT,
            Codec.STRING.flatXmap(
                    ColorUtils::isValidStringOrError,
                    value -> isValidStringOrError(value).map(ColorUtils::formatString))
    ).xmap(
            either -> either.map(integer -> integer, value -> Integer.parseUnsignedInt(value, 16)),
            value -> Either.right("#" + String.format(Locale.ROOT, "%06X", value))
    );

    private ColorUtils() {
    }

    // 检查配置中的颜色字符串，并去除可选的十六进制前缀。
    public static DataResult<String> isValidStringOrError(String value) {
        String digits = value;
        if (value.startsWith("0x")) {
            digits = value.substring(2);
        } else if (value.startsWith("#")) {
            digits = value.substring(1);
        }
        if (digits.length() > 8) {
            return DataResult.error(() -> "Invalid color format: hexadecimal value must contain at most 8 digits");
        }
        try {
            Integer.parseUnsignedInt(digits, 16);
            return DataResult.success(digits);
        } catch (NumberFormatException exception) {
            return DataResult.error(() -> "Invalid color format: expected hexadecimal text or an integer");
        }
    }

    // 提供目标模组可能调用的颜色字符串校验方法。
    public static boolean isValidString(String value) {
        return isValidStringOrError(value).result().isPresent();
    }

    // 将合法颜色字符串统一为带井号的大写格式。
    private static String formatString(String value) {
        return "#" + value.toUpperCase(Locale.ROOT);
    }
}
