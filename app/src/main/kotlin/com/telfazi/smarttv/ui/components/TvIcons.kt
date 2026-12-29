package com.telfazi.smarttv.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** Lightweight, crisp vector icon set for Telfazi Smart TV (zero extra icon-pack bloat). */
object TvIcons {
  private fun vector(name: String, block: ImageVector.Builder.() -> Unit): ImageVector {
    return ImageVector.Builder(
      name = name,
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
    ).apply(block).build()
  }

  val Tv: ImageVector by lazy {
    vector("Tv") {
      path(
        fill = null,
        stroke = SolidColor(Color.White),
        strokeLineWidth = 1.9f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
      ) {
        moveTo(4f, 6f)
        lineTo(20f, 6f)
        arcTo(2f, 2f, 0f, false, true, 22f, 8f)
        lineTo(22f, 17f)
        arcTo(2f, 2f, 0f, false, true, 20f, 19f)
        lineTo(4f, 19f)
        arcTo(2f, 2f, 0f, false, true, 2f, 17f)
        lineTo(2f, 8f)
        arcTo(2f, 2f, 0f, false, true, 4f, 6f)
        close()
        moveTo(8f, 21f)
        lineTo(16f, 21f)
        moveTo(9f, 3f)
        lineTo(12f, 6f)
        lineTo(15f, 3f)
      }
    }
  }

  val Play: ImageVector by lazy {
    vector("Play") {
      path(fill = SolidColor(Color.White)) {
        moveTo(7f, 5f)
        lineTo(19f, 12f)
        lineTo(7f, 19f)
        close()
      }
    }
  }

  val Pause: ImageVector by lazy {
    vector("Pause") {
      path(fill = SolidColor(Color.White)) {
        moveTo(6f, 5f); lineTo(10f, 5f); lineTo(10f, 19f); lineTo(6f, 19f); close()
        moveTo(14f, 5f); lineTo(18f, 5f); lineTo(18f, 19f); lineTo(14f, 19f); close()
      }
    }
  }

  val SkipNext: ImageVector by lazy {
    vector("SkipNext") {
      path(fill = SolidColor(Color.White)) {
        moveTo(5f, 6f); lineTo(15f, 12f); lineTo(5f, 18f); close()
        moveTo(16.5f, 6f); lineTo(19f, 6f); lineTo(19f, 18f); lineTo(16.5f, 18f); close()
      }
    }
  }

  val SkipPrev: ImageVector by lazy {
    vector("SkipPrev") {
      path(fill = SolidColor(Color.White)) {
        moveTo(19f, 6f); lineTo(9f, 12f); lineTo(19f, 18f); close()
        moveTo(5f, 6f); lineTo(7.5f, 6f); lineTo(7.5f, 18f); lineTo(5f, 18f); close()
      }
    }
  }

  val Power: ImageVector by lazy {
    vector("Power") {
      path(
        fill = null,
        stroke = SolidColor(Color.White),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
      ) {
        moveTo(12f, 3f); lineTo(12f, 11f)
        moveTo(6.6f, 6.6f)
        arcTo(8f, 8f, 0f, true, false, 17.4f, 6.6f)
      }
    }
  }

  val VolumeOn: ImageVector by lazy {
    vector("VolumeOn") {
      path(fill = SolidColor(Color.White)) {
        moveTo(3f, 9f); lineTo(7f, 9f); lineTo(12f, 4.5f); lineTo(12f, 19.5f); lineTo(7f, 15f); lineTo(3f, 15f); close()
      }
      path(
        fill = null,
        stroke = SolidColor(Color.White),
        strokeLineWidth = 1.9f,
        strokeLineCap = StrokeCap.Round,
      ) {
        moveTo(15.5f, 8.5f); quadTo(18f, 12f, 15.5f, 15.5f)
        moveTo(18.5f, 6f); quadTo(22f, 12f, 18.5f, 18f)
      }
    }
  }

  val VolumeOff: ImageVector by lazy {
    vector("VolumeOff") {
      path(fill = SolidColor(Color.White)) {
        moveTo(3f, 9f); lineTo(7f, 9f); lineTo(12f, 4.5f); lineTo(12f, 19.5f); lineTo(7f, 15f); lineTo(3f, 15f); close()
      }
      path(
        fill = null,
        stroke = SolidColor(Color.White),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
      ) {
        moveTo(16f, 9f); lineTo(21f, 15f)
        moveTo(21f, 9f); lineTo(16f, 15f)
      }
    }
  }

  val Brightness: ImageVector by lazy {
    vector("Brightness") {
      path(
        fill = null,
        stroke = SolidColor(Color.White),
        strokeLineWidth = 1.9f,
        strokeLineCap = StrokeCap.Round,
      ) {
        moveTo(12f, 8f); arcTo(4f, 4f, 0f, true, false, 12f, 16f); arcTo(4f, 4f, 0f, true, false, 12f, 8f)
        moveTo(12f, 2f); lineTo(12f, 4.2f)
        moveTo(12f, 19.8f); lineTo(12f, 22f)
        moveTo(2f, 12f); lineTo(4.2f, 12f)
        moveTo(19.8f, 12f); lineTo(22f, 12f)
        moveTo(4.9f, 4.9f); lineTo(6.5f, 6.5f)
        moveTo(17.5f, 17.5f); lineTo(19.1f, 19.1f)
        moveTo(19.1f, 4.9f); lineTo(17.5f, 6.5f)
        moveTo(6.5f, 17.5f); lineTo(4.9f, 19.1f)
      }
    }
  }

  val Fullscreen: ImageVector by lazy {
    vector("Fullscreen") {
      path(
        fill = null,
        stroke = SolidColor(Color.White),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
      ) {
        moveTo(4f, 9f); lineTo(4f, 4f); lineTo(9f, 4f)
        moveTo(15f, 4f); lineTo(20f, 4f); lineTo(20f, 9f)
        moveTo(20f, 15f); lineTo(20f, 20f); lineTo(15f, 20f)
        moveTo(9f, 20f); lineTo(4f, 20f); lineTo(4f, 15f)
      }
    }
  }

  val FullscreenExit: ImageVector by lazy {
    vector("FullscreenExit") {
      path(
        fill = null,
        stroke = SolidColor(Color.White),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
      ) {
        moveTo(9f, 4f); lineTo(9f, 9f); lineTo(4f, 9f)
        moveTo(15f, 4f); lineTo(15f, 9f); lineTo(20f, 9f)
        moveTo(20f, 15f); lineTo(15f, 15f); lineTo(15f, 20f)
        moveTo(4f, 15f); lineTo(9f, 15f); lineTo(9f, 20f)
      }
    }
  }

  val StarFilled: ImageVector by lazy {
    vector("StarFilled") {
      path(fill = SolidColor(Color.White)) {
        moveTo(12f, 2.8f)
        lineTo(14.9f, 8.7f)
        lineTo(21.4f, 9.6f)
        lineTo(16.7f, 14.2f)
        lineTo(17.8f, 20.6f)
        lineTo(12f, 17.6f)
        lineTo(6.2f, 20.6f)
        lineTo(7.3f, 14.2f)
        lineTo(2.6f, 9.6f)
        lineTo(9.1f, 8.7f)
        close()
      }
    }
  }

  val StarOutline: ImageVector by lazy {
    vector("StarOutline") {
      path(
        fill = null,
        stroke = SolidColor(Color.White),
        strokeLineWidth = 1.8f,
        strokeLineJoin = StrokeJoin.Round,
      ) {
        moveTo(12f, 3.2f)
        lineTo(14.7f, 8.7f)
        lineTo(20.8f, 9.6f)
        lineTo(16.4f, 13.9f)
        lineTo(17.4f, 20f)
        lineTo(12f, 17.1f)
        lineTo(6.6f, 20f)
        lineTo(7.6f, 13.9f)
        lineTo(3.2f, 9.6f)
        lineTo(9.3f, 8.7f)
        close()
      }
    }
  }

  val Plus: ImageVector by lazy {
    vector("Plus") {
      path(
        fill = null,
        stroke = SolidColor(Color.White),
        strokeLineWidth = 2.2f,
        strokeLineCap = StrokeCap.Round,
      ) {
        moveTo(12f, 5f); lineTo(12f, 19f)
        moveTo(5f, 12f); lineTo(19f, 12f)
      }
    }
  }

  val FolderVideo: ImageVector by lazy {
    vector("FolderVideo") {
      path(
        fill = null,
        stroke = SolidColor(Color.White),
        strokeLineWidth = 1.9f,
        strokeLineJoin = StrokeJoin.Round,
      ) {
        moveTo(3f, 6f); lineTo(9f, 6f); lineTo(11f, 8f); lineTo(21f, 8f); lineTo(21f, 19f); lineTo(3f, 19f); close()
      }
      path(fill = SolidColor(Color.White)) {
        moveTo(10f, 11f); lineTo(15.5f, 13.8f); lineTo(10f, 16.5f); close()
      }
    }
  }

  val ListMenu: ImageVector by lazy {
    vector("ListMenu") {
      path(
        fill = null,
        stroke = SolidColor(Color.White),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
      ) {
        moveTo(4f, 7f); lineTo(20f, 7f)
        moveTo(4f, 12f); lineTo(20f, 12f)
        moveTo(4f, 17f); lineTo(14f, 17f)
      }
    }
  }

  val Search: ImageVector by lazy {
    vector("Search") {
      path(
        fill = null,
        stroke = SolidColor(Color.White),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
      ) {
        moveTo(10.5f, 4f); arcTo(6.5f, 6.5f, 0f, true, false, 10.5f, 17f); arcTo(6.5f, 6.5f, 0f, true, false, 10.5f, 4f)
        moveTo(15.5f, 15.5f); lineTo(20.5f, 20.5f)
      }
    }
  }

  val Trash: ImageVector by lazy {
    vector("Trash") {
      path(
        fill = null,
        stroke = SolidColor(Color.White),
        strokeLineWidth = 1.9f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
      ) {
        moveTo(4f, 7f); lineTo(20f, 7f)
        moveTo(9f, 7f); lineTo(9f, 4f); lineTo(15f, 4f); lineTo(15f, 7f)
        moveTo(6.5f, 7f); lineTo(7.5f, 20f); lineTo(16.5f, 20f); lineTo(17.5f, 7f)
      }
    }
  }

  val Aspect: ImageVector by lazy {
    vector("Aspect") {
      path(
        fill = null,
        stroke = SolidColor(Color.White),
        strokeLineWidth = 1.9f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
      ) {
        moveTo(3f, 5f); lineTo(21f, 5f); lineTo(21f, 19f); lineTo(3f, 19f); close()
        moveTo(6.5f, 11f); lineTo(6.5f, 8.5f); lineTo(9f, 8.5f)
        moveTo(17.5f, 13f); lineTo(17.5f, 15.5f); lineTo(15f, 15.5f)
      }
    }
  }

  val Close: ImageVector by lazy {
    vector("Close") {
      path(
        fill = null,
        stroke = SolidColor(Color.White),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
      ) {
        moveTo(6f, 6f); lineTo(18f, 18f)
        moveTo(18f, 6f); lineTo(6f, 18f)
      }
    }
  }

  val Refresh: ImageVector by lazy {
    vector("Refresh") {
      path(
        fill = null,
        stroke = SolidColor(Color.White),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
      ) {
        moveTo(19f, 12f); arcTo(7f, 7f, 0f, true, true, 16.5f, 6.6f)
        moveTo(17f, 4f); lineTo(17f, 7.5f); lineTo(13.5f, 7.5f)
      }
    }
  }
}
