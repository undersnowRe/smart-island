/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.agupta07505.smartisland.util

import android.os.Bundle
import android.os.SystemClock
import com.agupta07505.smartisland.model.IslandMode
import com.agupta07505.smartisland.model.IslandNotification
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PixelRegressionTest {

    private fun bundle(bundle: Bundle.() -> Unit): Bundle = Bundle().apply(bundle)

    private fun metricExtras(
        zeroElapsedRealtime: Long = 797183478L,
        countDown: Boolean = true
    ): Bundle = bundle {
        putParcelableArrayList("android.metrics", arrayListOf(
            bundle {
                putBundle("value", bundle {
                    putLong("zeroElapsedRealtime", zeroElapsedRealtime)
                    putBoolean("countDown", countDown)
                })
            }
        ))
    }

    @Test
    fun `metricRemainingMs actual result`() {
        val extras = metricExtras()
        val now = 796885680L
        assertEquals(297798L, TimerStopwatchParser.metricRemainingMs(extras, now))
    }

    @Test
    fun `metricRemainingMs expired clamps to 0`() {
        val extras = metricExtras(zeroElapsedRealtime = 1000L)
        val now = 5000L
        assertEquals(0L, TimerStopwatchParser.metricRemainingMs(extras, now))
    }

    @Test
    fun `metricRemainingMs false countDown ignored returns null`() {
        val extras = metricExtras(countDown = false)
        assertNull(TimerStopwatchParser.metricRemainingMs(extras, SystemClock.elapsedRealtime()))
    }

    @Test
    fun `metricRemainingMs missing value returns null`() {
        val extras = bundle {
            putParcelableArrayList("android.metrics", arrayListOf(
                bundle {
                    // no "value" key
                }
            ))
        }
        assertNull(TimerStopwatchParser.metricRemainingMs(extras, SystemClock.elapsedRealtime()))
    }

    @Test
    fun `metricRemainingMs multiple nearest positive`() {
        val extras = bundle {
            putParcelableArrayList("android.metrics", arrayListOf(
                bundle {
                    putBundle("value", bundle {
                        putLong("zeroElapsedRealtime", 797183478L)
                        putBoolean("countDown", true)
                    })
                },
                bundle {
                    putBundle("value", bundle {
                        putLong("zeroElapsedRealtime", 796886680L)
                        putBoolean("countDown", true)
                    })
                }
            ))
        }
        val now = 796885680L
        assertEquals(1000L, TimerStopwatchParser.metricRemainingMs(extras, now))
    }

    @Test
    fun `StaleCardSweep regression for synthetic music`() {
        fun card(
            key: String,
            mode: IslandMode = IslandMode.Music,
            time: Long = 1_000L
        ) = IslandNotification(
            key = key, packageName = "app.one", appName = "app.one", title = key, text = "", timeMillis = time, mode = mode
        )

        val removedCards = listOf(card("timer", IslandMode.Timer), card("media_session:app.one", IslandMode.Music))
        assertEquals(listOf("timer"), StaleCardSweep.keysToDrop(removedCards, activeKeys = emptySet()))

        val visibleCards = listOf(card("a", IslandMode.Stopwatch), card("b", IslandMode.Navigation))
        assertEquals(emptyList<String>(), StaleCardSweep.keysToDrop(visibleCards, setOf("a", "b")))
    }
}