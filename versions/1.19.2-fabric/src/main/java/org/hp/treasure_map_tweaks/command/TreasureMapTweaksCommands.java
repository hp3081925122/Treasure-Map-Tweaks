package org.hp.treasure_map_tweaks.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.map.MapIcon;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.loot.function.ConditionalLootFunction;
import net.minecraft.loot.function.ExplorationMapLootFunction;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.tag.StructureTags;
import net.minecraft.text.Text;
import org.hp.treasure_map_tweaks.Config;

public final class TreasureMapTweaksCommands {
    private TreasureMapTweaksCommands() {
    }

    // 注册仅用于验证藏宝图功能的服务端指令。
    public static void register(
            com.mojang.brigadier.CommandDispatcher<ServerCommandSource> dispatcher,
            net.minecraft.command.CommandRegistryAccess registryAccess,
            net.minecraft.server.command.CommandManager.RegistrationEnvironment environment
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
        LootContext lootContext = new LootContext.Builder(player.getWorld())
                .parameter(LootContextParameters.ORIGIN, player.getPos())
                .parameter(LootContextParameters.THIS_ENTITY, player)
                .build(LootContextTypes.CHEST);
        ConditionalLootFunction mapFunction = (ConditionalLootFunction) ExplorationMapLootFunction.builder()
                .withDestination(StructureTags.ON_TREASURE_MAPS)
                .withDecoration(MapIcon.Type.RED_X)
                .searchRadius(Config.treasureMapSearchRadius)
                .withSkipExistingChunks(true)
                .build();
        ItemStack map = mapFunction.apply(new ItemStack(Items.FILLED_MAP), lootContext);

        if (map.isEmpty()) {
            source.sendError(Text.literal("No treasure structure found within the configured search radius."));
            return 0;
        }

        player.getInventory().offerOrDrop(map);
        player.currentScreenHandler.sendContentUpdates();
        source.sendFeedback(Text.literal("Generated a treasure map for testing."), true);
        return 1;
    }
}
