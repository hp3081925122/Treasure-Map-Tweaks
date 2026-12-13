package org.hp.treasure_map_tweaks.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Optional;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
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
import org.hp.treasure_map_tweaks.Config;
import org.hp.treasure_map_tweaks.Treasure_map_tweaks;

@EventBusSubscriber(modid = Treasure_map_tweaks.MODID)
public final class TreasureMapTweaksCommands {
    private TreasureMapTweaksCommands() {
    }

    // 注册用于验证藏宝图功能的管理员服务端指令。
    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("treasure_map_tweaks")
                        .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                        .then(Commands.literal("test_map").executes(context -> giveTestMap(context.getSource())))
        );
    }

    // 使用与原版沉船藏宝图一致的参数调用探索地图函数。
    private static int giveTestMap(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        LootParams params = new LootParams.Builder((ServerLevel) player.level())
                .withParameter(LootContextParams.ORIGIN, player.position())
                .withParameter(LootContextParams.THIS_ENTITY, player)
                .create(LootContextParamSets.CHEST);
        LootContext lootContext = new LootContext.Builder(params).create(Optional.empty());
        ItemStack map = ExplorationMapFunction.makeExplorationMap()
                .setDestination(StructureTags.ON_TREASURE_MAPS)
                .setMapDecoration(MapDecorationTypes.RED_X)
                .setZoom((byte) 1)
                .setSearchRadius(Config.treasureMapSearchRadius)
                .setSkipKnownStructures(false)
                .build()
                .apply(new ItemStack(Items.MAP), lootContext);

        // 原版找不到结构时会原样返回空地图 Items.MAP，必须检查是否成功生成 FILLED_MAP。
        if (!map.is(Items.FILLED_MAP)) {
            source.sendFailure(Component.translatable("treasure_map_tweaks.command.no_structure"));
            return 0;
        }

        Inventory inventory = player.getInventory();
        if (!inventory.add(map)) {
            player.drop(map, false);
        }
        player.containerMenu.broadcastChanges();
        source.sendSuccess(() -> Component.translatable("treasure_map_tweaks.command.generated"), true);
        return 1;
    }
}
