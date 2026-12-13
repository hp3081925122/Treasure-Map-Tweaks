package org.hp.treasure_map_tweaks.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Optional;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.tags.StructureTags;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.structure.Structure;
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

    // 使用与 26.3 原版沉船战利品表一致的藏宝图物品与探索地图函数参数。
    private static int giveTestMap(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel serverLevel = (ServerLevel) player.level();
        HolderSet<Structure> treasureStructures = serverLevel.registryAccess()
                .lookupOrThrow(Registries.STRUCTURE)
                .getOrThrow(StructureTags.ON_TREASURE_MAPS);
        LootParams params = new LootParams.Builder(serverLevel)
                .withParameter(LootContextParams.ORIGIN, player.position())
                .withParameter(LootContextParams.THIS_ENTITY, player)
                .create(LootContextParamSets.CHEST);
        LootContext lootContext = new LootContext.Builder(params).create(Optional.empty());
        ItemStack map = ExplorationMapFunction.makeExplorationMap(treasureStructures)
                .setMapDecoration(MapDecorationTypes.RED_X)
                .setZoom((byte) 1)
                .setSearchRadius(Config.treasureMapSearchRadius)
                .setSkipKnownStructures(false)
                .build()
                .apply(new ItemStack(Items.BURIED_TREASURE_MAP), lootContext);

        // 26.3 探索地图函数就地写入 MAP_ID，找不到结构时该组件为空，必须拦截避免发出无效地图。
        if (!map.has(DataComponents.MAP_ID)) {
            source.sendFailure(Component.translatable("treasure_map_tweaks.command.no_structure"));
            return 0;
        }

        Inventory inventory = player.getInventory();
        if (!inventory.add(map)) {
            player.drop(map, false, Prediction.SERVER_ONLY);
        }
        player.containerMenu.broadcastChanges();
        source.sendSuccess(() -> Component.translatable("treasure_map_tweaks.command.generated"), true);
        return 1;
    }
}
