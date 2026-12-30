package com.scheduler;

import com.scheduler.coordination.DistributedLock;
import com.scheduler.coordination.LeaderElector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeaderElectionTest {

    @Mock
    private DistributedLock distributedLock;

    private LeaderElector leaderElector;

    @BeforeEach
    void setUp() {
        leaderElector = new LeaderElector(distributedLock, "scheduler:leader:lock", "node-1", 15);
    }

    @Test
    void tryAcquireOrRenew_acquiresLeadershipWhenLockFree() {
        when(distributedLock.tryLock(eq("scheduler:leader:lock"), eq("node-1"), any(Duration.class)))
                .thenReturn(true);

        boolean acquired = leaderElector.tryAcquireOrRenew();

        assertTrue(acquired);
        assertTrue(leaderElector.isLeader());
    }

    @Test
    void tryAcquireOrRenew_renewsWhenAlreadyLeader() {
        when(distributedLock.tryLock(eq("scheduler:leader:lock"), eq("node-1"), any(Duration.class)))
                .thenReturn(true);
        when(distributedLock.renewLock(eq("scheduler:leader:lock"), eq("node-1"), any(Duration.class)))
                .thenReturn(true);

        assertTrue(leaderElector.tryAcquireOrRenew());
        assertTrue(leaderElector.tryAcquireOrRenew());
        verify(distributedLock).renewLock(eq("scheduler:leader:lock"), eq("node-1"), any(Duration.class));
    }

    @Test
    void stepDown_releasesLockAndClearsLeaderFlag() {
        when(distributedLock.tryLock(eq("scheduler:leader:lock"), eq("node-1"), any(Duration.class)))
                .thenReturn(true);

        leaderElector.tryAcquireOrRenew();
        assertTrue(leaderElector.isLeader());

        leaderElector.stepDown();

        assertFalse(leaderElector.isLeader());
        verify(distributedLock).releaseLock("scheduler:leader:lock", "node-1");
    }
}
