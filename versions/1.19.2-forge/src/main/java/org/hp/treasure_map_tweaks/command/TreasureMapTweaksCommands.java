package org.hp.treasure_map_tweaks.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.ExplorationMapFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.hp.treasure_map_tweaks.Config;
import org.hp.treasure_map_tweaks.Treasure_map_tweaks;

@Mod.EventBusSubscriber(modid = Treasure_map_tweaks.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class TreasureMapTweaksCommands {
    private TreasureMapTweaksCommands() {
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        // 注册仅用于验证藏宝图功能的服务端指令。
        event.getDispatcher().register(
                Commands.literal("treasure_map_tweaks")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("test_map").executes(context -> giveTestMap(context.getSource())))
        );
    }

    private static int giveTestMap(CommandSourceStack source) throws CommandSyntaxException {
        // 使用1.19.2的LootContext构造器调用原版探索地图函数。
        ServerPlayer player = source.getPlayerOrException();
        LootContext context = new LootContext.Builder(source.getLevel())
                .withParameter(LootContextParams.ORIGIN, player.position())
                .withParameter(LootContextParams.THIS_ENTITY, player)
                .create(LootContextParamSets.CHEST);
        ItemStack map = ExplorationMapFunction.makeExplorationMap()
                .setDestination(StructureTags.ON_TREASURE_MAPS)
                .setMapDecoration(MapDecoration.Type.RED_X)
                .setSearchRadius(Config.treasureMapSearchRadius)
                .setSkipKnownStructures(true)
                .build()
                .apply(new ItemStack(Items.MAP), context);

        if (map.isEmpty()) {
            source.sendFailure(Component.literal("No treasure structure found within the configured search radius."));
            return 0;
        }

        Inventory inventory = player.getInventory();
        if (!inventory.add(map)) {
            player.drop(map, false);
        }
        player.containerMenu.broadcastChanges();
        source.sendSuccess(Component.literal("Generated a treasure map for testing."), true);
        return 1;
    }
}
