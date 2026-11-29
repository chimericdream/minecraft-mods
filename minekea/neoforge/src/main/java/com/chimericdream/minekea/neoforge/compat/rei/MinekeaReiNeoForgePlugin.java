package com.chimericdream.minekea.neoforge.compat.rei;

import com.chimericdream.minekea.compat.rei.MinekeaReiPlugin;
import me.shedaniel.rei.forge.REIPluginClient;

/**
 * NeoForge finds REI plugins by this annotation. Fabric names {@link MinekeaReiPlugin} in
 * {@code fabric.mod.json} instead.
 */
@REIPluginClient
public class MinekeaReiNeoForgePlugin extends MinekeaReiPlugin {
}
