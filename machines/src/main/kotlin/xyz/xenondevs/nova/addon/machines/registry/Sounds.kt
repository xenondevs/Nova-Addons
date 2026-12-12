package xyz.xenondevs.nova.addon.machines.registry

import io.papermc.paper.registry.RegistryKey
import net.kyori.adventure.key.Key.key
import xyz.xenondevs.nova.addon.machines.Machines
import xyz.xenondevs.nova.registry.InlinedRegistryElement

object Sounds {
    
    val ARMOR_EQUIP_STAR = InlinedRegistryElement.paper(RegistryKey.SOUND_EVENT) {
        location(key(Machines, "item.armor.equip_star"))
    }
    
}