package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.SelfiePhoto
import com.example.data.SelfieRepository
import com.example.ui.CameraViewModel
import com.example.ui.CameraViewModelFactory
import com.example.ui.SomiCameraApp
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun greeting_screenshot() {
    // Mock the SelfiePhotoDao to bypass disk requirements during unit tests
    val mockDao = object : com.example.data.SelfiePhotoDao {
        override fun getAllPhotos(): Flow<List<SelfiePhoto>> = flowOf(emptyList())
        override suspend fun insertPhoto(photo: SelfiePhoto) {}
        override suspend fun deletePhotoById(id: Int) {}
    }
    
    val mockRepo = SelfieRepository(mockDao)

    composeTestRule.setContent {
      MyApplicationTheme {
        val viewModel: CameraViewModel = viewModel(factory = CameraViewModelFactory(mockRepo))
        SomiCameraApp(viewModel = viewModel)
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}
