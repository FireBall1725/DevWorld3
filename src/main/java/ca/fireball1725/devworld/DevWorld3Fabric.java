package ca.fireball1725.devworld;

//? if fabric {
import ca.fireball1725.devworld.client.DevWorldTitleScreen;
import ca.fireball1725.devworld.config.DevWorldConfig;
import ca.fireball1725.devworld.util.WorldExporter;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.api.ClientModInitializer;
//? if <26.1
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
//? if >=26.1
//import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.TitleScreen;

public class DevWorld3Fabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        DevWorldConfig.load(FabricLoader.getInstance().getConfigDir());

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof TitleScreen title) {
                //? if <26.1
                DevWorldTitleScreen.init(title, Screens.getButtons(screen)::add);
                //? if >=26.1
                //DevWorldTitleScreen.init(title, Screens.getWidgets(screen)::add);

                //? if >=26.1 {
                /*ScreenKeyboardEvents.afterKeyPress(screen)
                        .register((s, event) -> DevWorldTitleScreen.keyPressed(event.key()));
                ScreenEvents.afterExtract(screen)
                        //? if >=26.4
                        //.register((s, graphics) -> DevWorldTitleScreen.render(title, graphics));
                        //? if <26.4
                        .register((s, graphics, x, y, delta) -> DevWorldTitleScreen.render(title, graphics, x, y));
                *///?}
                //? if <26.1 {
                ScreenKeyboardEvents.afterKeyPress(screen)
                        .register((s, key, scancode, modifiers) -> DevWorldTitleScreen.keyPressed(key));
                ScreenEvents.afterRender(screen)
                        .register((s, graphics, mouseX, mouseY, tickDelta) ->
                                DevWorldTitleScreen.render(title, graphics, mouseX, mouseY));
                //?}
            }
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(literal("devworld")
                        .then(literal("export").executes(context -> WorldExporter.export()))));

        ServerLifecycleEvents.SERVER_STARTED.register(DevWorldCommon::onServerStarted);
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> literal(String name) {
        //? if <26.1
        return ClientCommandManager.literal(name);
        //? if >=26.1
        //return ClientCommands.literal(name);
    }
}
//?}
