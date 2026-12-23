package work.lqdfxnet.extras;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.platform.event.callback.ServerTickCallback;
import net.minecraft.server.MinecraftServer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;

/* -----------------------------------------------------------
 * Tick Scheduler
 *  - MCreator Code made to work with mod
 * ----------------------------------------------------------- */
final class ServerWorkQueue {
    private static final class ScheduledWork {
        private final Runnable action;
        private int ticksLeft;

        private ScheduledWork(Runnable action, int ticksLeft) {
            this.action = action;
            this.ticksLeft = ticksLeft;
        }
    }

    private static final Collection<ScheduledWork> workQueue = new ConcurrentLinkedQueue<>();

    private ServerWorkQueue() {
    }

    static void initialize() {
        ServerTickCallback.AFTER.register(server -> tick());
    }

    static void queue(int ticks, Runnable action) {
        MinecraftServer server = Balm.platform().server();
        if (server != null && server.isSameThread()) {
            workQueue.add(new ScheduledWork(action, ticks));
        }
    }

    private static void tick() {
        List<ScheduledWork> ready = new ArrayList<>();
        workQueue.forEach(work -> {
            work.ticksLeft--;
            if (work.ticksLeft <= 0) {
                ready.add(work);
            }
        });
        // Remove first, then run: anything a task queues while running waits for the next tick
        workQueue.removeAll(ready);
        ready.forEach(work -> work.action.run());
    }
}
