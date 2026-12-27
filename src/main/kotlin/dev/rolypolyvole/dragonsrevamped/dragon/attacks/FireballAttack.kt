package dev.rolypolyvole.dragonsrevamped.dragon.attacks

import dev.rolypolyvole.dragonsrevamped.dragon.entities.ExplosiveDragonFireball
import dev.rolypolyvole.dragonsrevamped.util.arenaCenter
import dev.rolypolyvole.dragonsrevamped.util.flyTowards
import dev.rolypolyvole.dragonsrevamped.util.isFacing
import dev.rolypolyvole.dragonsrevamped.util.turnTowards
import dev.rolypolyvole.dragonsrevamped.util.broadcastSound
import dev.rolypolyvole.dragonsrevamped.util.nearbyPlayers
import dev.rolypolyvole.dragonsrevamped.util.visibleMouthPosition
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.PowerParticleOption
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.boss.enderdragon.EnderDragon
import net.minecraft.world.entity.boss.enderdragon.phases.*
import net.minecraft.world.level.block.LevelEvent
import net.minecraft.world.phys.Vec3
import kotlin.math.*
import kotlin.reflect.KClass

class FireballAttack(dragon: EnderDragon) : AbstractDragonAttack(dragon) {

    object FireballAttackType : DragonAttackType {
        override fun validPhases(): List<KClass<out DragonPhaseInstance>> =
            super.validPhases() + DragonChargePlayerPhase::class

        override fun canStart(dragon: EnderDragon, recentAttacks: List<AbstractDragonAttack>): Boolean {
            return super.canStart(dragon, recentAttacks) && recentAttacks.none { it is FireballAttack }
        }

        override fun create(dragon: EnderDragon): AbstractDragonAttack {
            return FireballAttack(dragon)
        }
    }

    private enum class Stage {
        WAIT, TURN, SETTLE, SPRAY
    }

    private lateinit var outpost: Vec3
    private var reachedOutpost = false

    private var roarTicks = 0

    private var stage = Stage.WAIT
    private var stageTicks = 0

    private var target: ServerPlayer? = null
    private var shouldEnd: Boolean = false

    override fun tick() {
        if (roarTicks++ <= 10) {
            dragon.broadcastSound(SoundEvents.ENDER_DRAGON_GROWL, pitch = 0.8F + random * 0.3F)
        }

        if (!reachedOutpost) return

        stageTicks++
        spawnMouthBreathParticles()

        when (stage) {
            Stage.WAIT -> tickWait()
            Stage.TURN -> tickTurn()
            Stage.SETTLE -> tickSettle()
            Stage.SPRAY -> tickSpray()
        }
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
        dragon.broadcastSound(SoundEvents.ENDER_DRAGON_GROWL, pitch = 0.8F + random * 0.3F)

        return true
    }

    override fun end() {
        restoreNormalPhase()
    }

    override fun shouldEnd(): Boolean = shouldEnd

    private fun tickWait() {
        if (stageTicks == 1) {
            hover()
            dragon.broadcastSound(SoundEvents.ENDER_DRAGON_GROWL, pitch = 0.8F + random * 0.3F)
        }

        if (stageTicks >= WAIT_TICKS) {
            target = findTarget()
            enterStage(Stage.TURN)
        }
    }

    private fun tickTurn() {
        val target = aimAtTarget() ?: return

        if (dragon.isFacing(target.position(), FACING_TOLERANCE) || stageTicks >= MAX_TURN_TICKS) {
            enterStage(Stage.SETTLE)
        }
    }

    private fun tickSettle() {
        aimAtTarget() ?: return

        if (stageTicks >= SETTLE_TICKS) {
            enterStage(Stage.SPRAY)
        }
    }

    private fun tickSpray() {
        val target = aimAtTarget() ?: return

        if (stageTicks % AIMED_INTERVAL == 0) {
            shootFireballAt(target.position())
        }

        if (stageTicks % STRAY_INTERVAL == 0) {
            shootFireballAt(strayPosition(target.position()))
        }

        if (stageTicks >= SPRAY_TICKS) {
            shouldEnd = true
        }
    }

    private fun enterStage(next: Stage) {
        stage = next
        stageTicks = 0
    }

    private fun aimAtTarget(): ServerPlayer? {
        val current = target?.takeIf { it.isAlive }

        if (current == null) {
            shouldEnd = true
            return null
        }

        dragon.turnTowards(current.position(), TURN_SPEED)
        return current
    }

    private fun findTarget(): ServerPlayer? {
        return dragon.nearbyPlayers()
            .filter { !it.isCreative && !it.isSpectator && it.isAlive }
            .filter { it.position().distanceToSqr(dragon.position()) < 22500.0 }
            .filter { dragon.hasLineOfSight(it) }
            .randomOrNull()
    }

    private fun getOutpostLocation(): Vec3 {
        return dragon.arenaCenter(14.0 + random * 35.0).add(
            random * 100.0 - 50.0,
            0.0,
            random * 100.0 - 50.0
        )
    }

    private fun spawnMouthBreathParticles() {
        val mouth = dragon.visibleMouthPosition()

        val radius = 0.7

        repeat(20) {
            val theta = random * Math.PI * 2
            val phi = acos(2.0 * random - 1.0)
            val r = radius * cbrt(random)
            val x = r * sin(phi) * cos(theta)
            val y = r * sin(phi) * sin(theta)
            val z = r * cos(phi)

            level.sendParticles(
                PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, 1.0F),
                true, true,
                mouth.x + x, mouth.y + y, mouth.z + z,
                1, 0.0, 0.0, 0.0, 0.0
            )
        }
    }

    private fun strayPosition(center: Vec3): Vec3 = center.add(
        dragon.random.nextGaussian() * SPREAD,
        0.0,
        dragon.random.nextGaussian() * SPREAD
    )

    private fun shootFireballAt(targetPos: Vec3) {
        val facing = targetPos.subtract(dragon.position()).normalize()
        val mouthOffset = facing.multiply(1.0, 0.0, 1.0).normalize().scale(6.5)
        val mouth = dragon.position().add(mouthOffset).subtract(0.0, 0.5, 0.0)
        val velocity = targetPos.subtract(mouth).normalize()

        level.levelEvent(null, LevelEvent.SOUND_DRAGON_FIREBALL, dragon.blockPosition(), 0)

        val fireball = ExplosiveDragonFireball(level, dragon, velocity)
        fireball.snapTo(mouth.x, mouth.y, mouth.z, 0.0f, 0.0f)
        fireball.deltaMovement = velocity.scale(2.5)
        level.addFreshEntity(fireball)
    }

    private companion object {
        const val WAIT_TICKS = 40
        const val MAX_TURN_TICKS = 80
        const val SETTLE_TICKS = 10
        const val SPRAY_TICKS = 110
        const val AIMED_INTERVAL = 20
        const val STRAY_INTERVAL = 4
        const val SPREAD = 4.0
        const val TURN_SPEED = 4.0F
        const val FACING_TOLERANCE = 5.0F
    }
}
