package com.voidfactory.data;

import com.voidfactory.VoidFactory;
import net.minecraft.data.DataGenerator;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

/**
 * 数据生成（datagen）入口。
 *
 * <p>运行 {@code gradlew runData} 会触发 {@link GatherDataEvent}，自动产出以下资源到
 * {@code src/generated/resources/}（已被 build.gradle 加入主资源集）：
 * <ul>
 *   <li>方块状态/模型 JSON（{@code assets/voidfactory/blockstates/}, {@code models/}）</li>
 *   <li>物品模型 JSON</li>
 *   <li>语言文件（en_us）</li>
 *   <li>配方、战利品表、标签（{@code data/voidfactory/}）</li>
 * </ul>
 * 避免手写大量 JSON，是科技向 mod 的标准做法。</p>
 *
 * <p>未来添加 Provider 的模板：
 * <pre>{@code
 * generator.addProvider(event.includeClient(),
 *         new VoidBlockStateProvider(packOutput, event.getExistingFileHelper()));
 * generator.addProvider(event.includeClient(),
 *         new VoidItemModelProvider(packOutput, event.getExistingFileHelper()));
 * generator.addProvider(event.includeClient(),
 *         new VoidLanguageProvider(packOutput, VoidFactory.MODID, "en_us"));
 * generator.addProvider(event.includeServer(),
 *         new VoidRecipeProvider(packOutput, lookupProvider));
 * }</pre></p>
 */
@EventBusSubscriber(modid = VoidFactory.MODID)
public class DataGenerators {

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();

        // 当前框架为空，未来在此挂载各个 Provider。
        VoidFactory.LOGGER.debug("Void Factory gatherData hook reached (no providers registered yet).");
    }

    private DataGenerators() {
    }
}
