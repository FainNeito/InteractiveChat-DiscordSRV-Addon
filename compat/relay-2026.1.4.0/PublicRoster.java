package com.loohp.interactivechatdiscordsrvaddon.integration;

import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.java.JavaPlugin;
import com.loohp.interactivechat.objectholders.OfflineICPlayer;

/** SMP requires Staff. Both command implementations assemble a private mutable map. */
public final class PublicRoster {
    private PublicRoster() {}

    private static final class Staff {
        static final JavaPlugin owner = JavaPlugin.getProvidingPlugin(PublicRoster.class);
        static final EnthusiaStaffDiscordHook hook = new EnthusiaStaffDiscordHook(owner);
    }

    private static boolean hidden(UUID id) {
        return id == null || Staff.owner.getServer().getPluginManager().getPlugin("EnthusiaStaff") == null
                || Staff.hook.hidden(id);
    }

    static <T> void retainVisible(Map<T, Integer> players, Function<T, UUID> id, Predicate<UUID> hidden) {
        players.keySet().removeIf(player -> hidden.test(id.apply(player)));
    }

    public static void filter(Map<OfflinePlayer, Integer> players) {
        retainVisible(players, OfflinePlayer::getUniqueId, PublicRoster::hidden);
    }

    public static boolean online(OfflineICPlayer player) {
        return player.isOnline() && !hidden(player.getUniqueId());
    }
}
