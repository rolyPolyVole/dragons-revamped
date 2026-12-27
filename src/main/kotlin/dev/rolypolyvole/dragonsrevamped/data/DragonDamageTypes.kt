package dev.rolypolyvole.dragonsrevamped.data

import dev.rolypolyvole.dragonsrevamped.DragonsRevamped
import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageType
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.boss.enderdragon.EnderDragon

object DragonDamageTypes {
    @JvmField
    val DRAGON_LIGHTNING: ResourceKey<DamageType> = create("dragon_lightning")

    @JvmField
    val DRAGON_BODY_HIT: ResourceKey<DamageType> = create("dragon_body_hit")

    private val DRAGON_FIREBALL: ResourceKey<DamageType> = create("dragon_fireball")

    @JvmStatic
    fun dragonLightning(level: ServerLevel, dragon: EnderDragon): DamageSource = source(level, DRAGON_LIGHTNING, dragon)

    @JvmStatic
    fun dragonBodyHit(level: ServerLevel, dragon: EnderDragon): DamageSource = source(level, DRAGON_BODY_HIT, dragon)

    fun dragonFireball(level: ServerLevel, fireball: Entity, dragon: Entity): DamageSource =
        DamageSource(holder(level, DRAGON_FIREBALL), fireball, dragon)

    private fun create(name: String): ResourceKey<DamageType> =
        ResourceKey.create(Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath(DragonsRevamped.MOD_ID, name))

    private fun source(level: ServerLevel, type: ResourceKey<DamageType>, dragon: EnderDragon): DamageSource =
        DamageSource(holder(level, type), dragon)

    private fun holder(level: ServerLevel, type: ResourceKey<DamageType>): Holder<DamageType> =
        level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(type)
}
