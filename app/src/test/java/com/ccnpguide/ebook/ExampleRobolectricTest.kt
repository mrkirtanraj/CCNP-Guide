package com.ccnpguide.ebook

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context and verify offline pdf asset`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("CCNP Guide", appName)

        val assetsList = context.assets.list("")?.toList().orEmpty()
        assertTrue("ccnp_combo.pdf must be packaged in APK assets", "ccnp_combo.pdf" in assetsList)
    }
}
