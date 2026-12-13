package org.hp.treasure_map_tweaks.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.map.MapIcon;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.loot.function.ExplorationMapLootFunction;
import net.minecraft.registry.tag.StructureTags;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import org.hp.treasure_map_tweaks.Config;

// 注册用于验证实际原版探索地图流程的管理员服务端命令。
public final class TreasureMapTweaksCommands {
    private TreasureMapTweaksCommands() {
    }

    // 使用 fabric-command-api-v2 注册服务端测试命令。
    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> dispatcher.register(
                CommandManager.literal("treasure_map_tweaks")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.literal("test_map").executes(context -> giveTestMap(context.getSource())))
        ));
    }

    // 使用与原版沉船藏宝图一致的参数调用探索地图函数。
    private static int giveTestMap(ServerCommandSource source) throws CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrThrow();
        LootContextParameterSet parameters = new LootContextParameterSet.Builder(player.getServerWorld())
                .add(LootContextParameters.ORIGIN, player.getPos())
                .addOptional(LootContextParameters.THIS_ENTITY, player)
                .build(LootContextTypes.CHEST);
        LootContext lootContext = new LootContext.Builder(parameters).build(null);
        ItemStack map = ExplorationMapLootFunction.builder()
                .withDestination(StructureTags.ON_TREASURE_MAPS)
                .withDecoration(MapIcon.Type.RED_X)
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

        if (!player.getInventory().insertStack(map)) {
            player.dropItem(map, false, false);
        }
        player.currentScreenHandler.sendContentUpdates();
        source.sendFeedback(() -> Text.translatable("treasure_map_tweaks.command.generated"), true);
        return 1;
    }
}
