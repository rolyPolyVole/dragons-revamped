package dev.rolypolyvole.dragonsrevamped.dragon.attacks

import dev.rolypolyvole.dragonsrevamped.config.ModConfig
import dev.rolypolyvole.dragonsrevamped.data.DragonDamageTypes
import dev.rolypolyvole.dragonsrevamped.util.arenaBounds
import dev.rolypolyvole.dragonsrevamped.util.arenaCenter
import dev.rolypolyvole.dragonsrevamped.util.flyTowards
import dev.rolypolyvole.dragonsrevamped.util.broadcastSound
import dev.rolypolyvole.dragonsrevamped.util.nearbyPlayers
import dev.rolypolyvole.dragonsrevamped.util.sendSound
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.world.entity.EntitySpawnReason
import net.minecraft.world.entity.EntityTypes
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.boss.enderdragon.EnderDragon
import net.minecraft.world.entity.boss.enderdragon.phases.*
import net.minecraft.world.entity.monster.Enderman
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.levelgen.Heightmap
import net.minecraft.world.phys.Vec3
import kotlin.reflect.KClass

class LightningAttack(dragon: EnderDragon) : AbstractDragonAttack(dragon) {

    private companion object {
        const val STRIKE_INTERVAL = 30
        const val WARNING_TICKS = 70
        const val SONIC_CHARGE_TICKS = 34
        const val ENDERMEN_STRUCK = 5

        val STORM_SOUNDS = listOf(
            SoundEvents.LIGHTNING_BOLT_THUNDER,
            SoundEvents.LIGHTNING_BOLT_IMPACT,
            SoundEvents.TRIDENT_THUNDER.value()
        )
    }

    object LightningAttackType : DragonAttackType {
        override fun validPhases(): List<KClass<out DragonPhaseInstance>> =
            super.validPhases() + DragonChargePlayerPhase::class

        override fun canStart(dragon: EnderDragon, recentAttacks: List<AbstractDragonAttack>): Boolean {
            return super.canStart(dragon, recentAttacks) && recentAttacks.none { it is LightningAttack }
        }

        override fun create(dragon: EnderDragon): AbstractDragonAttack {
            return LightningAttack(dragon)
        }
    }

    private lateinit var outpost: Vec3
    private var reachedOutpost = false

    private var ticks = 0
    private var elapsedTicks = 0
    private var shouldEnd: Boolean = false
    private var lastStormSound: SoundEvent? = null

    override fun tick() {
        if (!reachedOutpost && elapsedTicks++ % STRIKE_INTERVAL == 0) {
            strikeDragon()
            playStormSound()
        }

        if (!reachedOutpost) return

        if (ticks++ == 0) {
            hover()
            dragon.broadcastSound(SoundEvents.ENDER_DRAGON_GROWL, pitch = 0.8F + random * 0.3F)
        }

        if (ticks == WARNING_TICKS - SONIC_CHARGE_TICKS) {
            dragon.broadcastSound(SoundEvents.WARDEN_SONIC_CHARGE)
        }

        dragon.nearbyPlayers().filter(::isPlayerExposed).forEach(::warnPlayer)

        if (ticks < WARNING_TICKS) return

        strikeDragon()
        dragon.broadcastSound(SoundEvents.LIGHTNING_BOLT_THUNDER, pitch = 0.8F + random * 0.3F)
        dragon.broadcastSound(SoundEvents.TRIDENT_THUNDER.value(), pitch = 1.0F + random * 0.2F)

        dragon.nearbyPlayers()
            .filter(::isPlayerExposed)
            .forEach(::strikePlayer)

        strikeEndermen()

        shouldEnd = true
    }

    override fun beforeMove() {
        if (reachedOutpost) {
            dragon.deltaMovement = Vec3.ZERO
            return
        }

        if (outpost.distanceToSqr(dragon.position()) < 256.0) {
            reachedOutpost = true
            dragon.deltaMovement = Vec3.ZERO
            return
        }

        dragon.flyTowards(outpost, 1.0)
    }

    override fun start(): Boolean {
        outpost = getOutpostLocation()

        chargeTowards(outpost)
        dragon.broadcastSound(SoundEvents.LIGHTNING_BOLT_THUNDER, pitch = 0.8F + random * 0.3F)

        return true
    }

    override fun end() {
        restoreNormalPhase()
    }

    override fun shouldEnd(): Boolean = shouldEnd

    private fun getOutpostLocation(): Vec3 {
        return dragon.arenaCenter(54.0 + random * 35.0).add(
            random * 100.0 - 50.0,
            0.0,
            random * 100.0 - 50.0
        )
    }

    private fun isPlayerExposed(player: Player): Boolean {
        if (player.isCreative || player.isSpectator || !player.isAlive) return false

        return isUnderOpenSky(player)
    }

    private fun isUnderOpenSky(entity: LivingEntity): Boolean {
        val roofY = level.getHeight(Heightmap.Types.OCEAN_FLOOR, entity.blockX, entity.blockZ)
        return entity.blockY >= roofY
    }

    private fun warnPlayer(player: ServerPlayer) {
        val progress = ticks.toFloat() / WARNING_TICKS
        val interval = Mth.lerpInt(progress, 4, 1)

        if (ticks % interval == 0) {
            player.sendSound(SoundEvents.FLINTANDSTEEL_USE, pitch = Mth.lerp(progress, 1.2F, 2.0F))
        }

        val sparks = Mth.lerpInt(progress, 3, 8)
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, player.x, player.y + 1.0, player.z, sparks, 0.5, 0.8, 0.5, 0.1)
    }

    private fun strikePlayer(player: Player) {
        spawnBolt(player.position())
        damage(player)
    }

    private fun strikeEndermen() {
        level.getEntitiesOfClass(Enderman::class.java, dragon.arenaBounds())
            .filter { it.isAlive && isUnderOpenSky(it) }
            .shuffled()
            .take(ENDERMEN_STRUCK)
            .forEach(::strikeEnderman)
    }

    private fun strikeEnderman(enderman: Enderman) {
        spawnBolt(enderman.position(), silent = true)
        level.playSound(null, enderman.x, enderman.y, enderman.z, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 2.0F, 0.5F + random * 0.2F)
        damage(enderman)
    }

    private fun damage(entity: LivingEntity) {
        val source = DragonDamageTypes.dragonLightning(level, dragon)
        val damage = ModConfig.current.damage.lightning.forDifficulty(level.difficulty)
        entity.hurtServer(level, source, damage)
    }

    private fun strikeDragon() = spawnBolt(dragon.position(), silent = true)

    private fun playStormSound() {
        val sound = STORM_SOUNDS.filter { it != lastStormSound }.random()
        lastStormSound = sound

        dragon.broadcastSound(sound, volume = 0.7F, pitch = 0.5F + random * 0.4F)
    }

    private fun spawnBolt(position: Vec3, silent: Boolean = false) {
        EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.MOB_SUMMONED)?.let {
            it.snapTo(position)
            it.setVisualOnly(true)
            it.isSilent = silent
            level.addFreshEntity(it)
        }
    }
}
