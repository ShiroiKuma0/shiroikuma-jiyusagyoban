package com.sysadmindoc.ruledeck.ui.charts

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WeekRuleBetweenTest {
    @Test fun mondayOverSundayEndsAWeek() = assertEquals(2.5.dp, weekRuleBetween(20261130, 20261129))
    @Test fun saturdayOverFridayEndsTheWeekend() = assertEquals(1.dp, weekRuleBetween(20261128, 20261127))
    @Test fun sundayOverFridayWithNoSaturdayRowStillEndsTheWeekend() = assertEquals(1.dp, weekRuleBetween(20261206, 20261204))
    @Test fun sundayOverSaturdayHasNone() = assertNull(weekRuleBetween(20261129, 20261128))
    @Test fun wednesdayOverSundayWithMissingRowsEndsAWeek() = assertEquals(2.5.dp, weekRuleBetween(20261202, 20261129))
    @Test fun weekdaysHaveNone() = assertNull(weekRuleBetween(20261203, 20261202))
}
