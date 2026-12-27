package com.alberto.kitinicio;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Map;

/**
 * Escucha cuando un jugador entra al servidor.
 *
 * La idea en una frase: "si es la primera vez que entra, dale el kit;
 * si ya había entrado antes, no le des nada".
 *
 * Cómo se decide: Player.hasPlayedBefore()
 *  - false -> nunca ha entrado a este servidor -> es su primera vez.
 *  - true  -> ya tiene archivo de jugador -> no se le vuelve a dar.
 *
 * Por qué no se guarda una lista propia de nombres: la API ya guarda
 * ese dato por ti. Menos código = menos cosas que se pueden romper.
 * Cuando quieras guardar datos tuyos (dinero, niveles, rangos), ahí sí
 * toca un archivo propio o una base de datos; eso es el siguiente paso.
 */
public class KitInicioListener implements Listener {

    private final KitInicioPlugin plugin;

    public KitInicioListener(KitInicioPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void alEntrar(PlayerJoinEvent evento) {
        Player jugador = evento.getPlayer();

        // 1. Si el dueño apagó el kit en config.yml, no se da nada.
        if (!plugin.getConfig().getBoolean("dar-kit-primera-vez", true)) {
            return;
        }

        // 2. Si ya había entrado antes, no es su primera vez: salir.
        if (jugador.hasPlayedBefore()) {
            return;
        }

        // 3. Es su primera vez: leer el kit (ya validado) y dárselo.
        List<ItemStack> kit = plugin.leerKit();
        if (kit.isEmpty()) {
            plugin.getLogger().warning("KitInicio: el kit está vacío o todo mal escrito en config.yml.");
            return;
        }

        // addItem devuelve lo que NO cupo en el inventario.
        // Si algo no cupo, se tira al suelo junto al jugador para no perderlo.
        Map<Integer, ItemStack> sobrantes = jugador.getInventory().addItem(
                kit.toArray(new ItemStack[0]));
        for (ItemStack sobrante : sobrantes.values()) {
            jugador.getWorld().dropItemNaturally(jugador.getLocation(), sobrante);
        }

        String texto = plugin.mensaje("mensaje-kit", jugador.getName());
        if (!texto.isEmpty()) {
            jugador.sendMessage(texto);
        }
    }
}
