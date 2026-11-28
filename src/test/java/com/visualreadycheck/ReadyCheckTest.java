package com.visualreadycheck;

import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadyCheckTest
{
    private ReadyCheck check() { return new ReadyCheck("current", 1L, 10000, Arrays.asList(1L, 2L)); }

    @Test public void leaderMustClickToo()
    {
        ReadyCheck check = check();
        assertTrue(check.ready.isEmpty());
        assertTrue(check.markReady("current", 2L, 1000));
        assertTrue(check.active());
        assertTrue(check.markReady("current", 1L, 2000));
        assertFalse(check.active());
        assertEquals("Everyone is ready!", check.result());
    }

    @Test public void ignoresOldChecksOutsidersAndDuplicates()
    {
        ReadyCheck check = check();
        assertFalse(check.markReady("previous", 1L, 1000));
        assertFalse(check.markReady("current", 3L, 1000));
        assertTrue(check.markReady("current", 1L, 1000));
        assertFalse(check.markReady("current", 1L, 1000));
        assertEquals(1, check.ready.size());
    }

    @Test public void clickAtDeadlineCannotTurnTimeoutIntoSuccess()
    {
        ReadyCheck check = check();
        check.markReady("current", 1L, 9000);
        assertFalse(check.markReady("current", 2L, 10000));
        assertEquals("Time expired", check.result());
        assertTrue(check.visible(17999));
        assertFalse(check.visible(18000));
    }

    @Test public void cancellationIsTerminal()
    {
        ReadyCheck check = check();
        check.cancel("Party changed", 1000);
        assertFalse(check.markReady("current", 1L, 2000));
        check.tick(11000);
        assertEquals("Party changed", check.result());
    }
}
