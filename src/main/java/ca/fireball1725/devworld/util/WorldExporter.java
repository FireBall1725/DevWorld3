package ca.fireball1725.devworld.util;

import ca.fireball1725.devworld.DevWorldCommon;
import ca.fireball1725.devworld.config.DevWorldConfig;
import ca.fireball1725.devworld.dataclass.ExternalConfig;
import ca.fireball1725.devworld.dataclass.WorldConfig;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
//? if >=1.20
import net.minecraft.core.registries.BuiltInRegistries;
//? if <1.20
//import net.minecraft.core.Registry;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.storage.WorldData;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.StringJoiner;

/** Writes the settings of the world you are in as a DevWorld config file, for the {@code /devworld export} command. */
public final class WorldExporter {
    public static final String FILE_NAME = "devworld-export.json";

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private WorldExporter() {}

    /** Exports the current singleplayer flat world to the game folder and links it in chat. Returns 1 on success. */
    public static int export() {
        Minecraft mc = Minecraft.getInstance();
        MinecraftServer server = mc.getSingleplayerServer();

        if (server == null) {
            tell(Component.translatable("devworld.export.no_server").withStyle(ChatFormatting.RED));
            return 0;
        }

        ChunkGenerator generator = server.overworld().getChunkSource().getGenerator();
        if (!(generator instanceof FlatLevelSource flat)) {
            tell(Component.translatable("devworld.export.not_flat").withStyle(ChatFormatting.RED));
            return 0;
        }

        ExternalConfig exported = new ExternalConfig();
        exported.worldConfig = worldConfig(server, flat.settings());
        exported.gameRules = GameRuleApplier.export(server.getGameRules());

        Path file = mc.gameDirectory.toPath().resolve(FILE_NAME);
        try {
            Files.writeString(file, GSON.toJson(exported) + "\n", StandardCharsets.UTF_8);
        } catch (IOException ex) {
            DevWorldCommon.LOGGER.error("Could not write {}", file, ex);
            tell(Component.translatable("devworld.export.failed", String.valueOf(ex.getMessage()))
                    .withStyle(ChatFormatting.RED));
            return 0;
        }

        Component link = Component.literal(file.toString()).withStyle(style -> style
                .withColor(ChatFormatting.AQUA)
                .withUnderlined(true)
                .withClickEvent(openFile(file)));
        tell(Component.translatable("devworld.export.success", link));
        return 1;
    }

    private static WorldConfig worldConfig(MinecraftServer server, FlatLevelGeneratorSettings flat) {
        WorldData data = server.getWorldData();
        WorldConfig world = new WorldConfig();
        world.worldName = data.getLevelName();
        world.worldGenerationPreset = presetString(flat);
        world.gameMode = data.getGameType().getName();
        //? if <26.1
        world.difficulty = data.getDifficulty().getKey();
        //? if >=26.1
        //world.difficulty = data.getDifficulty().getSerializedName();
        world.seed = server.overworld().getSeed();
        //? if >=1.21
        world.allowCommands = data.isAllowCommands();
        //? if <1.21
        //world.allowCommands = data.getAllowCommands();
        world.timeOfDay = (int) (timeOfDay(server) % 24000L);

        // A world does not remember how it was created, so these two keep what the config has now
        world.generateStructures = DevWorldConfig.world().generateStructures;
        world.bonusChest = DevWorldConfig.world().bonusChest;
        return world;
    }

    /** The flat world preset string, for example {@code minecraft:bedrock,3*minecraft:stone;minecraft:desert}. */
    private static String presetString(FlatLevelGeneratorSettings flat) {
        StringJoiner layers = new StringJoiner(",");
        for (FlatLayerInfo layer : flat.getLayersInfo()) {
            //? if >=1.20
            String block = BuiltInRegistries.BLOCK.getKey(layer.getBlockState().getBlock()).toString();
            //? if <1.20
            //String block = Registry.BLOCK.getKey(layer.getBlockState().getBlock()).toString();
            layers.add(layer.getHeight() > 1 ? layer.getHeight() + "*" + block : block);
        }
        //? if >=1.21
        String biome = flat.getBiome().getRegisteredName();
        //? if <1.21
        //String biome = flat.getBiome().unwrapKey().map(key -> key.location().toString()).orElse("minecraft:plains");
        return layers + ";" + biome;
    }

    /** Ticks of the overworld's clock, which is what the time of day is read from. */
    private static long timeOfDay(MinecraftServer server) {
        //? if >=26.1 {
        /*return server.overworld().dimensionType().defaultClock().map(clock -> {
            //? if >=26.3
            //return server.clockManager().getInstance(clock).totalTicks();
            //? if <26.3
            return server.clockManager().getTotalTicks(clock);
        }).orElse(0L);
        *///?}
        //? if <26.1
        return server.overworld().getDayTime();
    }

    private static ClickEvent openFile(Path file) {
        //? if >=26.1
        //return new ClickEvent.OpenFile(file.toFile());
        //? if <26.1
        return new ClickEvent(ClickEvent.Action.OPEN_FILE, file.toString());
    }

    private static void tell(Component message) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            //? if <26.1
            mc.player.displayClientMessage(message, false);
            //? if >=26.1
            //mc.player.sendSystemMessage(message);
        }
    }
}
