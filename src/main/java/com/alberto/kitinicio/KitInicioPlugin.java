package com.alberto.kitinicio;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

/**
 * KitInicio — segundo plugin de Alberto.
 *
 * Qué hace:
 *  1. Cuando un jugador entra POR PRIMERA VEZ al servidor, le da un kit
 *     de inicio (espada, pan y antorchas, editables en config.yml).
 *  2. Solo se da una vez: la segunda vez que entra, ya no recibe nada.
 *  3. Comando /kitinicio reload para recargar la configuración sin
 *     reiniciar el servidor (solo operadores).
 *
 * Cómo sabe si es la primera vez:
 *  jugador.hasPlayedBefore() — la API de Paper lo sabe por el archivo
 *  de datos del jugador. Si es false, nunca ha entrado antes.
 *
 * Seguridad (lo básico que pediste aprender):
 *  - Nada que venga de config.yml se usa sin validar: si un material
 *    no existe o la cantidad es imposible, se avisa en la consola y
 *    ese objeto se salta, en vez de romper el plugin.
 *  - El comando reload es solo para operadores (ver plugin.yml).
 *  - No hay tokens, claves ni contraseñas en este plugin. Nunca van
 *    en el código ni en un .jar que compartas.
 */
public class KitInicioPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        // Crea config.yml con los valores por defecto si no existe.
        saveDefaultConfig();

        // Registra el listener (eventos) y el comando.
        getServer().getPluginManager().registerEvents(new KitInicioListener(this), this);
        getCommand("kitinicio").setExecutor(new KitInicioCommand(this));

        getLogger().info("KitInicio v" + getDescription().getVersion() + " activado.");
    }

    @Override
    public void onDisable() {
        getLogger().info("KitInicio desactivado. ¡Hasta luego!");
    }

    /**
     * Traduce los códigos de color con & (ej. &a, &e, &l) a colores de Minecraft
     * y reemplaza %jugador% por el nombre del jugador.
     * Igual que en Bienvenida: es el mismo patrón, reutilizado.
     */
    public String mensaje(String ruta, String jugador) {
        String texto = getConfig().getString(ruta, "");
        texto = texto.replace("%jugador%", jugador);
        return org.bukkit.ChatColor.translateAlternateColorCodes('&', texto);
    }

    /**
     * Lee la lista "kit" de config.yml y la convierte en ItemStacks.
     *
     * Formato en config.yml, una línea por objeto:
     *   - "IRON_SWORD:1"   -> 1 espada de hierro
     *   - "BREAD:8"        -> 8 panes
     *   - "TORCH:16"       -> 16 antorchas
     *
     * VALIDACIÓN: si una línea está mal escrita, si el material no
     * existe o si la cantidad está fuera de 1-64, se escribe un aviso
     * en la consola y ese objeto se salta. El plugin sigue funcionando
     * con los demás objetos. Nunca confíes en un dato que viene de
     * fuera del código sin revisarlo primero.
     */
    public List<ItemStack> leerKit() {
        List<ItemStack> kit = new ArrayList<>();
        List<String> lineas = getConfig().getStringList("kit");

        for (String linea : lineas) {
            String[] partes = linea.split(":");
            if (partes.length != 2) {
                getLogger().warning("KitInicio: línea del kit mal escrita: '" + linea
                        + "'. Usa el formato MATERIAL:cantidad, por ejemplo BREAD:8");
                continue;
            }

            Material material = Material.matchMaterial(partes[0].trim().toUpperCase());
            if (material == null) {
                getLogger().warning("KitInicio: material no existe: '" + partes[0].trim()
                        + "'. Revisa config.yml, ese objeto no se dará.");
                continue;
            }

            int cantidad;
            try {
                cantidad = Integer.parseInt(partes[1].trim());
            } catch (NumberFormatException e) {
                getLogger().warning("KitInicio: cantidad no es un número en: '" + linea + "'.");
                continue;
            }
            if (cantidad < 1 || cantidad > 64) {
                getLogger().warning("KitInicio: cantidad fuera de 1-64 en: '" + linea + "'.");
                continue;
            }

            kit.add(new ItemStack(material, cantidad));
        }
        return kit;
    }
}
