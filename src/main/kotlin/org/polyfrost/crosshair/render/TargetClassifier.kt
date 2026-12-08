package org.polyfrost.crosshair.render

import net.minecraft.client.Minecraft
//? if >=1.21 {
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.EntityHitResult
//?} else {
/*import net.minecraft.entity.Entity
import net.minecraft.entity.living.LivingEntity
import net.minecraft.entity.living.mob.MobCategory
import net.minecraft.entity.living.player.PlayerEntity as Player
*///?}
import org.polyfrost.crosshair.config.TargetKind

object TargetClassifier {

    fun current(): TargetKind {
        val mc = Minecraft.getInstance()
        val self = mc.player ?: return TargetKind.NORMAL
        //? if >=1.21 {
        val target = (mc.hitResult as? EntityHitResult)?.entity ?: return TargetKind.NORMAL
        //?} else {
        /*val target = mc.crosshairTarget?.entity ?: return TargetKind.NORMAL
        *///?}
        if (target === self || target.isInvisibleTo(self)) return TargetKind.NORMAL
        return classify(self, target)
    }

    private fun someoneOutside(self: Player, team: Any): Boolean {
        val mc = Minecraft.getInstance()
        //? if >=1.21 {
        val level = mc.level ?: return true
        for (player in level.players()) {
            if (player === self || player.isSpectator) continue
            val other = player.team
            if (other != null && other !== team) return true
        }
        val scoreboard = level.scoreboard
        for (info in mc.connection?.onlinePlayers ?: return true) {
            val name = info.profile.name
            if (!isUsername(name)) continue
            val other = scoreboard.getPlayersTeam(name)
            if (other != null && other !== team) return true
        }
        //?} else {
        /*val world = mc.world ?: return true
        for (player in world.players) {
            if (player === self || player.isSpectator) continue
            val other = player.scoreboardTeam
            if (other != null && other !== team) return true
        }
        val scoreboard = world.scoreboard
        for (info in mc.networkHandler?.onlinePlayers ?: return true) {
            val name = info.profile.name
            if (!isUsername(name)) continue
            val other = scoreboard.getTeamOfMember(name)
            if (other != null && other !== team) return true
        }
        *///?}
        return false
    }

    private fun isUsername(name: String): Boolean =
        name.length in 3..16 && name.all { it in 'a'..'z' || it in 'A'..'Z' || it in '0'..'9' || it == '_' }

    private fun classify(self: Player, target: Entity): TargetKind {
        //? if >=1.21 {
        val myTeam = self.team
        val theirTeam = target.team
        val category = target.type.category
        //?} else {
        /*val myTeam = self.scoreboardTeam
        val theirTeam = (target as? LivingEntity)?.scoreboardTeam
        val category = MobCategory.values().firstOrNull { it.type.isInstance(target) }
        *///?}
        if (myTeam != null && theirTeam != null) {
            if (myTeam != theirTeam) return TargetKind.ENEMY
            if (someoneOutside(self, myTeam)) return TargetKind.FRIENDLY
        }

        return when (category) {
            MobCategory.MONSTER -> TargetKind.ENEMY
            MobCategory.CREATURE,
            MobCategory.WATER_CREATURE,
            //? if >=1.21
            MobCategory.WATER_AMBIENT,
            MobCategory.AMBIENT,
            -> TargetKind.FRIENDLY

            else -> if (target is Player) TargetKind.ENEMY else TargetKind.NORMAL
        }
    }
}
