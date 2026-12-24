package org.polyfrost.crosshair.render

import net.minecraft.client.Minecraft
//? if >=1.21 {
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.entity.monster.Enemy
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.EntityHitResult
//?} else {
/*import net.minecraft.entity.Entity
import net.minecraft.entity.living.LivingEntity
import net.minecraft.entity.living.mob.MobCategory
import net.minecraft.entity.living.mob.MobEntity as Mob
import net.minecraft.entity.living.mob.monster.Monster as Enemy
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

    // Minemen puts every player, duel opponents included, on shared rank teams used for tab sorting,
    // so a shared team there does not mean an ally.
    private fun teamsAreRanks(): Boolean {
        //? if >=1.21 {
        val address = Minecraft.getInstance().currentServer?.ip ?: return false
        //?} else {
        /*val address = Minecraft.getInstance().currentServerEntry?.ip ?: return false
        *///?}
        var end = address.indexOf(':')
        if (end < 0) end = address.length
        if (end > 0 && address[end - 1] == '.') end--
        return MINEMEN_DOMAINS.any { isDomain(address, end, it) }
    }

    // Official addresses listed on minemen.club/support; all resolve to Minemen's proxies.
    private val MINEMEN_DOMAINS = arrayOf("minemen.club", "mineman.club", "minemenclub.com", "icantjoinlmfao.club")

    private fun isDomain(address: String, end: Int, domain: String): Boolean {
        val start = end - domain.length
        return start >= 0 && address.regionMatches(start, domain, 0, domain.length, ignoreCase = true) &&
            (start == 0 || address[start - 1] == '.')
    }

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
            if (!teamsAreRanks()) return TargetKind.FRIENDLY
        }

        return when (category) {
            MobCategory.MONSTER -> TargetKind.ENEMY
            MobCategory.CREATURE,
            MobCategory.WATER_CREATURE,
            //? if >=1.21
            MobCategory.WATER_AMBIENT,
            MobCategory.AMBIENT,
            -> TargetKind.FRIENDLY

            else -> when (target) {
                is Player, is Enemy -> TargetKind.ENEMY
                is Mob -> TargetKind.FRIENDLY
                else -> TargetKind.NORMAL
            }
        }
    }
}
