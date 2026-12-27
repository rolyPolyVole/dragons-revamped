package dev.rolypolyvole.dragonsrevamped.util

import dev.rolypolyvole.dragonsrevamped.config.ModConfig
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.TicketType
import net.minecraft.util.Mth
import net.minecraft.world.entity.boss.enderdragon.EnderDragon
import net.minecraft.world.phys.Vec3
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

private const val MAX_ARENA_DISTANCE = 150.0
private const val CHUNK_TICKET_INTERVAL = 10
private const val CHUNK_TICKET_RADIUS = 3
private const val MAX_DEPTH_BELOW_PODIUM = 50

private const val CLIENT_DELAY = 3
private const val NECK_START = 2.75
private const val NECK_SEGMENTS = 5
private const val NECK_SEGMENT_LENGTH = 0.625
private const val NECK_BEND = 1.5F
private const val HEAD_LENGTH = 0.625

fun EnderDragon.flyTowards(target: Vec3, speed: Double) {
    deltaMovement = target.subtract(position()).normalize().scale(speed * ModConfig.current.dragon.speedMultiplier)
}

fun EnderDragon.turnTowards(target: Vec3, maxStep: Float) {
    yRot = Mth.approachDegrees(yRot, yawTowards(target), maxStep)
}

fun EnderDragon.isFacing(target: Vec3, tolerance: Float): Boolean =
    Mth.degreesDifferenceAbs(yRot, yawTowards(target)) <= tolerance

private fun EnderDragon.yawTowards(target: Vec3): Float =
    180.0F - (atan2(target.x - x, target.z - z) * Mth.RAD_TO_DEG).toFloat()

fun EnderDragon.visibleMouthPosition(): Vec3 {
    val bodyYaw = visibleYaw(7)
    val neckYaw = visibleYaw(6)

    var mouth = position().add(forward(bodyYaw).scale(NECK_START))

    for (segment in 0 until NECK_SEGMENTS) {
        val bend = Mth.wrapDegrees(visibleYaw(NECK_SEGMENTS - segment) - neckYaw) * NECK_BEND
        mouth = mouth.add(forward(bodyYaw + bend).scale(NECK_SEGMENT_LENGTH))
    }

    val headTurn = Mth.wrapDegrees(visibleYaw(0) - neckYaw)
    mouth = mouth.add(forward(bodyYaw + headTurn).scale(HEAD_LENGTH))

    return Vec3(mouth.x, head.getY(0.5), mouth.z)
}

private fun EnderDragon.visibleYaw(ticksAgo: Int): Float = flightHistory.get(ticksAgo + CLIENT_DELAY).yRot()

private fun forward(yaw: Float): Vec3 {
    val radians = Math.toRadians(yaw.toDouble())
    return Vec3(sin(radians), 0.0, -cos(radians))
}

fun EnderDragon.keepChunksTicking() {
    if (tickCount % CHUNK_TICKET_INTERVAL != 0 || nearbyPlayers().isEmpty()) return

    (level() as ServerLevel).chunkSource.addTicketWithRadius(TicketType.ENDER_PEARL, chunkPosition(), CHUNK_TICKET_RADIUS)
}

fun EnderDragon.arenaCenter(height: Double): Vec3 = Vec3.atBottomCenterOf(fightOrigin).add(0.0, podiumY() + height, 0.0)

fun EnderDragon.isOutsideArena(): Boolean {
    val horizontalDistance = position().multiply(1.0, 0.0, 1.0).distanceTo(arenaCenter(0.0).multiply(1.0, 0.0, 1.0))
    return horizontalDistance > MAX_ARENA_DISTANCE
}

fun EnderDragon.isBelowArena(): Boolean = y < podiumY() - MAX_DEPTH_BELOW_PODIUM
