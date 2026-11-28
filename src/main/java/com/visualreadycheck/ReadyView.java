package com.visualreadycheck;

import java.util.Collections;
import java.util.List;

/** Immutable snapshot shared with Swing and the overlay renderer. */
final class ReadyView
{
    final String status;
    final String id;
    final List<String> rows;
    final boolean canStart;
    final boolean canReady;
    final boolean visible;
    final boolean active;

    ReadyView(String status, String id, List<String> rows, boolean canStart, boolean canReady, boolean visible, boolean active)
    {
        this.status = status;
        this.id = id;
        this.rows = Collections.unmodifiableList(rows);
        this.canStart = canStart;
        this.canReady = canReady;
        this.visible = visible;
        this.active = active;
    }

    static ReadyView empty()
    {
        return new ReadyView("Join an in-game raid lobby", null, Collections.emptyList(), false, false, false, false);
    }
}
