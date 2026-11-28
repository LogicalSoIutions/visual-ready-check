package com.visualreadycheck;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

/** Pure state machine; all production access is confined to the client thread. */
final class ReadyCheck
{
    final String id;
    final long leader;
    final long deadline;
    final Set<Long> members;
    final Set<Long> ready = new LinkedHashSet<>();
    private String result;
    private long finishedAt;

    ReadyCheck(String id, long leader, long deadline, Collection<Long> members)
    {
        this.id = id;
        this.leader = leader;
        this.deadline = deadline;
        this.members = new LinkedHashSet<>(members);
    }

    boolean markReady(String checkId, long sender, long now)
    {
        tick(now);
        if (result != null || !id.equals(checkId) || !members.contains(sender)) { return false; }
        boolean changed = ready.add(sender);
        if (ready.containsAll(members)) { finish("Everyone is ready!", now); }
        return changed;
    }

    void tick(long now)
    {
        if (result == null && now >= deadline) { finish("Time expired", now); }
    }

    void cancel(String reason, long now)
    {
        if (result == null) { finish(reason, now); }
    }

    private void finish(String reason, long now) { result = reason; finishedAt = now; }
    boolean active() { return result == null; }
    String result() { return result; }
    boolean visible(long now) { return active() || now - finishedAt < 8000; }
}
