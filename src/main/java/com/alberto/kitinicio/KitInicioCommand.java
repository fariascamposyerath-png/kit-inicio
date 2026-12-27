package com.alberto.kitinicio;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

/**
 * Comando /kitinicio reload
 *
 * Recarga config.yml sin reiniciar el servidor, para que puedas
 * cambiar el kit (qué objetos y cuántos) y probarlo al momento.
 *
 * Permiso: kitinicio.admin (por defecto solo operadores).
 * Un jugador normal no puede recargar la config: eso es un permiso
 * de administrador y así debe quedarse.
 */
public class KitInicioCommand implements CommandExecutor {

    private final KitInicioPlugin plugin;

    public KitInicioCommand(KitInicioPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender remitente, Command comando, String etiqueta, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            plugin.reloadConfig();
            remitente.sendMessage(plugin.mensaje("mensaje-reload", remitente.getName()));
            return true;
        }

        remitente.sendMessage(plugin.mensaje("mensaje-uso", remitente.getName()));
        return true;
    }
}
