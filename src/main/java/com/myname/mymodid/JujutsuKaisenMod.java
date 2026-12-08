package com.myname.mymodid;

import java.util.concurrent.ConcurrentLinkedQueue;

import net.minecraftforge.common.MinecraftForge;

import com.myname.mymodid.jjk.CommandJJK;
import com.myname.mymodid.jjk.CommonProxy;
import com.myname.mymodid.jjk.Domains;
import com.myname.mymodid.jjk.JJKBlocks;
import com.myname.mymodid.jjk.JJKConfig;
import com.myname.mymodid.jjk.JJKEntities;
import com.myname.mymodid.jjk.JJKEvents;
import com.myname.mymodid.jjk.JJKItems;
import com.myname.mymodid.jjk.JJKNetwork;
import com.myname.mymodid.jjk.JJKWorldGen;
import com.myname.mymodid.jjk.PlayerData;
import com.myname.mymodid.jjk.Techniques;
import com.myname.mymodid.jjk.WorldEvents;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.event.FMLServerStoppingEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/**
 * Jujutsu Kaisen para Minecraft 1.7.10 (Forge).
 * Mesmo pacote/diretorio do mod de referencia (com.myname.mymodid), modid proprio.
 *
 * Teclas: J menu, K tecnica, G dominio, R golpe pesado, V esquiva, H trocar tecnica.
 * Comando: /jjk status
 */
@Mod(modid = JujutsuKaisenMod.MODID, name = "Jujutsu Kaisen", version = "1.0",
        acceptedMinecraftVersions = "[1.7.10]")
public class JujutsuKaisenMod {

    public static final String MODID = "jujutsukaisen";

    @Mod.Instance(MODID)
    public static JujutsuKaisenMod instance;

    @SidedProxy(clientSide = "com.myname.mymodid.jjk.client.ClientProxy",
            serverSide = "com.myname.mymodid.jjk.CommonProxy")
    public static CommonProxy proxy;

    /** Tarefas de servidor vindas da rede (executadas na thread do servidor). */
    public static final ConcurrentLinkedQueue<Runnable> SERVER_TASKS = new ConcurrentLinkedQueue<Runnable>();

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        WorldEvents.load(event.getSuggestedConfigurationFile());
        JJKConfig.apply();

        JJKNetwork.init();
        JJKItems.register();
        JJKBlocks.register();
        JJKBlocks.registerRecipes();
        JJKEntities.register(this);
        GameRegistry.registerWorldGenerator(new JJKWorldGen(), 10);

        // Garante que o registro de tecnicas e dominios seja carregado.
        if (Techniques.count() == 0 || Domains.ALL.isEmpty()) {
            System.out.println("[JJK] Aviso: registros de tecnicas/dominios vazios.");
        }
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        JJKEvents events = new JJKEvents();
        MinecraftForge.EVENT_BUS.register(events);
        FMLCommonHandler.instance().bus().register(events);
        proxy.init();
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new CommandJJK());
    }

    @Mod.EventHandler
    public void serverStopping(FMLServerStoppingEvent event) {
        Domains.clearAll();
        SERVER_TASKS.clear();
        WorldEvents.reset();
    }

    public static void queue(Runnable task) {
        SERVER_TASKS.add(task);
    }

    /** Usado por itens/comandos para garantir que a energia nunca fique negativa. */
    public static void clamp(PlayerData d) {
        if (d.energy < 0) d.energy = 0;
        if (d.energy > d.maxEnergy) d.energy = d.maxEnergy;
    }
}
