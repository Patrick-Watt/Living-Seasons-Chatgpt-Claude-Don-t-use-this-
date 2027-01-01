package com.livingseasons.season;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

/** Registers the administrative /season command tree. */
public final class SeasonCommands {
    private SeasonCommands() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) ->
                dispatcher.register(literal("season")
                        .then(literal("info").executes(context -> {
                            SeasonCalendar calendar = SeasonRuntime.calendar();
                            context.getSource().sendSuccess(() -> Component.literal(
                                    "Season: " + calendar.season().name().toLowerCase()
                                            + " | Day " + calendar.dayOfSeason() + "/" + calendar.daysPerSeason()
                                            + " | Year " + calendar.year()
                                            + " | Total day " + calendar.absoluteDay()), false);
                            return 1;
                        }))
                        .then(literal("set")
                                .then(literal("spring").executes(context -> setSeason(context, Season.SPRING)))
                                .then(literal("summer").executes(context -> setSeason(context, Season.SUMMER)))
                                .then(literal("autumn").executes(context -> setSeason(context, Season.AUTUMN)))
                                .then(literal("winter").executes(context -> setSeason(context, Season.WINTER))))
                        .then(literal("day")
                                .then(argument("absoluteDay", IntegerArgumentType.integer(0))
                                        .executes(context -> {
                                            int day = IntegerArgumentType.getInteger(context, "absoluteDay");
                                            SeasonRuntime.setAbsoluteDay(day);
                                            context.getSource().sendSuccess(() -> Component.literal(
                                                    "Season calendar set to absolute day " + day + "."), true);
                                            return 1;
                                        })))
                        .then(literal("length")
                                .then(argument("days", IntegerArgumentType.integer(1, 365))
                                        .executes(context -> {
                                            int days = IntegerArgumentType.getInteger(context, "days");
                                            SeasonRuntime.setDaysPerSeason(days);
                                            context.getSource().sendSuccess(() -> Component.literal(
                                                    "Each season now lasts " + days + " Minecraft days."), true);
                                            return 1;
                                        })))
                ));
    }

    private static int setSeason(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> context,
                                 Season season) {
        SeasonRuntime.setSeason(season);
        context.getSource().sendSuccess(() -> Component.literal(
                "Season set to " + season.name().toLowerCase() + "."), true);
        return 1;
    }
}
