package emanondev.itemtag.util;

import emanondev.itemedit.utility.SchedulerUtils;
import emanondev.itemedit.utility.VersionUtils;
import emanondev.itemtag.ItemTag;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.function.Consumer;

public final class SchedulerSupport {

    private SchedulerSupport() {
    }

    public static void run(Player player, Runnable task) {
        SchedulerUtils.run(plugin(), player, task);
    }

    public static void runLater(Player player, long delayTicks, Runnable task) {
        SchedulerUtils.runLater(plugin(), player, delayTicks, task);
    }

    public static void run(Location location, Runnable task) {
        SchedulerUtils.run(plugin(), location, task);
    }

    public static void runLater(Location location, long delayTicks, Runnable task) {
        SchedulerUtils.runLater(plugin(), location, delayTicks, task);
    }

    public static void runGlobal(Runnable task) {
        if (!VersionUtils.hasFoliaAPI()) {
            Bukkit.getScheduler().runTask(plugin(), task);
            return;
        }
        Object scheduler = getGlobalRegionScheduler();
        try {
            Method execute = scheduler.getClass().getMethod("execute", Plugin.class, Runnable.class);
            execute.invoke(scheduler, plugin(), task);
        } catch (NoSuchMethodException ignored) {
            invokeGlobalTask(scheduler, "run", task, 0L);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to schedule Folia global task", e);
        }
    }

    public static void runGlobalLater(long delayTicks, Runnable task) {
        if (delayTicks <= 0L) {
            runGlobal(task);
            return;
        }
        if (!VersionUtils.hasFoliaAPI()) {
            Bukkit.getScheduler().runTaskLater(plugin(), task, delayTicks);
            return;
        }
        invokeGlobalTask(getGlobalRegionScheduler(), "runDelayed", task, delayTicks);
    }

    public static boolean dispatchConsoleCommand(String command) {
        if (!VersionUtils.hasFoliaAPI()) {
            return Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
        }
        runGlobal(() -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command));
        return true;
    }

    private static Plugin plugin() {
        return ItemTag.get();
    }

    private static Object getGlobalRegionScheduler() {
        try {
            return Bukkit.getServer().getClass().getMethod("getGlobalRegionScheduler").invoke(Bukkit.getServer());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to access Folia global region scheduler", e);
        }
    }

    @SuppressWarnings("unchecked")
    private static void invokeGlobalTask(Object scheduler, String methodName, Runnable task, long delayTicks) {
        try {
            Consumer<Object> consumer = ignored -> task.run();
            if ("run".equals(methodName)) {
                scheduler.getClass().getMethod(methodName, Plugin.class, Consumer.class).invoke(scheduler, plugin(), consumer);
                return;
            }
            scheduler.getClass().getMethod(methodName, Plugin.class, Consumer.class, long.class)
                    .invoke(scheduler, plugin(), consumer, delayTicks);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to invoke Folia global scheduler method " + methodName, e);
        }
    }
}
