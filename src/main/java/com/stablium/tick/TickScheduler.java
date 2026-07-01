package com.stablium.tick;

import com.stablium.Stablium;
import com.stablium.StabliumConstants;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.PriorityQueue;

public final class TickScheduler {
    private static final PriorityQueue<ScheduledSystem> systems = new PriorityQueue<>();
    private static final PriorityQueue<ScheduledSystem> pending = new PriorityQueue<>();
    private static final Object2IntOpenHashMap<String> tickCounts = new Object2IntOpenHashMap<>();
    private static long totalTickTimeNs = 0;

    private TickScheduler() {}

    public static void init(IEventBus bus) {
        bus.addListener(TickScheduler::onServerTickPre);
        bus.addListener(TickScheduler::onServerTickPost);
    }

    public static void register(String name, int priority, Runnable task, int intervalTicks) {
        systems.add(new ScheduledSystem(name, priority, task, intervalTicks));
        tickCounts.put(name, 0);
    }

    private static void onServerTickPre(ServerTickEvent.Pre event) {
        totalTickTimeNs = System.nanoTime();
    }

    private static void onServerTickPost(ServerTickEvent.Post event) {

        long elapsedNs = System.nanoTime() - totalTickTimeNs;
        long budgetNs = Stablium.CONFIG.tickBudgetTotalSafeMs.get() * 1_000_000L;

        pending.clear();

        while (!systems.isEmpty()) {
            ScheduledSystem sys = systems.poll();
            int tick = tickCounts.getInt(sys.name);
            tickCounts.put(sys.name, tick + 1);

            if (tick % sys.intervalTicks != 0) {
                pending.add(sys);
                continue;
            }

            if (elapsedNs >= budgetNs) {
                pending.add(sys);
                StabliumConstants.LOGGER.debug("TickScheduler: deferring {} (budget {}/{}ms)", 
                    sys.name, elapsedNs / 1_000_000, budgetNs / 1_000_000);
                continue;
            }

            long startNs = System.nanoTime();
            sys.task.run();
            elapsedNs += System.nanoTime() - startNs;

            pending.add(sys);
        }

        systems.addAll(pending);
    }

    private record ScheduledSystem(String name, int priority, Runnable task, int intervalTicks) implements Comparable<ScheduledSystem> {
        @Override
        public int compareTo(ScheduledSystem other) {
            return Integer.compare(this.priority, other.priority);
        }
    }
}
