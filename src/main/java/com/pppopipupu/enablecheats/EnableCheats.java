package com.pppopipupu.enablecheats;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.storage.WorldInfo;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.common.MinecraftForge;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.pppopipupu.enablecheats.mixin.WorldInfoAccessor;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

// from modmuss50 enable cheats and universaltweaks

@Mod(modid = EnableCheats.MODID, version = Tags.VERSION, name = "Enable Cheats", acceptedMinecraftVersions = "[1.7.10]")
public class EnableCheats {

    public static final String MODID = "enablecheats";
    public static final Logger LOG = LogManager.getLogger(MODID);
    private static GuiButton cheatsButton;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void initGui(GuiScreenEvent.InitGuiEvent.Post event) {
        if (!isEscMenuSP(event.gui)) return;

        Optional<GuiButton> optionalButton = getButton(event.buttonList, 7);
        if (!optionalButton.isPresent()) return;

        GuiButton openToLAN = optionalButton.get();
        openToLAN.width = 98;
        GuiButton toggleCheats = new GuiButton(
            101,
            event.gui.width / 2 + 2,
            event.gui.height / 4 + 56,
            98,
            20,
            areCheatsEnabled() ? I18n.format("btn.enablecheats.cheats.enabled")
                : I18n.format("btn.enablecheats.cheats.disabled"));
        cheatsButton = toggleCheats;
        event.buttonList.add(toggleCheats);
    }

    @SubscribeEvent
    public void toggleCheatsActionPerformed(GuiScreenEvent.ActionPerformedEvent.Post event) {
        if (!isEscMenuSP(event.gui)) return;

        if (event.button.id == 101) {
            LOG.warn(areCheatsEnabled());
            toggleCheats(!areCheatsEnabled());
            cheatsButton.displayString = areCheatsEnabled() ? I18n.format("btn.enablecheats.cheats.enabled")
                : I18n.format("btn.enablecheats.cheats.disabled");

            Minecraft.getMinecraft().thePlayer.addChatMessage(
                new ChatComponentTranslation(
                    areCheatsEnabled() ? "msg.enablecheats.cheats.enabled" : "msg.enablecheats.cheats.disabled"));
        }
    }

    public static void toggleCheats(boolean enabled) {
        IntegratedServer integratedServer = Minecraft.getMinecraft()
            .getIntegratedServer();
        if (integratedServer != null) {
            integratedServer.getConfigurationManager()
                .setCommandsAllowedForAll(enabled);

            Arrays.stream(integratedServer.worldServers)
                .forEach(server -> {
                    WorldInfo worldInfo = server.getWorldInfo();
                    ((WorldInfoAccessor) worldInfo).setAllowCommands(enabled);
                });
        }

    }

    public static boolean areCheatsEnabled() {
        IntegratedServer integratedServer = Minecraft.getMinecraft()
            .getIntegratedServer();
        if (integratedServer != null) {
            return integratedServer.worldServers[0].getWorldInfo()
                .areCommandsAllowed();
        }
        return false;
    }

    public static boolean isEscMenuSP(GuiScreen guiScreen) {
        if (guiScreen == null || !guiScreen.mc.isSingleplayer()) return false;
        return guiScreen instanceof GuiIngameMenu;
    }

    public static Optional<GuiButton> getButton(List<GuiButton> buttonList, int id) {
        return buttonList.stream()
            .filter(guiButton -> guiButton.id == id)
            .findFirst();
    }

}
