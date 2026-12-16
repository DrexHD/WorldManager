package me.drex.worldmanager.command;

import me.drex.worldmanager.WorldManager;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import me.drex.worldmanager.gui.CreateWorld;
import me.drex.worldmanager.save.WorldConfig;
import me.drex.worldmanager.save.WorldManagerSavedData;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.CompoundTagArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.world.level.Level;
import xyz.nucleoid.fantasy.Fantasy;
import xyz.nucleoid.fantasy.RuntimeLevelHandle;

import static me.drex.worldmanager.command.WorldManagerCommand.ALREADY_EXISTS;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class CreateCommand {
    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        return literal("create")
            .requires(PermissionPredicates.require(WorldManager.id("command/worldmanager/create"), PermissionLevel.GAMEMASTERS))
            .then(
                argument("id", IdentifierArgument.id())
                    .executes(context -> {
                        Identifier id = IdentifierArgument.getId(context, "id");
                        ResourceKey<Level> resourceKey = ResourceKey.create(Registries.DIMENSION, id);
                        MinecraftServer server = context.getSource().getServer();
                        ServerLevel level = server.getLevel(resourceKey);
                        if (level != null) {
                            throw ALREADY_EXISTS.create();
                        }

                        new CreateWorld(context.getSource().getPlayerOrException(), id).open();
                        return 1;
                    }).then(
                        argument("nbt", CompoundTagArgument.compoundTag())
                            .executes(context -> {
                                Identifier id = IdentifierArgument.getId(context, "id");
                                MinecraftServer server = context.getSource().getServer();
                                validLevelId(id, server);

                                CompoundTag tag = CompoundTagArgument.getCompoundTag(context, "nbt");
                                var config = WorldConfig.CODEC.decode(RegistryOps.create(NbtOps.INSTANCE, server.registryAccess()), tag)
                                    .getOrThrow(s -> new SimpleCommandExceptionType(Component.literal(s)).create())
                                    .getFirst();

                                Fantasy fantasy = Fantasy.get(server);

                                RuntimeLevelHandle handle = fantasy.getOrOpenPersistentLevel(id, config.toRuntimeLevelConfig());

                                WorldManagerSavedData savedData = WorldManagerSavedData.getSavedData(server);
                                savedData.addWorld(id, config, handle);
                                context.getSource().sendSuccess(() ->
                                    Component.empty()
                                        .append(Component.literal("World " + id + " has been created successfully. "))
                                        .append(Component.literal("Click to teleport!").withStyle(style ->
                                                style.withColor(ChatFormatting.AQUA).withUnderlined(true)
                                                    .withClickEvent(new ClickEvent.RunCommand("/wm tp " + id))
                                            )
                                        ), false);
                                return 1;
                            })
                    )
            );
    }

    public static void validLevelId(Identifier id, MinecraftServer server) throws CommandSyntaxException {
        ResourceKey<Level> resourceKey = ResourceKey.create(Registries.DIMENSION, id);
        ServerLevel level = server.getLevel(resourceKey);
        if (level != null) {
            throw ALREADY_EXISTS.create();
        }
    }
}
