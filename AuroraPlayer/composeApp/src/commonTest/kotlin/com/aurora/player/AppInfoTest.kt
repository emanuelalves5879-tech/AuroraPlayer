package com.aurora.player

import kotlin.test.Test
import kotlin.test.assertTrue

class AppInfoTest {
    @Test
    fun versionFollowsMajorMinorPatch() {
        assertTrue(Regex("""\d+\.\d+\.\d+""").matches(AppInfo.VERSION))
    }
}
