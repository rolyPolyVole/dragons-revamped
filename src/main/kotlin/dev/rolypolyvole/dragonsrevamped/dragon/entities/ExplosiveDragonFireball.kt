package dev.rolypolyvole.dragonsrevamped.dragon.entities

import dev.rolypolyvole.dragonsrevamped.config.ModConfig
import dev.rolypolyvole.dragonsrevamped.data.DragonDamageTypes
import dev.rolypolyvole.dragonsrevamped.util.ExplosionAnimation
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.PowerParticleOption
import net.minecraft.network.protocol.game.ClientboundProjectilePowerPacket
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.tags.BlockTags
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.boss.enderdragon.EnderDragon
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.entity.projectile.hurtingprojectile.DragonFireball
import net.minecraft.world.level.Explosion
import net.minecraft.world.level.ExplosionDamageCalculator
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import kotlin.math.sqrt

class ExplosiveDragonFireball(level: Level, owner: LivingEntity, direction: Vec3) : DragonFireball(level, owner, direction) {

    private val dragon = owner

    fun launch(velocity: Vec3) {
        deltaMovement = velocity
        accelerationPower = velocity.length() * (1.0 / inertia - 1.0)
    }

    override fun startSeenByPlayer(player: ServerPlayer) {
        super.startSeenByPlayer(player)
        player.connection.send(ClientboundProjectilePowerPacket(id, accelerationPower))
    }

    override fun shouldBeSaved(): Boolean = false

    override fun tick() {
        super.tick()

        val serverLevel = level() as? ServerLevel ?: return
        serverLevel.sendParticles(
            PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, 1.0F),
            true, true,
            x, y + 0.5, z,
            3, 0.1, 0.1, 0.1, 0.0
        )

        if (!serverLevel.isPositionEntityTicking(blockPosition())) discard()
    }

    override fun onHit(hitResult: HitResult) {
        if (hitResult.type == HitResult.Type.ENTITY && hitResult is EntityHitResult) {
            if (hitResult.entity is EnderDragon) return
            if (hitResult.entity is Projectile) return
            if (hitResult.entity.noPhysics) return
        }

        val serverLevel = level() as ServerLevel
        val pos = hitResult.location.subtract(deltaMovement.normalize().scale(SURFACE_OFFSET))

        val directHit = (hitResult as? EntityHitResult)?.entity

        createExplosion(serverLevel, pos, directHit)

        discard()
    }

    private fun createExplosion(level: ServerLevel, pos: Vec3, directHit: Entity?) {
        val blocks = captureBlocks(level, pos)

        val maxDamage = ModConfig.current.damage.fireball.forDifficulty(level.difficulty)

        level.explode(
            this,
            DragonDamageTypes.dragonFireball(level, this, dragon),
            FireballDamage(maxDamage, directHit),
            pos.x, pos.y, pos.z,
            2.2F,
            false,
            Level.ExplosionInteraction.MOB
        )

        ExplosionAnimation.play(level, blocks, 0.6)
    }

    private fun captureBlocks(level: ServerLevel, center: Vec3): List<Pair<BlockPos, BlockState>> {
        val blocks = mutableListOf<Pair<BlockPos, BlockState>>()
        val radius = 2
        val centerX = Mth.floor(center.x)
        val centerY = Mth.floor(center.y)
        val centerZ = Mth.floor(center.z)

        for (x in -radius..radius) {
            for (y in -radius..radius) {
                for (z in -radius..radius) {
                    val pos = BlockPos(centerX + x, centerY + y, centerZ + z)
                    val state = level.getBlockState(pos)

                    if (!state.isAir && (!state.`is`(BlockTags.DRAGON_IMMUNE))) {
                        blocks.add(pos to state)
                    }
                }
            }
        }

        return blocks
    }

    private class FireballDamage(private val maxDamage: Float, private val directHit: Entity?) : ExplosionDamageCalculator() {
        override fun getEntityDamageAmount(explosion: Explosion, entity: Entity, exposure: Float): Float {
            if (entity === directHit) return maxDamage

            val distance = sqrt(entity.boundingBox.distanceToSqr(explosion.center()))
            val reach = explosion.radius() * 2.0
            val falloff = Mth.clampedLerp(distance / reach, 1.0, EDGE_DAMAGE)

            return (maxDamage * falloff * exposure).toFloat()
        }
    }

    private companion object {
        const val EDGE_DAMAGE = 0.4
        const val SURFACE_OFFSET = 0.2
    }
}
