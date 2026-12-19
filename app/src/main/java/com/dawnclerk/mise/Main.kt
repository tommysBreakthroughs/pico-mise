package com.dawnclerk.mise

import androidx.compose.ui.unit.dp
import com.dawnclerk.mise.content.CookPage
import com.dawnclerk.mise.content.HomePage
import com.dawnclerk.mise.content.TimerVolume
import com.dawnclerk.mise.navigation.MiseWindows
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.foundation.dsl.DefaultWindowContainer
import com.pico.spatial.ui.foundation.dsl.Form
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope
import com.pico.spatial.ui.foundation.dsl.VolumeAlignment
import com.pico.spatial.ui.foundation.dsl.WindowContainer
import com.pico.spatial.ui.foundation.dsl.WindowContainerSize
import com.pico.spatial.ui.platform.resize.ContainerResizeType

fun mainApp(scope: SpatialAppScope) = with(scope) {
    DefaultWindowContainer {
        PicoTheme {
            HomePage()
        }
    }

    WindowContainer(
        id = MiseWindows.COOK,
        form = Form.Planar,
        defaultSize = WindowContainerSize(width = 1280.dp, height = 760.dp),
        resizeType = ContainerResizeType.ContentMinSize,
        enableMaterialBackground = true,
    ) {
        PicoTheme {
            CookPage()
        }
    }

    WindowContainer(
        id = MiseWindows.TIMER,
        form = Form.Volumetric,
        defaultSize = WindowContainerSize(width = 1000.dp, height = 1000.dp, depth = 1000.dp),
        resizeType = ContainerResizeType.ContentSize,
        volumeAlignment = VolumeAlignment.Tilted,
        enableMaterialBackground = false,
    ) {
        PicoTheme {
            TimerVolume()
        }
    }
}
