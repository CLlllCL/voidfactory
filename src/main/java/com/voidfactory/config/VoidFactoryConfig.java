package com.voidfactory.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * mod 通用配置（COMMON 类型：客户端与服务端都会读，但只在服务端权威）。
 *
 * <p>1.21 NeoForge 使用 {@link ModConfigSpec.Builder} 构建。
 * 配置文件会自动生成在 {@code config/voidfactory-common.toml}。</p>
 *
 * <p>示例配置项：机器是否需要红石信号、默认生产倍率等。
 * 在代码中读取：{@code VoidFactoryConfig.PRODUCTION_RATE.get()}。</p>
 */
public class VoidFactoryConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue ENABLE_AUTO_OUTPUT;
    public static final ModConfigSpec.IntValue PRODUCTION_RATE;
    public static final ModConfigSpec.BooleanValue SHOW_DEBUG_INFO;

    static {
        BUILDER.comment("Void Factory / 虚空工厂 —— 通用配置")
                .push("general");

        ENABLE_AUTO_OUTPUT = BUILDER
                .comment("机器是否自动向下方容器输出产物", "Whether machines auto-output products to the container below.")
                .define("enableAutoOutput", true);

        PRODUCTION_RATE = BUILDER
                .comment("全局生产速率倍率（1 = 默认速度）", "Global production rate multiplier (1 = default speed).")
                .defineInRange("productionRate", 1, 1, 100);

        BUILDER.pop();

        BUILDER.comment("调试选项 / Debug options")
                .push("debug");

        SHOW_DEBUG_INFO = BUILDER
                .comment("是否在 F3 调试屏上显示虚空工厂相关信息")
                .define("showDebugInfo", false);

        BUILDER.pop();
    }

    public static final ModConfigSpec SPEC = BUILDER.build();

    private VoidFactoryConfig() {
    }
}
