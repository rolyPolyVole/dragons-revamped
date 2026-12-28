package dev.rolypolyvole.dragonsrevamped.dragon.attacks

import dev.rolypolyvole.dragonsrevamped.config.ModConfig
import dev.rolypolyvole.dragonsrevamped.util.flyTowards
import dev.rolypolyvole.dragonsrevamped.util.broadcastSound
import dev.rolypolyvole.dragonsrevamped.util.nearbyPlayers
import dev.rolypolyvole.dragonsrevamped.util.xz
import net.minecraft.commands.arguments.EntityAnchorArgument
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.boss.enderdragon.EnderDragon
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3

class ChargeAttack(dragon: EnderDragon) : AbstractDragonAttack(dragon) {

    object ChargeAttackType : DragonAttackType {
        override fun create(dragon: EnderDragon): AbstractDragonAttack {
            return ChargeAttack(dragon)
        }
    }

    private var ticks = 0

    private var target: ServerPlayer? = null
    private var targetLocation: Vec3? = null
    private var direction: Vec3? = null

    private var hasHitTarget = false
    private var resurfacing = false
    private var shouldEnd = false

    var chargeSpeedMultiplier: Double = 1.0

    override fun tick() {
        ticks++

        if (targetLocation != null) {
            val vector = targetLocation!!.subtract(dragon.position()).reverse()
            dragon.lookAt(EntityAnchorArgument.Anchor.FEET, dragon.position().add(vector))
        }
    }

    override fun allowsReturnToCenter(): Boolean = false

    override fun beforeMove() {
        val target = this.target

        if (target == null || target.hasDisconnected()) {
            shouldEnd = true
            return
        }

        if (ticks < 20) return

        if (ticks == 20) {
            targetLocation = getTargetLocation()
            direction = targetLocation!!.subtract(dragon.position()).normalize()
        }

        if (!resurfacing && !hasHitTarget && ticks > 20 && ticks % 5 == 0 && target.isAlive) {
            val newTarget = getTargetLocation()

            if (newTarget.distanceToSqr(targetLocation!!) < 100.0) {
                targetLocation = newTarget
                direction = targetLocation!!.subtract(dragon.position()).normalize()

                chargeTowards(targetLocation!!)
            }
        }

        if (!resurfacing && ticks > 20) {
            val currentTarget = targetLocation ?: return
            val currentDirection = direction ?: return
            val remaining = currentTarget.subtract(dragon.position())

            if (remaining.dot(currentDirection) <= 0 || dragon.position().distanceTo(currentTarget) < 5.0) {
                resurfacing = true

                val horizontal = currentDirection.multiply(1.0, 0.0, 1.0).normalize()
                val newDirection = Vec3(horizontal.x, 1.0, horizontal.z).normalize()

                targetLocation = dragon.position().add(newDirection.scale(50.0))

                chargeTowards(targetLocation!!)
            }
        }

        val speed = (if (resurfacing) 1.4 else 1.8 * ModConfig.current.dragon.diveSpeedMultiplier) * chargeSpeedMultiplier
        dragon.flyTowards(targetLocation ?: return, speed)
    }

    override fun onHit(entity: Entity) {
        if (entity == target) hasHitTarget = true
    }

    override fun getTurnSpeedMultiplier(): Float {
        return 2.5F
    }

    override fun getLaunchDirection(): Vec3? = direction?.multiply(1.0, 0.0, 1.0)?.normalize()
    override fun getLaunchLimit(): Double = 2.1

    override fun shouldEnd(): Boolean {
        if (shouldEnd || ticks > 200) return true
        if (resurfacing) return dragon.position().distanceTo(targetLocation!!) < 5.0
        return false
    }

    override fun start(): Boolean {
        target = dragon.nearbyPlayers()
            .filter(::isTargetValid)
            .randomOrNull()
            ?: run { shouldEnd = true; return false }

        targetLocation = getTargetLocation()

        chargeTowards(targetLocation!!)
        dragon.broadcastSound(SoundEvents.ENDER_DRAGON_GROWL, pitch = 0.8F + random * 0.3F)

        return true
    }

    override fun end() {
        restoreNormalPhase()
    }

    private fun isTargetValid(player: Player): Boolean =
        !player.isCreative && !player.isSpectator && player.isAlive &&
        player.position().xz().distanceToSqr(dragon.position().xz()) in 625.0..22500.0

    private fun getTargetLocation(): Vec3 {
        val dragonPos = dragon.position()
        val followThrough = target!!.position().subtract(dragonPos).normalize().scale(10.0)

        return target!!.position().subtract(0.0, 0.5, 0.0).add(followThrough)
    }
}
