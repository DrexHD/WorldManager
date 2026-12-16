package me.drex.worldmanager.command;

import me.drex.worldmanager.WorldManager;
import net.minecraft.server.permissions.PermissionLevel;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import me.drex.worldmanager.gui.list.WorldList;
import net.minecraft.commands.CommandSourceStack;

import static net.minecraft.commands.Commands.literal;

public class ListCommand {
    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        return literal("list")
            .requires(PermissionPredicates.require(WorldManager.id("command/worldmanager/list"), PermissionLevel.GAMEMASTERS))
            .executes(context -> {
                new WorldList(context.getSource().getPlayerOrException()).open();
                return 1;
            });
    }
}
