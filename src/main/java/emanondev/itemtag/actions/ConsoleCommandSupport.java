package emanondev.itemtag.actions;

import emanondev.itemedit.utility.VersionUtils;
import emanondev.itemtag.util.SchedulerSupport;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public final class ConsoleCommandSupport {

    private ConsoleCommandSupport() {
    }

    public static boolean dispatch(String command) {
        if (!VersionUtils.hasFoliaAPI()) {
            return Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
        }
        SchedulerSupport.runGlobal(() -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command));
        return true;
    }

    public static void dispatch(Player player, String command, Runnable continuation) {
        if (!VersionUtils.hasFoliaAPI()) {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
            continuation.run();
            return;
        }
        SchedulerSupport.runGlobal(() -> {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
            if (player.isOnline()) {
                SchedulerSupport.run(player, continuation);
            }
        });
    }
}
