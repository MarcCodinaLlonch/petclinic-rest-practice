package org.springframework.samples.petclinic.util;

import org.aspectj.lang.ProceedingJoinPoint;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests unitaris de CallMonitoringAspect (sense Spring, amb Mockito).
 * Les crides simulen una durada coneguda amb espera activa per validar la mitjana.
 */
class CallMonitoringAspectTests {

    private CallMonitoringAspect aspect;
    private ProceedingJoinPoint joinPoint;

    @BeforeEach
    void init() {
        aspect = new CallMonitoringAspect();
        joinPoint = mock(ProceedingJoinPoint.class);
        when(joinPoint.toShortString()).thenReturn("Repo.method()");
    }

    private void slowCall(long millis) throws Throwable {
        when(joinPoint.proceed()).thenAnswer(inv -> {
            long end = System.nanoTime() + millis * 1_000_000L;
            while (System.nanoTime() < end) {
                Thread.onSpinWait();
            }
            return "ok";
        });
        aspect.invoke(joinPoint);
    }

    @Test
    void enabledByDefaultAndCanBeDisabled() {
        assertThat(aspect.isEnabled()).isTrue();
        aspect.setEnabled(false);
        assertThat(aspect.isEnabled()).isFalse();
    }

    @Test
    void callTimeIsZeroWithoutCalls() {
        assertThat(aspect.getCallCount()).isZero();
        assertThat(aspect.getCallTime()).isZero();
    }

    @Test
    void invokeWhenEnabledCountsCallAndReturnsResult() throws Throwable {
        when(joinPoint.proceed()).thenReturn("resultat");
        Object result = aspect.invoke(joinPoint);
        assertThat(result).isEqualTo("resultat");
        assertThat(aspect.getCallCount()).isEqualTo(1);
    }

    @Test
    void callTimeIsAverageOfAccumulatedTime() throws Throwable {
        slowCall(100);
        slowCall(100);
        assertThat(aspect.getCallCount()).isEqualTo(2);
        assertThat(aspect.getCallTime()).isBetween(90L, 190L);
    }

    @Test
    void invokeCountsCallEvenWhenTargetThrows() throws Throwable {
        when(joinPoint.proceed()).thenThrow(new IllegalStateException("error"));
        try {
            aspect.invoke(joinPoint);
        } catch (IllegalStateException e) {
            assertThat(e.getMessage()).isEqualTo("error");
        }
        assertThat(aspect.getCallCount()).isEqualTo(1);
    }

    @Test
    void invokeWhenDisabledDoesNotCount() throws Throwable {
        aspect.setEnabled(false);
        when(joinPoint.proceed()).thenReturn("resultat");
        Object result = aspect.invoke(joinPoint);
        assertThat(result).isEqualTo("resultat");
        assertThat(aspect.getCallCount()).isZero();
        verify(joinPoint, never()).toShortString();
    }

    @Test
    void resetClearsCounters() throws Throwable {
        slowCall(50);
        aspect.reset();
        assertThat(aspect.getCallCount()).isZero();
        assertThat(aspect.getCallTime()).isZero();
    }
}
