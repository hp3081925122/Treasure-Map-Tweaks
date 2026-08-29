package org.hp.treasure_map_tweaks.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Optional;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.map.MapDecorationTypes;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.loot.function.ExplorationMapLootFunction;
import net.minecraft.registry.tag.StructureTags;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import org.hp.treasure_map_tweaks.Config;

public final class TreasureMapTweaksCommands {
    private TreasureMapTweaksCommands() {
    }

    // 注册仅用于验证藏宝图功能的服务端指令。
    public static void register(
            CommandDispatcher<ServerCommandSource> dispatcher,
            CommandRegistryAccess registryAccess,
            CommandManager.RegistrationEnvironment environment
    ) {
        dispatcher.register(
                CommandManager.literal("treasure_map_tweaks")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.literal("test_map").executes(context -> giveTestMap(context.getSource())))
        );
    }

    // 通过原版探索地图战利品函数生成藏宝图，使测试覆盖实际去重逻辑。
    private static int giveTestMap(ServerCommandSource source) throws CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrThrow();
        ServerWorld world = source.getWorld();
        LootContextParameterSet parameters = new LootContextParameterSet.Builder(world)
                .add(LootContextParameters.ORIGIN, player.getPos())
                .addOptional(LootContextParameters.THIS_ENTITY, player)
                .build(LootContextTypes.CHEST);
        LootContext lootContext = new LootContext.Builder(parameters).build(Optional.empty());
        // 构建器的公开返回类型是 LootFunction，转换为其已确认的探索地图实现后调用 process。
        ExplorationMapLootFunction function = (ExplorationMapLootFunction) ExplorationMapLootFunction.builder()
                .withDestination(StructureTags.ON_TREASURE_MAPS)
                .withDecoration(MapDecorationTypes.RED_X)
                .withZoom((byte) 2)
                .searchRadius(Config.treasureMapSearchRadius)
                .withSkipExistingChunks(true)
                .build();
        ItemStack map = function.process(new ItemStack(Items.MAP), lootContext);

        if (map.isEmpty()) {
            source.sendError(Text.literal("No treasure structure found within the configured search radius."));
            return 0;
        }

        if (!player.giveItemStack(map)) {
            player.dropItem(map, false);
        }
        source.sendFeedback(() -> Text.literal("Generated a treasure map for testing."), true);
        return 1;
    }
}
