package com.telfazi.smarttv.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.net.Uri
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.telfazi.smarttv.data.AspectMode
import com.telfazi.smarttv.data.ChannelSourceType
import com.telfazi.smarttv.data.TvChannel
import com.telfazi.smarttv.ui.components.AddContentSheet
import com.telfazi.smarttv.ui.components.StandbyOverlay
import com.telfazi.smarttv.ui.components.StaticTransitionOverlay
import com.telfazi.smarttv.ui.components.TestCardSimulator
import com.telfazi.smarttv.ui.components.TvIcons
import com.telfazi.smarttv.ui.theme.TvAmber
import com.telfazi.smarttv.ui.theme.TvBgCard
import com.telfazi.smarttv.ui.theme.TvBgDeep
import com.telfazi.smarttv.ui.theme.TvBgElevated
import com.telfazi.smarttv.ui.theme.TvBgSurface
import com.telfazi.smarttv.ui.theme.TvBorder
import com.telfazi.smarttv.ui.theme.TvCrimson
import com.telfazi.smarttv.ui.theme.TvCyan
import com.telfazi.smarttv.ui.theme.TvCyanSoft
import com.telfazi.smarttv.ui.theme.TvEmerald
import com.telfazi.smarttv.ui.theme.TvTextMuted
import com.telfazi.smarttv.ui.theme.TvTextPrimary
import com.telfazi.smarttv.ui.theme.TvTextSecondary
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
@Composable
fun TelfaziApp(viewModel: TvViewModel) {
  val state by viewModel.state.collectAsState()
  val context = LocalContext.current
  val activity = remember(context) { context.findActivity() }
  val configuration = LocalConfiguration.current
  val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
  val lifecycleOwner = LocalLifecycleOwner.current
  val snackbarHostState = remember { SnackbarHostState() }

  // ExoPlayer instance scoped to composition (preserved across rotation via configChanges)
  val exoPlayer = remember(context) {
    ExoPlayer.Builder(context).build().apply {
      playWhenReady = true
    }
  }

  var isBuffering by remember { mutableStateOf(false) }
  var isPlaying by remember { mutableStateOf(false) }
  var playerError by remember { mutableStateOf<String?>(null) }
  var positionMs by remember { mutableLongStateOf(0L) }
  var durationMs by remember { mutableLongStateOf(0L) }
  var showControlsOverlay by remember { mutableStateOf(true) }
  var retryToken by remember { mutableStateOf(0) }

  // Track player state
  DisposableEffect(exoPlayer) {
    val listener = object : Player.Listener {
      override fun onPlaybackStateChanged(playbackState: Int) {
        isBuffering = playbackState == Player.STATE_BUFFERING
        if (playbackState == Player.STATE_READY) {
          playerError = null
        }
      }

      override fun onIsPlayingChanged(playing: Boolean) {
        isPlaying = playing
      }

      override fun onPlayerError(error: PlaybackException) {
        isBuffering = false
        playerError = when (error.errorCode) {
          PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
          PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT,
          -> "تعذّر الاتصال بالبث. تحقق من الإنترنت أو جرّب قناة أخرى."
          PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS -> "رابط البث غير متاح حالياً."
          else -> "تعذّر تشغيل هذا المصدر (${error.errorCodeName})."
        }
      }
    }
    exoPlayer.addListener(listener)
    onDispose {
      exoPlayer.removeListener(listener)
      exoPlayer.release()
    }
  }

  // Pause when backgrounded, resume if powered on when returning
  DisposableEffect(lifecycleOwner, exoPlayer) {
    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> exoPlayer.pause()
        Lifecycle.Event.ON_RESUME -> {
          val ch = viewModel.state.value.activeChannel
          if (viewModel.state.value.isPoweredOn && ch != null && ch.sourceType != ChannelSourceType.TEST_CARD) {
            exoPlayer.play()
          }
        }
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  // Load media item when active channel or power state changes
  val activeChannel = state.activeChannel
  LaunchedEffect(activeChannel?.id, activeChannel?.url, state.isPoweredOn, retryToken) {
    playerError = null
    if (!state.isPoweredOn || activeChannel == null || activeChannel.sourceType == ChannelSourceType.TEST_CARD) {
      exoPlayer.stop()
      exoPlayer.clearMediaItems()
      isBuffering = false
      durationMs = 0L
      positionMs = 0L
      return@LaunchedEffect
    }

    isBuffering = true
    val mediaItem = MediaItem.fromUri(Uri.parse(activeChannel.url))
    exoPlayer.setMediaItem(mediaItem)
    exoPlayer.prepare()
    exoPlayer.playWhenReady = true
  }

  // Apply volume & mute
  LaunchedEffect(state.volume, state.isMuted) {
    exoPlayer.volume = if (state.isMuted) 0f else state.volume
  }

  // Apply window brightness & keep-screen-on
  LaunchedEffect(state.brightness, state.isPoweredOn, activity) {
    activity?.window?.let { window ->
      val params = window.attributes
      params.screenBrightness = state.brightness.coerceIn(0.15f, 1f)
      window.attributes = params
      if (state.isPoweredOn) {
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
      } else {
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
      }
    }
  }

  // Toggle immersive system bars in landscape
  LaunchedEffect(isLandscape, activity) {
    activity?.window?.let { window ->
      val controller = WindowCompat.getInsetsController(window, window.decorView)
      controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
      if (isLandscape) {
        controller.hide(WindowInsetsCompat.Type.systemBars())
      } else {
        controller.show(WindowInsetsCompat.Type.systemBars())
      }
    }
  }

  // Auto-hide HUD overlay in landscape after inactivity
  LaunchedEffect(showControlsOverlay, isLandscape, state.showChannelDrawer) {
    if (isLandscape && showControlsOverlay && !state.showChannelDrawer) {
      delay(4500L)
      showControlsOverlay = false
    }
  }

  // Poll VOD/local playback position
  LaunchedEffect(exoPlayer, activeChannel?.id, isPlaying) {
    while (true) {
      val dur = exoPlayer.duration
      durationMs = if (dur > 0L && dur != C.TIME_UNSET) dur else 0L
      positionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
      delay(500L)
    }
  }

  // Show status snackbars
  LaunchedEffect(state.statusMessage) {
    val msg = state.statusMessage ?: return@LaunchedEffect
    snackbarHostState.showSnackbar(msg)
    viewModel.clearStatusMessage()
  }

  // Document pickers
  val m3uFilePicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri ->
    if (uri != null) viewModel.importPlaylistFromUri(uri)
  }

  val localVideoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri ->
    if (uri != null) viewModel.addLocalVideo(uri)
  }

  val openM3uPicker = {
    m3uFilePicker.launch(arrayOf("audio/x-mpegurl", "application/vnd.apple.mpegurl", "text/plain", "*/*"))
  }

  val openVideoPicker = {
    localVideoPicker.launch(arrayOf("video/*"))
  }

  val toggleFullscreen = {
    activity?.requestedOrientation = if (isLandscape) {
      ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    } else {
      ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
    }
  }

  val seekTo: (Long) -> Unit = { target ->
    exoPlayer.seekTo(target.coerceAtLeast(0L))
    positionMs = target.coerceAtLeast(0L)
  }

  val togglePlayPause: () -> Unit = {
    if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
  }

  val retryPlayback: () -> Unit = {
    playerError = null
    retryToken++
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(TvBgDeep),
  ) {
    if (isLandscape) {
      LandscapeTvScreen(
        state = state,
        exoPlayer = exoPlayer,
        isBuffering = isBuffering,
        isPlaying = isPlaying,
        playerError = playerError,
        positionMs = positionMs,
        durationMs = durationMs,
        showOverlay = showControlsOverlay,
        onToggleOverlay = { showControlsOverlay = !showControlsOverlay },
        onToggleFullscreen = { toggleFullscreen() },
        onTogglePower = viewModel::togglePower,
        onToggleMute = viewModel::toggleMute,
        onVolumeChange = viewModel::setVolume,
        onBrightnessChange = viewModel::setBrightness,
        onCycleAspect = viewModel::cycleAspectMode,
        onPrevChannel = viewModel::previousChannel,
        onNextChannel = viewModel::nextChannel,
        onSelectChannel = viewModel::selectChannel,
        onToggleFavorite = viewModel::toggleFavorite,
        onTogglePlayPause = togglePlayPause,
        onSeek = seekTo,
        onRetry = retryPlayback,
        onToggleDrawer = { viewModel.setChannelDrawerOpen(!state.showChannelDrawer) },
        onOpenAdd = viewModel::openAddSheet,
      )
    } else {
      Scaffold(
        containerColor = TvBgDeep,
        snackbarHost = { SnackbarHost(snackbarHostState) },
      ) { innerPadding ->
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .statusBarsPadding()
            .navigationBarsPadding(),
        ) {
          PortraitHeader(
            channelCount = state.channels.size,
            onOpenAdd = viewModel::openAddSheet,
            onPickVideo = openVideoPicker,
          )

          // Smart TV Bezel Viewport (16:9)
          TvViewport(
            activeChannel = activeChannel,
            isPoweredOn = state.isPoweredOn,
            aspectMode = state.aspectMode,
            zapToken = state.channelZapToken,
            exoPlayer = exoPlayer,
            isBuffering = isBuffering,
            playerError = playerError,
            onTogglePower = viewModel::togglePower,
            onRetry = retryPlayback,
            onNextChannel = viewModel::nextChannel,
            onToggleFullscreen = { toggleFullscreen() },
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp)
              .aspectRatio(16f / 9f),
          )

          // Optional seek bar for local/VOD streams
          if (state.isPoweredOn && activeChannel != null && activeChannel.sourceType != ChannelSourceType.TEST_CARD && durationMs > 0L) {
            PlaybackSeekBar(
              positionMs = positionMs,
              durationMs = durationMs,
              isPlaying = isPlaying,
              onTogglePlayPause = togglePlayPause,
              onSeek = seekTo,
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 4.dp),
            )
          }

          // Smart Remote Control Panel
          RemoteControlPanel(
            activeChannel = activeChannel,
            isPoweredOn = state.isPoweredOn,
            isMuted = state.isMuted,
            volume = state.volume,
            brightness = state.brightness,
            aspectMode = state.aspectMode,
            onPrevChannel = viewModel::previousChannel,
            onNextChannel = viewModel::nextChannel,
            onTogglePower = viewModel::togglePower,
            onToggleMute = viewModel::toggleMute,
            onVolumeChange = viewModel::setVolume,
            onBrightnessChange = viewModel::setBrightness,
            onCycleAspect = viewModel::cycleAspectMode,
            onToggleFullscreen = { toggleFullscreen() },
            onToggleFavorite = {
              activeChannel?.let { viewModel.toggleFavorite(it.id) }
            },
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 8.dp),
          )

          // Search + Categories + Channel List
          ChannelBrowserSection(
            state = state,
            onSearchChange = viewModel::setSearchQuery,
            onCategorySelect = viewModel::setCategory,
            onSelectChannel = viewModel::selectChannel,
            onToggleFavorite = viewModel::toggleFavorite,
            onDeleteChannel = viewModel::deleteChannel,
            onOpenAdd = viewModel::openAddSheet,
            modifier = Modifier
              .fillMaxWidth()
              .weight(1f),
          )
        }
      }
    }

    if (state.showAddSheet) {
      AddContentSheet(
        isImporting = state.isImporting,
        errorMessage = state.errorMessage,
        onDismiss = viewModel::closeAddSheet,
        onPickM3uFile = openM3uPicker,
        onImportM3uUrl = viewModel::importPlaylistFromUrl,
        onAddManualChannel = { name, url, group ->
          viewModel.addManualChannel(name, url, group)
        },
        onPickLocalVideo = openVideoPicker,
        onClearError = viewModel::clearErrorMessage,
      )
    }
  }
}

@Composable
private fun PortraitHeader(
  channelCount: Int,
  onOpenAdd: () -> Unit,
  onPickVideo: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier = Modifier
          .size(38.dp)
          .clip(RoundedCornerShape(11.dp))
          .background(TvCyanSoft)
          .border(1.dp, TvCyan.copy(alpha = 0.55f), RoundedCornerShape(11.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = TvIcons.Tv,
          contentDescription = null,
          tint = TvCyan,
          modifier = Modifier.size(21.dp),
        )
      }
      Spacer(Modifier.width(10.dp))
      Column {
        Text(
          text = "تلفازي الذكي",
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          color = TvTextPrimary,
        )
        Text(
          text = "$channelCount قنوات جاهزة",
          fontSize = 12.sp,
          color = TvTextSecondary,
        )
      }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Surface(
        onClick = onPickVideo,
        color = TvBgCard,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.border(1.dp, TvBorder, RoundedCornerShape(10.dp)),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = TvIcons.FolderVideo,
            contentDescription = "فيديو محلي",
            tint = TvAmber,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(5.dp))
          Text(text = "محلي", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TvTextPrimary)
        }
      }

      Surface(
        onClick = onOpenAdd,
        color = TvCyan,
        shape = RoundedCornerShape(10.dp),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = TvIcons.Plus,
            contentDescription = "إضافة M3U",
            tint = TvBgDeep,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(4.dp))
          Text(text = "إضافة", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TvBgDeep)
        }
      }
    }
  }
}

@OptIn(UnstableApi::class)
@Composable
private fun TvViewport(
  activeChannel: TvChannel?,
  isPoweredOn: Boolean,
  aspectMode: AspectMode,
  zapToken: Int,
  exoPlayer: ExoPlayer,
  isBuffering: Boolean,
  playerError: String?,
  onTogglePower: () -> Unit,
  onRetry: () -> Unit,
  onNextChannel: () -> Unit,
  onToggleFullscreen: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(16.dp))
      .background(Color.Black)
      .border(1.5.dp, TvBorder, RoundedCornerShape(16.dp)),
  ) {
    if (!isPoweredOn) {
      StandbyOverlay(
        onPowerOn = onTogglePower,
        modifier = Modifier.fillMaxSize(),
      )
    } else if (activeChannel == null || activeChannel.sourceType == ChannelSourceType.TEST_CARD) {
      TestCardSimulator(
        channelNumber = activeChannel?.number ?: 1,
        channelName = activeChannel?.name ?: "شاشة اختبار تلفازي",
        modifier = Modifier.fillMaxSize(),
      )
    } else {
      val resizeMode = when (aspectMode) {
        AspectMode.FIT -> AspectRatioFrameLayout.RESIZE_MODE_FIT
        AspectMode.FILL -> AspectRatioFrameLayout.RESIZE_MODE_FILL
        AspectMode.ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
      }

      AndroidView(
        factory = { ctx ->
          PlayerView(ctx).apply {
            useController = false
            layoutParams = FrameLayout.LayoutParams(
              ViewGroup.LayoutParams.MATCH_PARENT,
              ViewGroup.LayoutParams.MATCH_PARENT,
            )
            player = exoPlayer
            this.resizeMode = resizeMode
          }
        },
        update = { view ->
          view.player = exoPlayer
          view.resizeMode = resizeMode
        },
        modifier = Modifier.fillMaxSize(),
      )

      if (isBuffering && playerError == null) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(Color(0x66000000)),
          contentAlignment = Alignment.Center,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = TvCyan, strokeWidth = 3.dp, modifier = Modifier.size(34.dp))
            Spacer(Modifier.height(8.dp))
            Text(text = "جارٍ تشغيل البث...", color = TvTextPrimary, fontSize = 13.sp)
          }
        }
      }

      if (playerError != null) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE0070B12))
            .padding(16.dp),
          contentAlignment = Alignment.Center,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = playerError,
              color = TvTextPrimary,
              fontSize = 13.sp,
              fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(containerColor = TvCyan, contentColor = TvBgDeep),
                shape = RoundedCornerShape(10.dp),
              ) {
                Icon(TvIcons.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text("إعادة المحاولة", fontSize = 12.sp, fontWeight = FontWeight.Bold)
              }
              Surface(
                onClick = onNextChannel,
                color = TvBgElevated,
                shape = RoundedCornerShape(10.dp),
              ) {
                Text(
                  text = "القناة التالية",
                  color = TvTextPrimary,
                  fontSize = 12.sp,
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                )
              }
            }
          }
        }
      }
    }

    // Channel zap CRT flicker overlay
    StaticTransitionOverlay(
      zapToken = zapToken,
      modifier = Modifier.fillMaxSize(),
    )

    // Subtle top info pill & fullscreen shortcut
    if (isPoweredOn && activeChannel != null) {
      Row(
        modifier = Modifier
          .align(Alignment.TopStart)
          .padding(10.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(Color(0xB8070B12))
          .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .size(7.dp)
            .clip(CircleShape)
            .background(
              when (activeChannel.sourceType) {
                ChannelSourceType.TEST_CARD -> TvAmber
                ChannelSourceType.LOCAL_VIDEO -> TvEmerald
                else -> TvCrimson
              },
            ),
        )
        Spacer(Modifier.width(6.dp))
        Text(
          text = "CH ${activeChannel.number.toString().padStart(2, '0')} • ${activeChannel.sourceType.labelAr}",
          color = TvTextPrimary,
          fontSize = 11.sp,
          fontWeight = FontWeight.SemiBold,
        )
      }

      Box(
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .padding(8.dp)
          .size(34.dp)
          .clip(CircleShape)
          .background(Color(0xB8070B12))
          .clickable(onClick = onToggleFullscreen),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = TvIcons.Fullscreen,
          contentDescription = "ملء الشاشة",
          tint = TvTextPrimary,
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}

@Composable
private fun PlaybackSeekBar(
  positionMs: Long,
  durationMs: Long,
  isPlaying: Boolean,
  onTogglePlayPause: () -> Unit,
  onSeek: (Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(12.dp))
      .background(TvBgSurface)
      .border(1.dp, TvBorder, RoundedCornerShape(12.dp))
      .padding(horizontal = 10.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    IconButton(onClick = onTogglePlayPause, modifier = Modifier.size(34.dp)) {
      Icon(
        imageVector = if (isPlaying) TvIcons.Pause else TvIcons.Play,
        contentDescription = if (isPlaying) "إيقاف مؤقت" else "تشغيل",
        tint = TvCyan,
        modifier = Modifier.size(20.dp),
      )
    }
    Text(text = formatTime(positionMs), color = TvTextSecondary, fontSize = 11.sp)
    Slider(
      value = (positionMs.toFloat() / durationMs.coerceAtLeast(1L)).coerceIn(0f, 1f),
      onValueChange = { fraction -> onSeek((fraction * durationMs).toLong()) },
      colors = SliderDefaults.colors(
        thumbColor = TvCyan,
        activeTrackColor = TvCyan,
        inactiveTrackColor = TvBorder,
      ),
      modifier = Modifier
        .weight(1f)
        .padding(horizontal = 8.dp),
    )
    Text(text = formatTime(durationMs), color = TvTextSecondary, fontSize = 11.sp)
  }
}

@Composable
private fun RemoteControlPanel(
  activeChannel: TvChannel?,
  isPoweredOn: Boolean,
  isMuted: Boolean,
  volume: Float,
  brightness: Float,
  aspectMode: AspectMode,
  onPrevChannel: () -> Unit,
  onNextChannel: () -> Unit,
  onTogglePower: () -> Unit,
  onToggleMute: () -> Unit,
  onVolumeChange: (Float) -> Unit,
  onBrightnessChange: (Float) -> Unit,
  onCycleAspect: () -> Unit,
  onToggleFullscreen: () -> Unit,
  onToggleFavorite: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(16.dp))
      .background(TvBgSurface)
      .border(1.dp, TvBorder, RoundedCornerShape(16.dp))
      .padding(12.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // Active channel name + remote quick buttons
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = activeChannel?.name ?: "اختر قناة",
          fontSize = 15.sp,
          fontWeight = FontWeight.Bold,
          color = TvTextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = activeChannel?.description?.ifBlank { activeChannel.group } ?: "جاهز للتشغيل",
          fontSize = 12.sp,
          color = TvTextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Spacer(Modifier.width(8.dp))

      Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        RemoteButton(
          icon = if (activeChannel?.isFavorite == true) TvIcons.StarFilled else TvIcons.StarOutline,
          tint = if (activeChannel?.isFavorite == true) TvAmber else TvTextSecondary,
          contentDescription = "مفضلة",
          onClick = onToggleFavorite,
        )
        RemoteButton(
          icon = TvIcons.SkipPrev,
          tint = TvTextPrimary,
          contentDescription = "القناة السابقة",
          onClick = onPrevChannel,
        )
        RemoteButton(
          icon = TvIcons.SkipNext,
          tint = TvTextPrimary,
          contentDescription = "القناة التالية",
          onClick = onNextChannel,
        )
        RemoteButton(
          icon = TvIcons.Power,
          tint = if (isPoweredOn) TvEmerald else TvCrimson,
          contentDescription = "تشغيل/إيقاف الشاشة",
          onClick = onTogglePower,
        )
      }
    }

    // Volume & Brightness compact sliders + aspect & fullscreen pills
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      // Volume
      Row(
        modifier = Modifier.weight(1f),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = if (isMuted || volume == 0f) TvIcons.VolumeOff else TvIcons.VolumeOn,
          contentDescription = "كتم الصوت",
          tint = if (isMuted) TvCrimson else TvCyan,
          modifier = Modifier
            .size(20.dp)
            .clickable(onClick = onToggleMute),
        )
        Slider(
          value = if (isMuted) 0f else volume,
          onValueChange = onVolumeChange,
          colors = SliderDefaults.colors(
            thumbColor = TvCyan,
            activeTrackColor = TvCyan,
            inactiveTrackColor = TvBorder,
          ),
          modifier = Modifier
            .weight(1f)
            .height(26.dp)
            .padding(horizontal = 4.dp),
        )
      }

      // Brightness
      Row(
        modifier = Modifier.weight(1f),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = TvIcons.Brightness,
          contentDescription = "السطوع",
          tint = TvAmber,
          modifier = Modifier.size(18.dp),
        )
        Slider(
          value = brightness,
          onValueChange = onBrightnessChange,
          valueRange = 0.15f..1f,
          colors = SliderDefaults.colors(
            thumbColor = TvAmber,
            activeTrackColor = TvAmber,
            inactiveTrackColor = TvBorder,
          ),
          modifier = Modifier
            .weight(1f)
            .height(26.dp)
            .padding(horizontal = 4.dp),
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      SmallActionPill(
        icon = TvIcons.Aspect,
        label = "العرض: ${aspectMode.labelAr}",
        onClick = onCycleAspect,
        modifier = Modifier.weight(1f),
      )
      SmallActionPill(
        icon = TvIcons.Fullscreen,
        label = "وضع أفقي كامل",
        highlight = true,
        onClick = onToggleFullscreen,
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun RemoteButton(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  tint: Color,
  contentDescription: String,
  onClick: () -> Unit,
) {
  Box(
    modifier = Modifier
      .size(38.dp)
      .clip(CircleShape)
      .background(TvBgCard)
      .border(1.dp, TvBorder, CircleShape)
      .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Icon(imageVector = icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(19.dp))
  }
}

@Composable
private fun SmallActionPill(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  onClick: () -> Unit,
  highlight: Boolean = false,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(10.dp))
      .background(if (highlight) TvCyanSoft else TvBgCard)
      .border(1.dp, if (highlight) TvCyan.copy(alpha = 0.55f) else TvBorder, RoundedCornerShape(10.dp))
      .clickable(onClick = onClick)
      .padding(horizontal = 10.dp, vertical = 9.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = if (highlight) TvCyan else TvTextSecondary,
      modifier = Modifier.size(16.dp),
    )
    Spacer(Modifier.width(6.dp))
    Text(
      text = label,
      color = TvTextPrimary,
      fontSize = 12.sp,
      fontWeight = FontWeight.SemiBold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun ChannelBrowserSection(
  state: TvUiState,
  onSearchChange: (String) -> Unit,
  onCategorySelect: (String) -> Unit,
  onSelectChannel: (String) -> Unit,
  onToggleFavorite: (String) -> Unit,
  onDeleteChannel: (String) -> Unit,
  onOpenAdd: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier) {
    // Search bar
    OutlinedTextField(
      value = state.searchQuery,
      onValueChange = onSearchChange,
      placeholder = { Text("ابحث باسم القناة أو رقمها...", color = TvTextMuted, fontSize = 13.sp) },
      leadingIcon = {
        Icon(imageVector = TvIcons.Search, contentDescription = null, tint = TvTextSecondary, modifier = Modifier.size(19.dp))
      },
      trailingIcon = {
        if (state.searchQuery.isNotEmpty()) {
          IconButton(onClick = { onSearchChange("") }) {
            Icon(imageVector = TvIcons.Close, contentDescription = "مسح", tint = TvTextSecondary, modifier = Modifier.size(17.dp))
          }
        }
      },
      singleLine = true,
      shape = RoundedCornerShape(12.dp),
      colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = TvCyan,
        unfocusedBorderColor = TvBorder,
        focusedTextColor = TvTextPrimary,
        unfocusedTextColor = TvTextPrimary,
        cursorColor = TvCyan,
        focusedContainerColor = TvBgSurface,
        unfocusedContainerColor = TvBgSurface,
      ),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp),
    )

    // Category chips
    LazyRow(
      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items(state.categories, key = { it }) { cat ->
        val selected = state.selectedCategory == cat
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) TvCyan else TvBgCard)
            .border(1.dp, if (selected) TvCyan else TvBorder, RoundedCornerShape(20.dp))
            .clickable { onCategorySelect(cat) }
            .padding(horizontal = 14.dp, vertical = 7.dp),
        ) {
          Text(
            text = cat,
            color = if (selected) TvBgDeep else TvTextSecondary,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
          )
        }
      }
    }

    val filtered = state.filteredChannels
    if (filtered.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(24.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Icon(TvIcons.Tv, contentDescription = null, tint = TvTextMuted, modifier = Modifier.size(40.dp))
          Spacer(Modifier.height(10.dp))
          Text("لا توجد قنوات مطابقة", color = TvTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
          Spacer(Modifier.height(4.dp))
          Text("يمكنك إضافة قائمة M3U أو اختيار فيديو من جهازك", color = TvTextSecondary, fontSize = 12.sp)
          Spacer(Modifier.height(12.dp))
          Button(
            onClick = onOpenAdd,
            colors = ButtonDefaults.buttonColors(containerColor = TvCyan, contentColor = TvBgDeep),
            shape = RoundedCornerShape(10.dp),
          ) {
            Text("إضافة قنوات", fontWeight = FontWeight.Bold)
          }
        }
      }
    } else {
      LazyColumn(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize(),
      ) {
        items(filtered, key = { it.id }) { channel ->
          ChannelRowCard(
            channel = channel,
            isActive = state.activeChannel?.id == channel.id,
            onSelect = { onSelectChannel(channel.id) },
            onToggleFavorite = { onToggleFavorite(channel.id) },
            onDelete = if (!channel.isBuiltIn) ({ onDeleteChannel(channel.id) }) else null,
          )
        }
        item { Spacer(Modifier.height(12.dp)) }
      }
    }
  }
}

@Composable
private fun ChannelRowCard(
  channel: TvChannel,
  isActive: Boolean,
  onSelect: () -> Unit,
  onToggleFavorite: () -> Unit,
  onDelete: (() -> Unit)?,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .background(if (isActive) TvBgElevated else TvBgSurface)
      .border(
        width = if (isActive) 1.5.dp else 1.dp,
        color = if (isActive) TvCyan else TvBorder,
        shape = RoundedCornerShape(14.dp),
      )
      .clickable(onClick = onSelect)
      .padding(horizontal = 12.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    // Channel number badge
    Box(
      modifier = Modifier
        .size(44.dp)
        .clip(RoundedCornerShape(11.dp))
        .background(if (isActive) TvCyan else TvBgCard),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = channel.number.toString().padStart(2, '0'),
        color = if (isActive) TvBgDeep else TvCyan,
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
      )
    }

    Spacer(Modifier.width(12.dp))

    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = channel.name,
        color = TvTextPrimary,
        fontSize = 14.sp,
        fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(Modifier.height(3.dp))
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(text = channel.group, color = TvTextSecondary, fontSize = 12.sp)
        Text(text = "•", color = TvTextMuted, fontSize = 12.sp)
        Text(
          text = channel.sourceType.labelAr,
          color = when (channel.sourceType) {
            ChannelSourceType.TEST_CARD -> TvAmber
            ChannelSourceType.LOCAL_VIDEO -> TvEmerald
            else -> TvCyan
          },
          fontSize = 11.sp,
          fontWeight = FontWeight.Medium,
        )
      }
    }

    IconButton(onClick = onToggleFavorite, modifier = Modifier.size(36.dp)) {
      Icon(
        imageVector = if (channel.isFavorite) TvIcons.StarFilled else TvIcons.StarOutline,
        contentDescription = "تفضيل",
        tint = if (channel.isFavorite) TvAmber else TvTextMuted,
        modifier = Modifier.size(19.dp),
      )
    }

    if (onDelete != null) {
      IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
        Icon(
          imageVector = TvIcons.Trash,
          contentDescription = "حذف",
          tint = TvTextMuted,
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}

@OptIn(UnstableApi::class)
@Composable
private fun LandscapeTvScreen(
  state: TvUiState,
  exoPlayer: ExoPlayer,
  isBuffering: Boolean,
  isPlaying: Boolean,
  playerError: String?,
  positionMs: Long,
  durationMs: Long,
  showOverlay: Boolean,
  onToggleOverlay: () -> Unit,
  onToggleFullscreen: () -> Unit,
  onTogglePower: () -> Unit,
  onToggleMute: () -> Unit,
  onVolumeChange: (Float) -> Unit,
  onBrightnessChange: (Float) -> Unit,
  onCycleAspect: () -> Unit,
  onPrevChannel: () -> Unit,
  onNextChannel: () -> Unit,
  onSelectChannel: (String) -> Unit,
  onToggleFavorite: (String) -> Unit,
  onTogglePlayPause: () -> Unit,
  onSeek: (Long) -> Unit,
  onRetry: () -> Unit,
  onToggleDrawer: () -> Unit,
  onOpenAdd: () -> Unit,
) {
  val activeChannel = state.activeChannel
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.Black)
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = onToggleOverlay,
      ),
  ) {
    if (!state.isPoweredOn) {
      StandbyOverlay(onPowerOn = onTogglePower, modifier = Modifier.fillMaxSize())
    } else if (activeChannel == null || activeChannel.sourceType == ChannelSourceType.TEST_CARD) {
      TestCardSimulator(
        channelNumber = activeChannel?.number ?: 1,
        channelName = activeChannel?.name ?: "شاشة اختبار تلفازي",
        modifier = Modifier.fillMaxSize(),
      )
    } else {
      val resizeMode = when (state.aspectMode) {
        AspectMode.FIT -> AspectRatioFrameLayout.RESIZE_MODE_FIT
        AspectMode.FILL -> AspectRatioFrameLayout.RESIZE_MODE_FILL
        AspectMode.ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
      }
      AndroidView(
        factory = { ctx ->
          PlayerView(ctx).apply {
            useController = false
            layoutParams = FrameLayout.LayoutParams(
              ViewGroup.LayoutParams.MATCH_PARENT,
              ViewGroup.LayoutParams.MATCH_PARENT,
            )
            player = exoPlayer
            this.resizeMode = resizeMode
          }
        },
        update = { view ->
          view.player = exoPlayer
          view.resizeMode = resizeMode
        },
        modifier = Modifier.fillMaxSize(),
      )
    }

    if (state.isPoweredOn && isBuffering && playerError == null) {
      CircularProgressIndicator(
        color = TvCyan,
        modifier = Modifier
          .align(Alignment.Center)
          .size(44.dp),
      )
    }

    if (state.isPoweredOn && playerError != null) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Color(0xD9070B12)),
        contentAlignment = Alignment.Center,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(playerError, color = TvTextPrimary, fontSize = 15.sp)
          Spacer(Modifier.height(14.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
              onClick = onRetry,
              colors = ButtonDefaults.buttonColors(containerColor = TvCyan, contentColor = TvBgDeep),
            ) { Text("إعادة المحاولة", fontWeight = FontWeight.Bold) }
            Button(
              onClick = onNextChannel,
              colors = ButtonDefaults.buttonColors(containerColor = TvBgElevated, contentColor = TvTextPrimary),
            ) { Text("القناة التالية") }
          }
        }
      }
    }

    StaticTransitionOverlay(
      zapToken = state.channelZapToken,
      modifier = Modifier.fillMaxSize(),
    )

    // Translucent Fullscreen OSD Overlay
    AnimatedVisibility(
      visible = showOverlay && state.isPoweredOn,
      enter = fadeIn(),
      exit = fadeOut(),
      modifier = Modifier.fillMaxSize(),
    ) {
      Box(modifier = Modifier.fillMaxSize()) {
        // Top gradient bar
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.TopCenter)
            .background(
              Brush.verticalGradient(listOf(Color(0xCC05080F), Color.Transparent)),
            )
            .padding(horizontal = 20.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(TvCyan)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
              Text(
                text = "CH ${(activeChannel?.number ?: 1).toString().padStart(2, '0')}",
                color = TvBgDeep,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
              )
            }
            Spacer(Modifier.width(10.dp))
            Column {
              Text(
                text = activeChannel?.name ?: "تلفازي",
                color = TvTextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "${activeChannel?.group ?: ""} • ${activeChannel?.sourceType?.labelAr ?: ""}",
                color = TvTextSecondary,
                fontSize = 12.sp,
              )
            }
          }

          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (activeChannel != null) {
              RemoteButton(
                icon = if (activeChannel.isFavorite) TvIcons.StarFilled else TvIcons.StarOutline,
                tint = if (activeChannel.isFavorite) TvAmber else TvTextPrimary,
                contentDescription = "مفضلة",
                onClick = { onToggleFavorite(activeChannel.id) },
              )
            }
            RemoteButton(
              icon = TvIcons.ListMenu,
              tint = TvCyan,
              contentDescription = "قائمة القنوات",
              onClick = onToggleDrawer,
            )
            RemoteButton(
              icon = TvIcons.FullscreenExit,
              tint = TvTextPrimary,
              contentDescription = "الخروج من الوضع الأفقي",
              onClick = onToggleFullscreen,
            )
          }
        }

        // Bottom control bar
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.BottomCenter)
            .background(
              Brush.verticalGradient(listOf(Color.Transparent, Color(0xD905080F))),
            )
            .padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
          if (activeChannel != null && activeChannel.sourceType != ChannelSourceType.TEST_CARD && durationMs > 0L) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
              Text(formatTime(positionMs), color = TvTextSecondary, fontSize = 11.sp)
              Slider(
                value = (positionMs.toFloat() / durationMs.coerceAtLeast(1L)).coerceIn(0f, 1f),
                onValueChange = { onSeek((it * durationMs).toLong()) },
                colors = SliderDefaults.colors(thumbColor = TvCyan, activeTrackColor = TvCyan, inactiveTrackColor = TvBorder),
                modifier = Modifier
                  .weight(1f)
                  .padding(horizontal = 10.dp),
              )
              Text(formatTime(durationMs), color = TvTextSecondary, fontSize = 11.sp)
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
              RemoteButton(TvIcons.SkipPrev, TvTextPrimary, "السابقة", onPrevChannel)
              if (activeChannel?.sourceType != ChannelSourceType.TEST_CARD) {
                RemoteButton(
                  icon = if (isPlaying) TvIcons.Pause else TvIcons.Play,
                  tint = TvCyan,
                  contentDescription = "تشغيل/إيقاف",
                  onClick = onTogglePlayPause,
                )
              }
              RemoteButton(TvIcons.SkipNext, TvTextPrimary, "التالية", onNextChannel)
              RemoteButton(TvIcons.Aspect, TvTextPrimary, "أبعاد العرض", onCycleAspect)
            }

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.width(280.dp),
            ) {
              Icon(
                imageVector = if (state.isMuted) TvIcons.VolumeOff else TvIcons.VolumeOn,
                contentDescription = "صوت",
                tint = if (state.isMuted) TvCrimson else TvCyan,
                modifier = Modifier
                  .size(20.dp)
                  .clickable(onClick = onToggleMute),
              )
              Slider(
                value = if (state.isMuted) 0f else state.volume,
                onValueChange = onVolumeChange,
                colors = SliderDefaults.colors(thumbColor = TvCyan, activeTrackColor = TvCyan, inactiveTrackColor = TvBorder),
                modifier = Modifier.weight(1f),
              )
              Icon(TvIcons.Brightness, contentDescription = "سطوع", tint = TvAmber, modifier = Modifier.size(18.dp))
              Slider(
                value = state.brightness,
                onValueChange = onBrightnessChange,
                valueRange = 0.15f..1f,
                colors = SliderDefaults.colors(thumbColor = TvAmber, activeTrackColor = TvAmber, inactiveTrackColor = TvBorder),
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }
    }

    // Slide-in side Channel Drawer in fullscreen landscape
    AnimatedVisibility(
      visible = state.showChannelDrawer,
      enter = slideInHorizontally(initialOffsetX = { it }),
      exit = slideOutHorizontally(targetOffsetX = { it }),
      modifier = Modifier
        .align(Alignment.CenterStart)
        .fillMaxHeight()
        .width(290.dp),
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .background(Color(0xEB0B1220))
          .border(1.dp, TvBorder)
          .padding(14.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("قائمة القنوات", color = TvTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
          Row {
            IconButton(onClick = onOpenAdd, modifier = Modifier.size(34.dp)) {
              Icon(TvIcons.Plus, contentDescription = "إضافة", tint = TvCyan, modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = onToggleDrawer, modifier = Modifier.size(34.dp)) {
              Icon(TvIcons.Close, contentDescription = "إغلاق", tint = TvTextSecondary, modifier = Modifier.size(18.dp))
            }
          }
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          items(state.channels, key = { it.id }) { ch ->
            ChannelRowCard(
              channel = ch,
              isActive = ch.id == activeChannel?.id,
              onSelect = { onSelectChannel(ch.id) },
              onToggleFavorite = { onToggleFavorite(ch.id) },
              onDelete = null,
            )
          }
        }
      }
    }
  }
}

private fun formatTime(ms: Long): String {
  val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
  val hours = totalSeconds / 3600L
  val minutes = (totalSeconds % 3600L) / 60L
  val seconds = totalSeconds % 60L
  return if (hours > 0L) {
    String.format("%d:%02d:%02d", hours, minutes, seconds)
  } else {
    String.format("%02d:%02d", minutes, seconds)
  }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
  is Activity -> this
  is ContextWrapper -> baseContext.findActivity()
  else -> null
}
