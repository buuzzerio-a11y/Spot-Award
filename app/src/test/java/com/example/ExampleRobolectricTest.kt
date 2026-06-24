package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.ui.SpotAwardViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Spot Award", appName)
  }

  @Test
  fun `test SpotAwardViewModel initialization`() = kotlinx.coroutines.runBlocking {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val database = AppDatabase.getDatabase(app)
    val dao = database.userProfileDao()
    val profile = dao.getProfileDirect()
    // It should either return null or the prepopulated profile
    println("Initialized profile successfully: $profile")
    val viewModel = SpotAwardViewModel(app)
    assertNotNull(viewModel)
  }
}
