package me.drex.worldmanager.command;

import me.lucko.fabric.api.permissions.v0.Permissions;
import net.minecraft.commands.CommandSourceStack;
//? if >= 26.4 {
import net.fabricmc.fabric.api.permission.v1.PermissionContext;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
//? }

import java.util.function.Predicate;

public class CommandPermissions {

    public static Predicate<CommandSourceStack> require(String permission, int defaultRequiredLevel) {
        //? if >= 26.4 {
        // 26.4 rejects arbitrary command requirement predicates, so the permission check is wrapped as a Fabric permission predicate
        return PermissionPredicates.custom(context -> {
            CommandSourceStack source = context.get(PermissionContext.COMMAND_SOURCE_STACK);
            return source != null && Permissions.check(source, permission, defaultRequiredLevel);
        }, false);
        //? } else {
        /*return Permissions.require(permission, defaultRequiredLevel);
        *///? }
    }

}
