package org.hp.treasure_map_tweaks.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Optional;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.functions.ExplorationMapFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.minecraft.server.permissions.Permissions;
import org.hp.treasure_map_tweaks.Config;
import org.hp.treasure_map_tweaks.Treasure_map_tweaks;

@EventBusSubscriber(modid = Treasure_map_tweaks.MODID)
public final class TreasureMapTweaksCommands {
    private TreasureMapTweaksCommands() {
    }

    // 注册仅用于验证藏宝图功能的服务端指令。
    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("treasure_map_tweaks")
                        .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                        .then(Commands.literal("test_map").executes(context -> giveTestMap(context.getSource())))
        );
    }

    // 通过 26.1.2 原版探索地图战利品函数生成测试藏宝图。
    private static int giveTestMap(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        LootParams params = new LootParams.Builder((net.minecraft.server.level.ServerLevel) player.level())
                .withParameter(LootContextParams.ORIGIN, player.position())
                .withParameter(LootContextParams.THIS_ENTITY, player)
                .create(LootContextParamSets.CHEST);
        LootContext lootContext = new LootContext.Builder(params).create(Optional.empty());
        ItemStack map = ExplorationMapFunction.makeExplorationMap()
                .setDestination(StructureTags.ON_TREASURE_MAPS)
                .setMapDecoration(MapDecorationTypes.RED_X)
                .setSearchRadius(Config.treasureMapSearchRadius)
                .setSkipKnownStructures(true)
                .build()
                .apply(new ItemStack(Items.MAP), lootContext);

        if (map.isEmpty()) {
            source.sendFailure(Component.literal("No treasure structure found within the configured search radius."));
            return 0;
        }

        Inventory inventory = player.getInventory();
        if (!inventory.add(map)) {
            player.drop(map, false);
        }
        player.containerMenu.broadcastChanges();
        source.sendSuccess(() -> Component.literal("Generated a treasure map for testing."), true);
        return 1;
    }
}
