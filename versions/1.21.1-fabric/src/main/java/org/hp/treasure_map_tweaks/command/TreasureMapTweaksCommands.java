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

    // 注册用于验证藏宝图功能的管理员服务端指令。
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

    // 使用与原版沉船藏宝图一致的参数调用探索地图函数。
    private static int giveTestMap(ServerCommandSource source) throws CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrThrow();
        ServerWorld world = source.getWorld();
        LootContextParameterSet parameters = new LootContextParameterSet.Builder(world)
                .add(LootContextParameters.ORIGIN, player.getPos())
                .addOptional(LootContextParameters.THIS_ENTITY, player)
                .build(LootContextTypes.CHEST);
        LootContext lootContext = new LootContext.Builder(parameters).build(Optional.empty());
        ItemStack map = ExplorationMapLootFunction.builder()
                .withDestination(StructureTags.ON_TREASURE_MAPS)
                .withDecoration(MapDecorationTypes.RED_X)
                .withZoom((byte) 1)
                .searchRadius(Config.treasureMapSearchRadius)
                .withSkipExistingChunks(false)
                .build()
                .apply(new ItemStack(Items.MAP), lootContext);

        // 原版找不到结构时会原样返回空地图 Items.MAP，必须检查是否成功生成 FILLED_MAP。
        if (!map.isOf(Items.FILLED_MAP)) {
            source.sendError(Text.translatable("treasure_map_tweaks.command.no_structure"));
            return 0;
        }

        if (!player.giveItemStack(map)) {
            player.dropItem(map, false);
        }
        player.currentScreenHandler.sendContentUpdates();
        source.sendFeedback(() -> Text.translatable("treasure_map_tweaks.command.generated"), true);
        return 1;
    }
}
