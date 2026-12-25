package org.polyfrost.crosshair.render

import net.minecraft.client.Minecraft
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.entity.monster.Enemy
import net.minecraft.world.entity.player.Player
//? if >=1.21 {
import net.minecraft.world.phys.EntityHitResult
//?} else {
/*import net.minecraft.world.entity.LivingEntity
*///?}
import org.polyfrost.crosshair.config.TargetKind

object TargetClassifier {

    fun current(): TargetKind {
        val mc = Minecraft.getInstance()
        val self = mc.player ?: return TargetKind.NORMAL
        //? if >=1.21 {
        val target = (mc.hitResult as? EntityHitResult)?.entity ?: return TargetKind.NORMAL
        //?} else {
        /*val target = mc.hitResult?.entity ?: return TargetKind.NORMAL
        *///?}
        if (target === self || target.isInvisibleTo(self)) return TargetKind.NORMAL
        return classify(self, target)
    }

    // Minemen puts every player, duel opponents included, on shared rank teams used for tab sorting,
    // so a shared team there does not mean an ally.
    private fun teamsAreRanks(): Boolean {
        val address = Minecraft.getInstance().currentServer?.ip ?: return false
        var end = address.indexOf(':')
        if (end < 0) end = address.length
        if (end > 0 && address[end - 1] == '.') end--
        return MINEMEN_DOMAINS.any { isDomain(address, end, it) }
    }

    // Official addresses listed on minemen.club/support; all resolve to Minemen's proxies.
    private val MINEMEN_DOMAINS = arrayOf("minemen.club", "mineman.club", "minemenclub.com", "icantjoinlmfao.club")

    //? if <1.21 {
    /*// values() copies the array on every call
    private val MOB_CATEGORIES = MobCategory.values()
    *///?}

    private fun isDomain(address: String, end: Int, domain: String): Boolean {
        val start = end - domain.length
        return start >= 0 && address.regionMatches(start, domain, 0, domain.length, ignoreCase = true) &&
            (start == 0 || address[start - 1] == '.')
    }

    private fun classify(self: Player, target: Entity): TargetKind {
        val myTeam = self.team
        //? if >=1.21 {
        val theirTeam = target.team
        val category = target.type.category
        //?} else {
        /*val theirTeam = (target as? LivingEntity)?.team
        val category = MOB_CATEGORIES.firstOrNull { it.type.isInstance(target) }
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
