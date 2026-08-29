package org.hp.treasure_map_tweaks.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.command.v1.CommandRegistrationCallback;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.map.MapIcon;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.function.ExplorationMapLootFunction;
import net.minecraft.registry.tag.StructureTags;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import java.util.Map;
import org.hp.treasure_map_tweaks.Config;

// 注册用于验证实际原版探索地图流程的服务端命令。
public final class TreasureMapTweaksCommands {
    // 防止命令工具类被意外实例化。
    private TreasureMapTweaksCommands() {
    }

    // 将测试命令挂到 Fabric 1.20.1 的命令注册回调上。
    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, dedicated) -> dispatcher.register(
                CommandManager.literal("treasure_map_tweaks")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.literal("test_map").executes(context -> giveTestMap(context.getSource())))
        ));
    }

    // 使用原版探索地图战利品函数生成藏宝图，使测试覆盖实际去重逻辑。
    private static int giveTestMap(ServerCommandSource source) throws CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrThrow();
        LootContextParameterSet parameters = new LootContextParameterSet(
                player.getServerWorld(),
                Map.of(
                        LootContextParameters.ORIGIN,
                        player.getPos(),
                        LootContextParameters.THIS_ENTITY,
                        player
                ),
                Map.of(),
                0.0F
        );
        LootContext lootContext = new LootContext.Builder(parameters).build(null);
        ItemStack map = ExplorationMapLootFunction.builder()
                .withDestination(StructureTags.ON_TREASURE_MAPS)
                .withDecoration(MapIcon.Type.RED_X)
                .searchRadius(Config.treasureMapSearchRadius)
                .withSkipExistingChunks(true)
                .build()
                .apply(new ItemStack(Items.MAP), lootContext);

        if (map.isEmpty()) {
            source.sendError(Text.literal("No treasure structure found within the configured search radius."));
            return 0;
        }

        if (!player.getInventory().insertStack(map)) {
            player.dropItem(map, false, false);
        }
        player.currentScreenHandler.sendContentUpdates();
        source.sendFeedback(() -> Text.literal("Generated a treasure map for testing."), true);
        return 1;
    }
}
