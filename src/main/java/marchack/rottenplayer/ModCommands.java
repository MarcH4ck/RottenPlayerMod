package marchack.rottenplayer;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import marchack.rottenplayer.components.initializers.RegisteredComponents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.world.World;

public class ModCommands {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(
                CommandManager.literal("rottenplayermod")
                        .then(CommandManager.literal("showdata")
                                .requires(source -> source.hasPermissionLevel(2))
                                .executes(context -> {
                                    PlayerEntity player = context.getSource().getPlayer();
                                    if (player != null) {
                                        int rotpoints = RegisteredComponents.MORIS.get(player).getRotpoints();
                                        float rotlevel = RegisteredComponents.MORIS.get(player).getRotlevel();
                                        boolean reboundActive = RegisteredComponents.MORIS.get(player).isReboundActive();
                                        context.getSource().sendFeedback(() -> Text.of("Rotpoints: "+rotpoints), false);
                                        context.getSource().sendFeedback(() -> Text.of("Rotlevel: "+rotlevel), false);
                                        context.getSource().sendFeedback(() ->  Text.of("Rebound: "+reboundActive), false);
                                    }
                                    return 1;
                                })
                        )
                        .then(CommandManager.literal("reset")
                                .requires(source -> source.hasPermissionLevel(2))
                                .executes(context -> {
                                    PlayerEntity player = context.getSource().getPlayer();
                                    if (player != null) {
                                        RegisteredComponents.MORIS.get(player).setRotpoints(0);
                                        RegisteredComponents.MORIS.get(player).setRotlevel(0.4F);
                                        RegisteredComponents.MORIS.get(player).setReboundActive(false);
                                    }
                                    return 1;
                                })
                        )
                        .then(CommandManager.literal("setCurrentRotLevel")
                                .requires(source -> source.hasPermissionLevel(2))
                                .then(CommandManager.argument("rotlevel", FloatArgumentType.floatArg(0.4F, 1.0F))
                                        .executes(context -> {
                                            PlayerEntity player = context.getSource().getPlayer();
                                            float n = FloatArgumentType.getFloat(context, "rotlevel");
                                            RegisteredComponents.MORIS.get(player).setRotpoints(1);
                                            RegisteredComponents.MORIS.get(player).setRotlevel(n);

                                            return 1;
                                        })
                                )
                        )

                        .then(CommandManager.literal("minimumRotPointsValue")
                                .requires(source -> source.hasPermissionLevel(2))
                                .then(CommandManager.literal("get")
                                        .executes(context -> {
                                            World world = context.getSource().getWorld();
                                            PlayerEntity player = context.getSource().getPlayer();
                                            int min = RegisteredComponents.WORLD.get(world).getMinimumRotPointsValue();
                                            if (player != null) {
                                                context.getSource().sendFeedback(() -> Text.of("Minimum value for rot points: " + min), false);
                                            }
                                            return 0;
                                        })
                                )
                                .then(CommandManager.literal("set")
                                        .then(CommandManager.argument("minValue", IntegerArgumentType.integer(1))
                                                .executes(context -> {
                                                    World world = context.getSource().getWorld();
                                                    PlayerEntity player = context.getSource().getPlayer();

                                                    int n =IntegerArgumentType.getInteger(context, "minValue");
                                                    RegisteredComponents.WORLD.get(world).setMinimumRotPointsValue(n);
                                                    int min = RegisteredComponents.WORLD.get(world).getMinimumRotPointsValue();

                                                    if (player != null) {
                                                        context.getSource().sendFeedback(() -> Text.of("Minimum value for rot points set to: " + min), true);
                                                    }
                                                    return 1;
                                                })
                                        )
                                )
                        )
                        .then(CommandManager.literal("burnInDaylight")
                                .requires(source -> source.hasPermissionLevel(2))
                                .then(CommandManager.literal("set")
                                        .then(CommandManager.argument("burnInDaylight", BoolArgumentType.bool())
                                                .executes(context -> {
                                                    World world = context.getSource().getWorld();
                                                    PlayerEntity player = context.getSource().getPlayer();

                                                    boolean bl = BoolArgumentType.getBool(context, "burnInDaylight");
                                                    RegisteredComponents.WORLD.get(world).setBurnInDaylight(bl);

                                                    if (player != null) {
                                                        context.getSource().sendFeedback(() -> Text.of("Burning in Daylight set to: " + bl), true);
                                                    }
                                                    return 1;
                                                })
                                        )
                                )
                                .then(CommandManager.literal("get")
                                        .executes(context -> {
                                            World world = context.getSource().getWorld();
                                            PlayerEntity player = context.getSource().getPlayer();
                                            boolean bl = RegisteredComponents.WORLD.get(world).isBurnInDaylight();
                                            if (player != null) {
                                                context.getSource().sendFeedback(() -> Text.of("Burning in Daylight: " + bl), false);
                                            }
                                            return 0;
                                        })
                                )
                        )
                        .then(CommandManager.literal("waterBreathing")
                                .requires(source -> source.hasPermissionLevel(2))
                                .then(CommandManager.literal("set")
                                        .then(CommandManager.argument("waterBreathing", BoolArgumentType.bool())
                                                .executes(context -> {
                                                    World world = context.getSource().getWorld();
                                                    PlayerEntity player = context.getSource().getPlayer();

                                                    boolean bl = BoolArgumentType.getBool(context, "waterBreathing");
                                                    RegisteredComponents.WORLD.get(world).setWaterBreathing(bl);

                                                    if (player != null) {
                                                        context.getSource().sendFeedback(() -> Text.of("Breathing under water set to: " + bl), true);
                                                    }
                                                    return 1;
                                                })
                                        )
                                )
                                .then(CommandManager.literal("get")
                                        .executes(context -> {
                                            World world = context.getSource().getWorld();
                                            PlayerEntity player = context.getSource().getPlayer();
                                            boolean bl = RegisteredComponents.WORLD.get(world).isWaterBreathing();
                                            if (player != null) {
                                                context.getSource().sendFeedback(() -> Text.of("Breathing under water: " + bl), false);
                                            }
                                            return 0;
                                        })
                                )
                        )
        );
    }
}
