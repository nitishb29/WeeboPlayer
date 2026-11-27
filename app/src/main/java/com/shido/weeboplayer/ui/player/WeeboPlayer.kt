package com.shido.weeboplayer.ui.player

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.graphics.Typeface
import android.media.AudioManager
import android.net.Uri
import android.provider.Settings
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.View
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.BrightnessLow
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.FitScreen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SettingsOverscan
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.text.Cue
import androidx.media3.common.text.CueGroup
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.shido.weeboplayer.R
import com.shido.weeboplayer.ui.datamodel.MediaDetailModel
import com.shido.weeboplayer.ui.util.formatDuration
import com.shido.weeboplayer.ui.viewmodel.WeeboViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

data class MediaTrackInfo(
    val group: Tracks.Group,
    val trackIndex: Int,
    val label: String,
    val isSelected: Boolean
)

private enum class GestureType {
    BRIGHTNESS,
    VOLUME
}

private enum class SubtitleSizeOption(val label: String, val fontSize: TextUnit, val lineHeight: TextUnit) {
    SMALL("Small", 13.sp, 18.sp),
    NORMAL("Normal", 16.sp, 22.sp),
    LARGE("Large", 20.sp, 27.sp)
}

@OptIn(UnstableApi::class, ExperimentalMaterial3Api::class)
@Composable
fun WeeboPlayer(
    viewModel: WeeboViewModel,
    navHostController: NavHostController
) {
    val selectedVideoID = viewModel.selectedVideoID.value
    val playlist = viewModel.selectedPlaylist
    val selectedVideoIndex = remember(playlist.size, selectedVideoID) {
        playlist.indexOfFirst { it.id == selectedVideoID }.coerceAtLeast(0)
    }
    val selectedVideoData = playlist.getOrNull(selectedVideoIndex) ?: MediaDetailModel()

    val context = LocalContext.current.applicationContext
    val view = LocalView.current
    val activity = remember(view) { view.context as? Activity }
    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }
    val coroutineScope = rememberCoroutineScope()

    val weeboPlayerBuilder = remember { WeeboPlayerBuilder() }
    val exoPlayer = remember {
        weeboPlayerBuilder.exoPlayerInstance(context)
    }

    val mediaPlaylist = remember(playlist.toList()) {
        weeboPlayerBuilder.createMediaItemPlaylists(playlist)
    }

    // Core playback states
    var isPlaying by remember { mutableStateOf(false) }
    var isBuffering by remember { mutableStateOf(true) }
    var isPlaybackEnded by remember { mutableStateOf(false) }
    var currentPosition by remember { mutableLongStateOf(0L) }
    var remainingPosition by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var isSeeking by remember { mutableStateOf(false) }
    var isPlayerUIVisible by remember { mutableStateOf(true) }
    var showRemainingDuration by remember { mutableStateOf(false) }

    // Player feature states initialized from persisted Room settings
    var isLocked by remember { mutableStateOf(false) }
    var showUnlockButton by remember { mutableStateOf(false) }
    var isMuted by remember { mutableStateOf(false) }
    var repeatMode by remember { mutableIntStateOf(Player.REPEAT_MODE_OFF) }
    var playbackSpeed by remember { mutableFloatStateOf(viewModel.defaultPlaybackSpeed.floatValue) }
    var subtitleSize by remember {
        mutableStateOf(
            SubtitleSizeOption.entries.getOrElse(viewModel.subtitleSizeIndex.intValue) {
                SubtitleSizeOption.NORMAL
            }
        )
    }
    var resumedToastText by remember { mutableStateOf<String?>(null) }

    // Drawers
    var showPlaylist by remember { mutableStateOf(false) }
    var showAudioList by remember { mutableStateOf(false) }
    var showSubtitlesList by remember { mutableStateOf(false) }
    var showSpeedList by remember { mutableStateOf(false) }
    var showMediaInfo by remember { mutableStateOf(false) }

    val isAnyDrawerOpen by remember {
        derivedStateOf {
            showPlaylist || showAudioList || showSubtitlesList || showSpeedList || showMediaInfo
        }
    }

    // Gesture states
    var isSpeedBoosted by remember { mutableStateOf(false) }
    var seekFeedbackText by remember { mutableStateOf<String?>(null) }
    var seekFeedbackTrigger by remember { mutableIntStateOf(0) }
    var isDraggingVertical by remember { mutableStateOf(false) }
    var activeGestureType by remember { mutableStateOf<GestureType?>(null) }
    var activeGestureLevel by remember { mutableFloatStateOf(0f) }
    var isHorizontalScrubbing by remember { mutableStateOf(false) }
    var horizontalScrubPosition by remember { mutableLongStateOf(0L) }
    var horizontalScrubDeltaMs by remember { mutableLongStateOf(0L) }

    var title by remember(selectedVideoData) { mutableStateOf(selectedVideoData.mediaTitle) }

    // Load & sync persisted aspect ratio from Room DB
    val savedAspectRatio = viewModel.defaultAspectRatio.intValue
    var currentAspectRatio by remember { mutableIntStateOf(savedAspectRatio) }
    LaunchedEffect(savedAspectRatio) {
        currentAspectRatio = savedAspectRatio
    }

    val aspectRatioOptions = remember {
        listOf(
            Triple(AspectRatioFrameLayout.RESIZE_MODE_FIT, Icons.Rounded.FitScreen, "Fit"),
            Triple(AspectRatioFrameLayout.RESIZE_MODE_FILL, Icons.Rounded.SettingsOverscan, "Fill"),
            Triple(AspectRatioFrameLayout.RESIZE_MODE_ZOOM, Icons.Rounded.Crop, "Crop")
        )
    }

    val speedOptions = remember { listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f) }

    val gradientBackground = Brush.verticalGradient(
        colors = listOf(
            Color.Black.copy(0.85f),
            Color.Black.copy(0.4f),
            Color.Transparent,
            Color.Black.copy(0.4f),
            Color.Black.copy(0.85f)
        )
    )

    var audioTracks by remember { mutableStateOf<List<MediaTrackInfo>>(emptyList()) }
    var subtitleTracks by remember { mutableStateOf<List<MediaTrackInfo>>(emptyList()) }
    var areSubtitlesDisabled by remember { mutableStateOf(viewModel.preferredSubtitlesDisabled.value) }
    var currentCues by remember { mutableStateOf<List<Cue>>(emptyList()) }

    fun closeAllDrawers() {
        showPlaylist = false
        showAudioList = false
        showSubtitlesList = false
        showSpeedList = false
        showMediaInfo = false
    }

    fun applyPreferredTracks(
        player: Player,
        extractedAudio: List<MediaTrackInfo>,
        extractedSubtitles: List<MediaTrackInfo>
    ) {
        val preferredAudio = viewModel.preferredAudioTrackLabel.value
        if (!preferredAudio.isNullOrBlank()) {
            val matchingAudio = extractedAudio.firstOrNull {
                it.label.equals(preferredAudio, ignoreCase = true)
            }
            if (matchingAudio != null && !matchingAudio.isSelected) {
                selectMediaTrack(player, matchingAudio)
            }
        }

        if (viewModel.preferredSubtitlesDisabled.value) {
            val isAlreadyDisabled = player.trackSelectionParameters.disabledTrackTypes
                .contains(C.TRACK_TYPE_TEXT)
            if (!isAlreadyDisabled) {
                disableSubtitleTracks(player)
            }
            areSubtitlesDisabled = true
            currentCues = emptyList()
        } else {
            val preferredSub = viewModel.preferredSubtitleTrackLabel.value
            if (!preferredSub.isNullOrBlank()) {
                val matchingSub = extractedSubtitles.firstOrNull {
                    it.label.equals(preferredSub, ignoreCase = true)
                }
                if (matchingSub != null && !matchingSub.isSelected) {
                    selectMediaTrack(player, matchingSub)
                }
            }
        }
    }

    // External subtitle file picker (.srt, .ass, .ssa, .vtt)
    val subtitlePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val currentItem = exoPlayer.currentMediaItem ?: return@rememberLauncherForActivityResult
            val resumePos = exoPlayer.currentPosition
            val wasPlaying = exoPlayer.playWhenReady
            val currentIndex = exoPlayer.currentMediaItemIndex

            val fileName = uri.lastPathSegment.orEmpty().lowercase(Locale.ROOT)
            val mimeType = when {
                fileName.endsWith(".srt") -> MimeTypes.APPLICATION_SUBRIP
                fileName.endsWith(".ass") || fileName.endsWith(".ssa") -> MimeTypes.TEXT_SSA
                fileName.endsWith(".vtt") -> MimeTypes.TEXT_VTT
                fileName.endsWith(".ttml") || fileName.endsWith(".xml") -> MimeTypes.APPLICATION_TTML
                else -> MimeTypes.APPLICATION_SUBRIP
            }

            val externalLabel = "External Subtitle"
            val externalSubConfig = MediaItem.SubtitleConfiguration.Builder(uri)
                .setMimeType(mimeType)
                .setLanguage("en")
                .setLabel(externalLabel)
                .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                .build()

            val existingSubs = currentItem.localConfiguration?.subtitleConfigurations.orEmpty()
            val updatedItem = currentItem.buildUpon()
                .setSubtitleConfigurations(existingSubs + externalSubConfig)
                .build()

            viewModel.preferredSubtitlesDisabled.value = false
            viewModel.preferredSubtitleTrackLabel.value = "English • $externalLabel"
            areSubtitlesDisabled = false
            showSubtitlesList = false

            exoPlayer.replaceMediaItem(currentIndex, updatedItem)
            exoPlayer.seekTo(currentIndex, resumePos)
            exoPlayer.playWhenReady = wasPlaying
        }
    }

    DisposableEffect(exoPlayer) {
        exoPlayer.pauseAtEndOfMediaItems = !viewModel.autoPlayNext.value
        exoPlayer.setPlaybackSpeed(playbackSpeed)

        val playerListener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlayerPlaying: Boolean) {
                isPlaying = isPlayerPlaying
                if (!isPlayerPlaying && exoPlayer.duration > 0L) {
                    val activeItem = playlist.getOrNull(exoPlayer.currentMediaItemIndex)
                    if (activeItem != null) {
                        viewModel.savePlaybackProgress(
                            item = activeItem,
                            positionMs = exoPlayer.currentPosition,
                            durationMs = exoPlayer.duration
                        )
                    }
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                isPlaybackEnded = playbackState == Player.STATE_ENDED
                if (playbackState == Player.STATE_READY) {
                    val dur = exoPlayer.duration
                    if (dur != C.TIME_UNSET && dur > 0L) {
                        duration = dur
                    }
                    currentPosition = exoPlayer.currentPosition.coerceAtLeast(0L)
                    remainingPosition = (duration - currentPosition).coerceAtLeast(0L)
                }
            }

            override fun onPositionDiscontinuity(
                oldPosition: Player.PositionInfo,
                newPosition: Player.PositionInfo,
                reason: Int
            ) {
                if (!isSeeking && !isHorizontalScrubbing) {
                    currentPosition = newPosition.positionMs.coerceAtLeast(0L)
                    remainingPosition = (duration - currentPosition).coerceAtLeast(0L)
                }
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                val newIndex = exoPlayer.currentMediaItemIndex
                playlist.getOrNull(newIndex)?.let { nextVideo ->
                    title = nextVideo.mediaTitle
                    if (viewModel.selectedVideoID.value != nextVideo.id) {
                        viewModel.selectedVideoID.value = nextVideo.id
                    }
                }
                currentCues = emptyList()
                isPlaybackEnded = false
                currentPosition = 0L
                val dur = exoPlayer.duration
                duration = if (dur != C.TIME_UNSET && dur > 0L) dur else 0L
                remainingPosition = duration
            }

            override fun onTracksChanged(tracks: Tracks) {
                val extractedAudio = extractTracksByType(tracks, C.TRACK_TYPE_AUDIO)
                val extractedSubtitles = extractTracksByType(tracks, C.TRACK_TYPE_TEXT)

                audioTracks = extractedAudio
                subtitleTracks = extractedSubtitles
                areSubtitlesDisabled = exoPlayer.trackSelectionParameters.disabledTrackTypes
                    .contains(C.TRACK_TYPE_TEXT)

                applyPreferredTracks(exoPlayer, extractedAudio, extractedSubtitles)
            }

            override fun onCues(cueGroup: CueGroup) {
                if (!areSubtitlesDisabled) {
                    currentCues = cueGroup.cues
                }
            }
        }

        exoPlayer.addListener(playerListener)
        val initialAudio = extractTracksByType(exoPlayer.currentTracks, C.TRACK_TYPE_AUDIO)
        val initialSubs = extractTracksByType(exoPlayer.currentTracks, C.TRACK_TYPE_TEXT)
        audioTracks = initialAudio
        subtitleTracks = initialSubs
        applyPreferredTracks(exoPlayer, initialAudio, initialSubs)

        onDispose {
            val activeItem = playlist.getOrNull(exoPlayer.currentMediaItemIndex) ?: selectedVideoData
            val finalPos = exoPlayer.currentPosition.coerceAtLeast(0L)
            val finalDur = exoPlayer.duration.takeIf { it != C.TIME_UNSET && it > 0L } ?: duration
            if (activeItem.id.isNotBlank() && finalDur > 0L) {
                viewModel.savePlaybackProgress(activeItem, finalPos, finalDur)
            }

            activity?.window?.let { win ->
                val params = win.attributes
                params.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                win.attributes = params
            }
            exoPlayer.setPlaybackSpeed(1.0f)
            exoPlayer.removeListener(playerListener)
            exoPlayer.stop()
            exoPlayer.clearMediaItems()
            exoPlayer.release()
            viewModel.selectedVideoID.value = ""
        }
    }

    // Prepare, auto-resume from Room DB if available, and start playback
    LaunchedEffect(selectedVideoID) {
        if (mediaPlaylist.isNotEmpty() &&
            (exoPlayer.mediaItemCount == 0 || exoPlayer.currentMediaItemIndex != selectedVideoIndex)
        ) {
            val savedStartMs = viewModel.getSavedPositionMs(selectedVideoID)
            exoPlayer.setMediaItems(mediaPlaylist, selectedVideoIndex, savedStartMs)
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
            if (savedStartMs > 2000L) {
                resumedToastText = "Resumed from ${formatDuration(savedStartMs)}"
            }
        }
    }

    LaunchedEffect(resumedToastText) {
        if (resumedToastText != null) {
            delay(2500.milliseconds)
            resumedToastText = null
        }
    }

    BackHandler {
        when {
            isLocked -> showUnlockButton = true
            isAnyDrawerOpen -> closeAllDrawers()
            else -> navHostController.popBackStack()
        }
    }

    LaunchedEffect(isPlayerUIVisible, isSeeking, isPlaying, isAnyDrawerOpen) {
        if (isPlayerUIVisible && isPlaying && !isSeeking && !isAnyDrawerOpen) {
            delay(5000.milliseconds)
            isPlayerUIVisible = false
        }
    }

    LaunchedEffect(isLocked, showUnlockButton) {
        if (isLocked && showUnlockButton) {
            delay(3000.milliseconds)
            showUnlockButton = false
        }
    }

    LaunchedEffect(seekFeedbackTrigger) {
        if (seekFeedbackTrigger > 0) {
            delay(700.milliseconds)
            seekFeedbackText = null
        }
    }

    LaunchedEffect(isDraggingVertical, activeGestureType) {
        if (!isDraggingVertical && activeGestureType != null) {
            delay(800.milliseconds)
            activeGestureType = null
        }
    }

    // Continuous playback position, duration sync, and periodic Room progress save
    LaunchedEffect(exoPlayer) {
        var ticks = 0
        while (isActive) {
            val playerPlaying = exoPlayer.isPlaying
            if (isPlaying != playerPlaying) {
                isPlaying = playerPlaying
            }

            val dur = exoPlayer.duration
            if (dur != C.TIME_UNSET && dur > 0L && duration != dur) {
                duration = dur
            }

            if (!isSeeking && !isHorizontalScrubbing) {
                val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
                currentPosition = pos
                remainingPosition = (duration - pos).coerceAtLeast(0L)

                ticks++
                if (playerPlaying && duration > 0L && ticks % 25 == 0) {
                    val activeItem = playlist.getOrNull(exoPlayer.currentMediaItemIndex)
                    if (activeItem != null) {
                        viewModel.savePlaybackProgress(activeItem, pos, duration)
                    }
                }
            }
            delay(200.milliseconds)
        }
    }

    // High-contrast accent suitable for dark video scrims in both Light and Dark themes
    val hudAccentColor = MaterialTheme.colorScheme.inversePrimary

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false
                    resizeMode = currentAspectRatio
                    keepScreenOn = true
                    isFocusable = false
                    isFocusableInTouchMode = false
                    subtitleView?.visibility = View.GONE

                    val act = ctx as? Activity
                    act?.let {
                        it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                        it.window?.let { win ->
                            WindowCompat.getInsetsController(win, view).apply {
                                hide(WindowInsetsCompat.Type.systemBars())
                                systemBarsBehavior =
                                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                            }
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxSize(),
            update = { playerView ->
                playerView.resizeMode = currentAspectRatio
            },
            onRelease = { playerView ->
                val act = playerView.context as? Activity
                act?.let {
                    it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                    it.window?.let { win ->
                        WindowCompat.getInsetsController(win, view)
                            .show(WindowInsetsCompat.Type.systemBars())
                    }
                }
            }
        )

        // Fullscreen Touch Gesture Layer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(isLocked, playbackSpeed) {
                    var ignoreNextTap = false
                    detectTapGestures(
                        onPress = {
                            ignoreNextTap = false
                            if (isLocked) return@detectTapGestures

                            var boostActivated = false
                            val boostJob = coroutineScope.launch {
                                delay(350L)
                                if (exoPlayer.isPlaying && !isAnyDrawerOpen && !isDraggingVertical && !isHorizontalScrubbing) {
                                    boostActivated = true
                                    ignoreNextTap = true
                                    isSpeedBoosted = true
                                    val boosted = if (playbackSpeed >= 2.0f) 2.5f else 2.0f
                                    exoPlayer.setPlaybackSpeed(boosted)
                                }
                            }
                            try {
                                tryAwaitRelease()
                            } finally {
                                boostJob.cancel()
                                if (boostActivated) {
                                    exoPlayer.setPlaybackSpeed(playbackSpeed)
                                    isSpeedBoosted = false
                                }
                            }
                        },
                        onDoubleTap = { offset ->
                            if (isLocked) {
                                showUnlockButton = !showUnlockButton
                                return@detectTapGestures
                            }
                            if (isAnyDrawerOpen) {
                                closeAllDrawers()
                                return@detectTapGestures
                            }

                            val width = size.width.toFloat()
                            when {
                                offset.x < width * 0.35f -> {
                                    val newPos = (exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)
                                    exoPlayer.seekTo(newPos)
                                    currentPosition = newPos
                                    remainingPosition = (duration - newPos).coerceAtLeast(0L)
                                    seekFeedbackText = "-10s"
                                    seekFeedbackTrigger++
                                }
                                offset.x > width * 0.65f -> {
                                    val maxPos = if (duration > 0L) duration else Long.MAX_VALUE
                                    val newPos = (exoPlayer.currentPosition + 10_000L).coerceAtMost(maxPos)
                                    exoPlayer.seekTo(newPos)
                                    currentPosition = newPos
                                    remainingPosition = (duration - newPos).coerceAtLeast(0L)
                                    seekFeedbackText = "+10s"
                                    seekFeedbackTrigger++
                                }
                                else -> {
                                    if (isPlaybackEnded) {
                                        exoPlayer.seekTo(0L)
                                        exoPlayer.play()
                                    } else if (exoPlayer.isPlaying) {
                                        exoPlayer.pause()
                                    } else {
                                        exoPlayer.play()
                                    }
                                }
                            }
                        },
                        onTap = {
                            if (ignoreNextTap) {
                                ignoreNextTap = false
                                return@detectTapGestures
                            }
                            if (isLocked) {
                                showUnlockButton = !showUnlockButton
                                return@detectTapGestures
                            }
                            if (isAnyDrawerOpen) {
                                closeAllDrawers()
                            } else {
                                isPlayerUIVisible = !isPlayerUIVisible
                            }
                        }
                    )
                }
                .pointerInput(isLocked) {
                    var startPositionMs = 0L
                    var accumulatedDragX = 0f

                    detectHorizontalDragGestures(
                        onDragStart = {
                            if (isLocked || isAnyDrawerOpen || duration <= 0L) return@detectHorizontalDragGestures
                            isHorizontalScrubbing = true
                            startPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                            accumulatedDragX = 0f
                            horizontalScrubPosition = startPositionMs
                            horizontalScrubDeltaMs = 0L
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            if (!isHorizontalScrubbing || isLocked || isAnyDrawerOpen) return@detectHorizontalDragGestures
                            change.consume()
                            accumulatedDragX += dragAmount
                            val deltaMs = ((accumulatedDragX / size.width.toFloat()) * 90_000L).toLong()
                            val targetMs = (startPositionMs + deltaMs).coerceIn(0L, duration)
                            horizontalScrubPosition = targetMs
                            horizontalScrubDeltaMs = targetMs - startPositionMs
                        },
                        onDragEnd = {
                            if (isHorizontalScrubbing) {
                                exoPlayer.seekTo(horizontalScrubPosition)
                                currentPosition = horizontalScrubPosition
                                remainingPosition = (duration - horizontalScrubPosition).coerceAtLeast(0L)
                                isHorizontalScrubbing = false
                            }
                        },
                        onDragCancel = {
                            isHorizontalScrubbing = false
                        }
                    )
                }
                .pointerInput(isLocked) {
                    var isLeftSide = true
                    var brightnessValue = 0.5f
                    var volumeFraction = 0.5f
                    var lastAppliedVolume = -1

                    detectVerticalDragGestures(
                        onDragStart = { startOffset ->
                            if (isLocked || isAnyDrawerOpen) return@detectVerticalDragGestures
                            isDraggingVertical = true
                            isLeftSide = startOffset.x < size.width / 2f

                            if (isLeftSide) {
                                val currentWinBrightness =
                                    activity?.window?.attributes?.screenBrightness ?: -1f
                                brightnessValue = if (currentWinBrightness >= 0f) {
                                    currentWinBrightness
                                } else {
                                    val sysBrightness = Settings.System.getInt(
                                        context.contentResolver,
                                        Settings.System.SCREEN_BRIGHTNESS,
                                        128
                                    )
                                    (sysBrightness / 255f).coerceIn(0.01f, 1f)
                                }
                                activeGestureType = GestureType.BRIGHTNESS
                                activeGestureLevel = brightnessValue
                            } else {
                                val maxVol = audioManager
                                    .getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                                    .coerceAtLeast(1)
                                val curVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                                lastAppliedVolume = curVol
                                volumeFraction = (curVol / maxVol.toFloat()).coerceIn(0f, 1f)
                                activeGestureType = GestureType.VOLUME
                                activeGestureLevel = volumeFraction
                            }
                        },
                        onVerticalDrag = { change, dragAmount ->
                            if (!isDraggingVertical || isLocked || isAnyDrawerOpen) return@detectVerticalDragGestures
                            change.consume()
                            val delta = (-dragAmount / size.height.toFloat()) * 1.25f

                            if (isLeftSide) {
                                brightnessValue = (brightnessValue + delta).coerceIn(0.01f, 1f)
                                activity?.window?.let { win ->
                                    val params = win.attributes
                                    params.screenBrightness = brightnessValue
                                    win.attributes = params
                                }
                                activeGestureType = GestureType.BRIGHTNESS
                                activeGestureLevel = brightnessValue
                            } else {
                                val maxVol = audioManager
                                    .getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                                    .coerceAtLeast(1)
                                volumeFraction = (volumeFraction + delta).coerceIn(0f, 1f)
                                val targetVol = (volumeFraction * maxVol)
                                    .roundToInt()
                                    .coerceIn(0, maxVol)
                                if (targetVol != lastAppliedVolume) {
                                    audioManager.setStreamVolume(
                                        AudioManager.STREAM_MUSIC,
                                        targetVol,
                                        0
                                    )
                                    lastAppliedVolume = targetVol
                                }
                                activeGestureType = GestureType.VOLUME
                                activeGestureLevel = volumeFraction
                            }
                        },
                        onDragEnd = { isDraggingVertical = false },
                        onDragCancel = { isDraggingVertical = false }
                    )
                }
        )

        // Modern Compose Subtitle Overlay (unaffected by video Crop/Zoom)
        if (!areSubtitlesDisabled && currentCues.isNotEmpty()) {
            ModernSubtitleOverlay(
                cues = currentCues,
                isPlayerUIVisible = isPlayerUIVisible && !isLocked,
                subtitleSize = subtitleSize,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        // Auto-Resume Toast Pill
        AnimatedVisibility(
            visible = resumedToastText != null && !isLocked,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut(),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 20.dp, bottom = if (isPlayerUIVisible) 108.dp else 24.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.78f))
                    .border(1.dp, hudAccentColor.copy(0.5f), CircleShape)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = resumedToastText.orEmpty(),
                    color = Color.White,
                    fontSize = 12.sp,
                    fontFamily = FontFamily(Font(R.font.poppins_semibold))
                )
            }
        }

        // Screen Lock Unlock Button
        AnimatedVisibility(
            visible = isLocked && showUnlockButton,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut(),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.72f))
                    .border(1.dp, hudAccentColor.copy(0.6f), CircleShape)
                    .clickable {
                        isLocked = false
                        showUnlockButton = false
                        isPlayerUIVisible = true
                    }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Unlock Screen",
                    tint = hudAccentColor,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Tap to Unlock",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontFamily = FontFamily(Font(R.font.poppins_semibold))
                )
            }
        }

        // Speed Hold Badge
        AnimatedVisibility(
            visible = isSpeedBoosted,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 24.dp)
        ) {
            val boostedLabel = if (playbackSpeed >= 2.0f) "2.5x Speed" else "2.0x Speed"
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.72f))
                    .border(1.dp, hudAccentColor.copy(0.5f), CircleShape)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = boostedLabel,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontFamily = FontFamily(Font(R.font.poppins_semibold))
                )
                Icon(
                    imageVector = Icons.Rounded.FastForward,
                    contentDescription = "Speed Boost",
                    tint = hudAccentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Double-Tap Seek Feedback Badge (-10s / +10s)
        AnimatedVisibility(
            visible = seekFeedbackText != null,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut(),
            modifier = Modifier
                .align(
                    if (seekFeedbackText == "-10s") Alignment.CenterStart else Alignment.CenterEnd
                )
                .padding(horizontal = 48.dp)
        ) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.7f))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (seekFeedbackText == "-10s") Icons.Rounded.FastRewind
                    else Icons.Rounded.FastForward,
                    contentDescription = null,
                    tint = hudAccentColor,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = seekFeedbackText.orEmpty(),
                    color = Color.White,
                    fontSize = 14.sp,
                    fontFamily = FontFamily(Font(R.font.poppins_semibold))
                )
            }
        }

        // Horizontal Drag Scrubbing Preview Pill
        AnimatedVisibility(
            visible = isHorizontalScrubbing,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            val deltaSeconds = horizontalScrubDeltaMs / 1000L
            val sign = if (deltaSeconds >= 0) "+" else "-"
            val absDeltaText = formatDuration(abs(horizontalScrubDeltaMs))

            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.78f))
                    .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${formatDuration(horizontalScrubPosition)} / ${formatDuration(duration)}",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontFamily = FontFamily(Font(R.font.poppins_semibold))
                )
                Text(
                    text = "[$sign$absDeltaText]",
                    color = hudAccentColor,
                    fontSize = 12.sp,
                    fontFamily = FontFamily(Font(R.font.poppins_semibold))
                )
            }
        }

        // Brightness / Volume Swipe HUD Pill
        AnimatedVisibility(
            visible = activeGestureType != null && !isHorizontalScrubbing,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            val isBrightness = activeGestureType == GestureType.BRIGHTNESS
            val percentage = (activeGestureLevel * 100).roundToInt().coerceIn(0, 100)
            val gestureIcon = when {
                isBrightness && percentage < 50 -> Icons.Rounded.BrightnessLow
                isBrightness -> Icons.Rounded.BrightnessHigh
                percentage == 0 -> Icons.AutoMirrored.Rounded.VolumeOff
                else -> Icons.AutoMirrored.Rounded.VolumeUp
            }

            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.75f))
                    .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = gestureIcon,
                    contentDescription = if (isBrightness) "Brightness" else "Volume",
                    tint = hudAccentColor,
                    modifier = Modifier.size(22.dp)
                )
                Box(
                    modifier = Modifier
                        .width(100.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(activeGestureLevel.coerceIn(0f, 1f))
                            .background(hudAccentColor)
                    )
                }
                Text(
                    text = "$percentage%",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontFamily = FontFamily(Font(R.font.poppins_semibold)),
                    modifier = Modifier.width(36.dp),
                    textAlign = TextAlign.End
                )
            }
        }

        // Main Player Controls Overlay
        AnimatedVisibility(
            visible = isPlayerUIVisible && !isLocked,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(gradientBackground)
            ) {
                // Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .align(Alignment.TopStart),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = { navHostController.popBackStack() },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = Color.Transparent,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back"
                        )
                    }

                    Text(
                        text = title,
                        fontSize = 14.sp,
                        color = Color.White.copy(0.95f),
                        fontFamily = FontFamily(Font(R.font.poppins_semibold)),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    // Aspect Ratio Pills
                    aspectRatioOptions.forEach { (mode, icon, label) ->
                        val isSelected = mode == currentAspectRatio
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .animateContentSize()
                                .height(35.dp)
                                .background(
                                    if (isSelected) hudAccentColor.copy(0.28f)
                                    else Color.Transparent
                                )
                                .border(
                                    width = if (isSelected) 1.dp else 0.dp,
                                    color = if (isSelected) hudAccentColor.copy(0.55f)
                                    else Color.Transparent,
                                    shape = CircleShape
                                )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        currentAspectRatio = mode
                                        viewModel.defaultAspectRatio.intValue = mode
                                        viewModel.updateSettings { it.copy(aspectRatio = mode) }
                                    },
                                    enabled = !isSelected
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label,
                                        modifier = Modifier.size(20.dp),
                                        tint = if (isSelected) hudAccentColor
                                        else Color.White.copy(0.8f)
                                    )
                                }
                                if (isSelected) {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily(Font(R.font.poppins_semibold)),
                                        modifier = Modifier.padding(end = 12.dp),
                                        color = hudAccentColor
                                    )
                                }
                            }
                        }
                    }

                    // Media Info Button
                    IconButton(
                        onClick = {
                            val nextState = !showMediaInfo
                            closeAllDrawers()
                            showMediaInfo = nextState
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = "Media Info",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Screen Lock Button
                    IconButton(
                        onClick = {
                            closeAllDrawers()
                            isPlayerUIVisible = false
                            isLocked = true
                            showUnlockButton = true
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LockOpen,
                            contentDescription = "Lock Screen",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Center Play / Pause / Replay / Buffering Indicator
                Box(
                    modifier = Modifier.align(Alignment.Center),
                    contentAlignment = Alignment.Center
                ) {
                    if (isBuffering) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(56.dp),
                            color = hudAccentColor,
                            strokeWidth = 2.5.dp
                        )
                    } else if (activeGestureType == null && !isHorizontalScrubbing) {
                        IconButton(
                            onClick = {
                                if (isPlaybackEnded) {
                                    exoPlayer.seekTo(0L)
                                    exoPlayer.play()
                                } else if (exoPlayer.isPlaying) {
                                    exoPlayer.pause()
                                } else {
                                    exoPlayer.play()
                                }
                            },
                            modifier = Modifier.size(64.dp),
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = Color.Black.copy(0.4f),
                                contentColor = Color.White
                            )
                        ) {
                            AnimatedContent(
                                targetState = Pair(isPlaying, isPlaybackEnded),
                                transitionSpec = {
                                    ContentTransform(
                                        targetContentEnter = scaleIn() + fadeIn(),
                                        initialContentExit = scaleOut() + fadeOut()
                                    )
                                }
                            ) { (playing, ended) ->
                                val centerIcon = when {
                                    ended -> Icons.Rounded.Replay
                                    playing -> Icons.Rounded.Pause
                                    else -> Icons.Rounded.PlayArrow
                                }
                                Icon(
                                    imageVector = centerIcon,
                                    contentDescription = if (ended) "Replay" else if (playing) "Pause" else "Play",
                                    modifier = Modifier.size(42.dp)
                                )
                            }
                        }
                    }
                }

                // Bottom Controls (Timestamp, Seek Slider, Action Buttons)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .align(Alignment.BottomCenter)
                ) {
                    val safeDuration = duration.coerceAtLeast(1L).toFloat()
                    val sliderState = remember(safeDuration) {
                        SliderState(
                            value = currentPosition.toFloat().coerceIn(0f, safeDuration),
                            trackRange = 0f..safeDuration
                        )
                    }

                    LaunchedEffect(currentPosition, isSeeking, isHorizontalScrubbing, safeDuration) {
                        if (!isSeeking && !isHorizontalScrubbing) {
                            sliderState.value = currentPosition.toFloat().coerceIn(0f, safeDuration)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(0.65f))
                            .clickable { showRemainingDuration = !showRemainingDuration }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 3.dp, horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = formatDuration(currentPosition),
                                color = hudAccentColor,
                                fontSize = 12.sp,
                                fontFamily = FontFamily(Font(R.font.poppins_semibold))
                            )
                            Text(
                                text = " / ",
                                color = Color.White.copy(0.8f),
                                fontSize = 12.sp
                            )
                            Text(
                                text = if (showRemainingDuration) "-${formatDuration(remainingPosition)}"
                                else formatDuration(duration),
                                color = Color.White,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Slider(
                        state = sliderState,
                        onValueChange = { newPos ->
                            isSeeking = true
                            sliderState.value = newPos
                            currentPosition = newPos.toLong()
                            remainingPosition = (duration - currentPosition).coerceAtLeast(0L)
                        },
                        onValueChangeFinished = {
                            exoPlayer.seekTo(currentPosition)
                            isSeeking = false
                        },
                        thumb = {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(hudAccentColor)
                            )
                        },
                        track = { trackSliderState ->
                            trackSliderState.shouldAutoSnap = true
                            val progress = if (duration > 0L) {
                                (trackSliderState.value / duration.toFloat()).coerceIn(0f, 1f)
                            } else 0f

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.28f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(progress)
                                        .background(hudAccentColor)
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = {
                                val next = !showAudioList
                                closeAllDrawers()
                                showAudioList = next
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Audiotrack,
                                contentDescription = "Audio Tracks",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                val next = !showSubtitlesList
                                closeAllDrawers()
                                showSubtitlesList = next
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Subtitles,
                                contentDescription = "Subtitles",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                val next = !showPlaylist
                                closeAllDrawers()
                                showPlaylist = next
                            }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.PlaylistPlay,
                                contentDescription = "Playlist",
                                tint = Color.White
                            )
                        }

                        IconButton(
                            onClick = {
                                if (exoPlayer.hasPreviousMediaItem()) {
                                    exoPlayer.seekToPreviousMediaItem()
                                }
                            },
                            enabled = exoPlayer.hasPreviousMediaItem()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipPrevious,
                                contentDescription = "Previous",
                                tint = if (exoPlayer.hasPreviousMediaItem()) Color.White else Color.White.copy(0.4f)
                            )
                        }

                        IconButton(
                            onClick = {
                                if (exoPlayer.hasNextMediaItem()) {
                                    exoPlayer.seekToNextMediaItem()
                                }
                            },
                            enabled = exoPlayer.hasNextMediaItem()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = "Next",
                                tint = if (exoPlayer.hasNextMediaItem()) Color.White else Color.White.copy(0.4f)
                            )
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        // Mute / Unmute Toggle
                        IconButton(
                            onClick = {
                                isMuted = !isMuted
                                exoPlayer.volume = if (isMuted) 0f else 1f
                            }
                        ) {
                            Icon(
                                imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff
                                else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = if (isMuted) "Unmute" else "Mute",
                                tint = if (isMuted) hudAccentColor else Color.White,
                                modifier = Modifier.size(21.dp)
                            )
                        }

                        // Loop / Repeat Mode Toggle
                        IconButton(
                            onClick = {
                                repeatMode = when (repeatMode) {
                                    Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ONE
                                    Player.REPEAT_MODE_ONE -> Player.REPEAT_MODE_ALL
                                    else -> Player.REPEAT_MODE_OFF
                                }
                                exoPlayer.repeatMode = repeatMode
                            }
                        ) {
                            val repeatIcon = if (repeatMode == Player.REPEAT_MODE_ONE) {
                                Icons.Rounded.RepeatOne
                            } else {
                                Icons.Rounded.Repeat
                            }
                            Icon(
                                imageVector = repeatIcon,
                                contentDescription = "Repeat Mode",
                                tint = if (repeatMode != Player.REPEAT_MODE_OFF) hudAccentColor
                                else Color.White,
                                modifier = Modifier.size(21.dp)
                            )
                        }

                        // Playback Speed Pill
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (playbackSpeed != 1.0f) hudAccentColor.copy(0.28f)
                                    else Color.White.copy(0.14f)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (playbackSpeed != 1.0f) hudAccentColor.copy(0.55f)
                                    else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable {
                                    val next = !showSpeedList
                                    closeAllDrawers()
                                    showSpeedList = next
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "${playbackSpeed}x",
                                color = if (playbackSpeed != 1.0f) hudAccentColor else Color.White,
                                fontSize = 12.sp,
                                fontFamily = FontFamily(Font(R.font.poppins_semibold))
                            )
                        }
                    }
                }
            }
        }

        // Dismiss Scrim: Tapping anywhere outside an open drawer closes it immediately
        if (isAnyDrawerOpen && !isLocked) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.28f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { closeAllDrawers() }
                    )
            )
        }

        // Playlist Drawer
        AnimatedVisibility(
            visible = showPlaylist && !isLocked,
            enter = slideInHorizontally { it },
            exit = slideOutHorizontally { it },
            modifier = Modifier.align(Alignment.BottomEnd)
        ) {
            Column(
                modifier = Modifier
                    .padding(vertical = 8.dp, horizontal = 8.dp)
                    .fillMaxWidth(0.4f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Playlist",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontFamily = FontFamily(Font(R.font.poppins_semibold)),
                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 14.dp)
                )
                playlist.forEachIndexed { index, item ->
                    PlayerPlaylistRow(
                        currentItem = item,
                        isCurrentlyPlaying = selectedVideoID == item.id,
                        modifier = Modifier
                    ) { clickedItem ->
                        viewModel.selectedVideoID.value = clickedItem.id
                        title = clickedItem.mediaTitle
                        exoPlayer.seekTo(index, 0L)
                        exoPlayer.playWhenReady = true
                        showPlaylist = false
                    }
                }
            }
        }

        // Audio Tracks Drawer
        AnimatedVisibility(
            visible = showAudioList && !isLocked,
            enter = slideInHorizontally { it },
            exit = slideOutHorizontally { it },
            modifier = Modifier.align(Alignment.BottomEnd)
        ) {
            Column(
                modifier = Modifier
                    .padding(8.dp)
                    .fillMaxWidth(0.4f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Audio Tracks",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontFamily = FontFamily(Font(R.font.poppins_semibold)),
                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 14.dp)
                )
                if (audioTracks.isEmpty()) {
                    Text(
                        text = "No audio tracks found",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp)
                    )
                } else {
                    audioTracks.forEach { track ->
                        MediaAudioDetailRow(
                            audio = track.label,
                            isCurrentlyPlaying = track.isSelected,
                            modifier = Modifier
                        ) {
                            viewModel.preferredAudioTrackLabel.value = track.label
                            selectMediaTrack(exoPlayer, track)
                            showAudioList = false
                        }
                    }
                }
            }
        }

        // Subtitles Drawer
        AnimatedVisibility(
            visible = showSubtitlesList && !isLocked,
            enter = slideInHorizontally { it },
            exit = slideOutHorizontally { it },
            modifier = Modifier.align(Alignment.BottomEnd)
        ) {
            Column(
                modifier = Modifier
                    .padding(8.dp)
                    .fillMaxWidth(0.42f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Subtitles",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontFamily = FontFamily(Font(R.font.poppins_semibold))
                    )
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                            .clickable {
                                subtitlePickerLauncher.launch(
                                    arrayOf(
                                        "application/x-subrip",
                                        "text/vtt",
                                        "text/x-ssa",
                                        "text/plain",
                                        "application/octet-stream"
                                    )
                                )
                            }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add External Subtitle",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Load File",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontFamily = FontFamily(Font(R.font.poppins_semibold))
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SubtitleSizeOption.entries.forEachIndexed { index, option ->
                        FilterChip(
                            selected = subtitleSize == option,
                            onClick = {
                                subtitleSize = option
                                viewModel.subtitleSizeIndex.intValue = index
                                viewModel.updateSettings { it.copy(subtitleSizeIndex = index) }
                            },
                            label = {
                                Text(
                                    text = option.label,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily(Font(R.font.poppins_semibold))
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }

                MediaSubtitlesDetailRow(
                    subtitle = "Off",
                    isCurrentlySelected = areSubtitlesDisabled || subtitleTracks.none { it.isSelected },
                    modifier = Modifier
                ) {
                    viewModel.preferredSubtitleTrackLabel.value = null
                    viewModel.preferredSubtitlesDisabled.value = true
                    disableSubtitleTracks(exoPlayer)
                    currentCues = emptyList()
                    areSubtitlesDisabled = true
                    showSubtitlesList = false
                }

                subtitleTracks.forEach { track ->
                    MediaSubtitlesDetailRow(
                        subtitle = track.label,
                        isCurrentlySelected = !areSubtitlesDisabled && track.isSelected,
                        modifier = Modifier
                    ) {
                        viewModel.preferredSubtitleTrackLabel.value = track.label
                        viewModel.preferredSubtitlesDisabled.value = false
                        selectMediaTrack(exoPlayer, track)
                        areSubtitlesDisabled = false
                        showSubtitlesList = false
                    }
                }
            }
        }

        // Playback Speed Drawer
        AnimatedVisibility(
            visible = showSpeedList && !isLocked,
            enter = slideInHorizontally { it },
            exit = slideOutHorizontally { it },
            modifier = Modifier.align(Alignment.BottomEnd)
        ) {
            Column(
                modifier = Modifier
                    .padding(8.dp)
                    .fillMaxWidth(0.32f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Playback Speed",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontFamily = FontFamily(Font(R.font.poppins_semibold)),
                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 14.dp)
                )
                speedOptions.forEach { speed ->
                    MediaAudioDetailRow(
                        audio = if (speed == 1.0f) "1.0x (Normal)" else "${speed}x",
                        isCurrentlyPlaying = playbackSpeed == speed,
                        modifier = Modifier
                    ) {
                        playbackSpeed = speed
                        exoPlayer.setPlaybackSpeed(speed)
                        showSpeedList = false
                    }
                }
            }
        }

        // Media Info Drawer
        AnimatedVisibility(
            visible = showMediaInfo && !isLocked,
            enter = slideInHorizontally { it },
            exit = slideOutHorizontally { it },
            modifier = Modifier.align(Alignment.BottomEnd)
        ) {
            val videoFormat = exoPlayer.videoFormat
            val audioFormat = exoPlayer.audioFormat
            val resolutionText = if (videoFormat != null && videoFormat.width > 0 && videoFormat.height > 0) {
                "${videoFormat.width} × ${videoFormat.height}"
            } else {
                selectedVideoData.mediaResolution.ifBlank { "Unknown" }
            }
            val fpsText = if (videoFormat != null && videoFormat.frameRate > 0f) {
                String.format(Locale.US, "%.2f fps", videoFormat.frameRate)
            } else {
                "Unknown"
            }
            val videoCodecText = videoFormat?.sampleMimeType?.substringAfter("/")?.uppercase(Locale.ROOT) ?: "Unknown"
            val audioCodecText = buildString {
                append(audioFormat?.sampleMimeType?.substringAfter("/")?.uppercase(Locale.ROOT) ?: "Unknown")
                if (audioFormat != null && audioFormat.channelCount > 0) {
                    append(" • ${audioFormat.channelCount}ch")
                }
            }

            Column(
                modifier = Modifier
                    .padding(8.dp)
                    .fillMaxWidth(0.4f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .padding(14.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Media Info",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontFamily = FontFamily(Font(R.font.poppins_semibold))
                )
                MediaInfoItem(label = "Title", value = title)
                MediaInfoItem(label = "Resolution", value = resolutionText)
                MediaInfoItem(label = "Frame Rate", value = fpsText)
                MediaInfoItem(label = "Video Codec", value = videoCodecText)
                MediaInfoItem(label = "Audio", value = audioCodecText)
                if (selectedVideoData.fileSize.isNotBlank()) {
                    MediaInfoItem(label = "File Size", value = selectedVideoData.fileSize)
                }
            }
        }
    }
}

@Composable
private fun MediaInfoItem(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.primary,
            fontFamily = FontFamily(Font(R.font.poppins_semibold))
        )
        Text(
            text = value,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontFamily = FontFamily(Font(R.font.poppins_semibold)),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun ModernSubtitleOverlay(
    cues: List<Cue>,
    isPlayerUIVisible: Boolean,
    subtitleSize: SubtitleSizeOption,
    modifier: Modifier = Modifier
) {
    val bottomPadding by animateDpAsState(
        targetValue = if (isPlayerUIVisible) 108.dp else 24.dp,
        label = "subtitleBottomPadding"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp)
            .padding(bottom = bottomPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        cues.forEach { cue ->
            val bitmap = cue.bitmap
            val rawText = cue.text

            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier.widthIn(max = 520.dp)
                )
            } else if (!rawText.isNullOrBlank()) {
                val styledText = remember(rawText) {
                    rawText.toStyledSubtitleAnnotatedString()
                }

                Box(
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.52f))
                        .border(
                            width = 0.5.dp,
                            color = Color.White.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = styledText,
                        color = Color.White,
                        fontSize = subtitleSize.fontSize,
                        lineHeight = subtitleSize.lineHeight,
                        fontFamily = FontFamily(Font(R.font.poppins_semibold)),
                        textAlign = TextAlign.Center,
                        style = TextStyle(
                            shadow = Shadow(
                                color = Color.Black.copy(alpha = 0.85f),
                                offset = Offset(1.5f, 1.5f),
                                blurRadius = 4f
                            )
                        )
                    )
                }
            }
        }
    }
}

private fun CharSequence.toStyledSubtitleAnnotatedString(): AnnotatedString {
    val spanned = this as? Spanned ?: return AnnotatedString(this.toString().trim())
    val text = spanned.toString()

    return buildAnnotatedString {
        append(text.trim())
        val trimOffset = text.indexOfFirst { !it.isWhitespace() }.coerceAtLeast(0)
        val trimmedLength = length

        spanned.getSpans(0, spanned.length, Any::class.java).forEach { span ->
            val start = (spanned.getSpanStart(span) - trimOffset).coerceIn(0, trimmedLength)
            val end = (spanned.getSpanEnd(span) - trimOffset).coerceIn(0, trimmedLength)
            if (start >= end) return@forEach

            when (span) {
                is StyleSpan -> {
                    when (span.style) {
                        Typeface.BOLD -> addStyle(SpanStyle(fontWeight = FontWeight.Bold), start, end)
                        Typeface.ITALIC -> addStyle(SpanStyle(fontStyle = FontStyle.Italic), start, end)
                        Typeface.BOLD_ITALIC -> addStyle(
                            SpanStyle(fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic),
                            start,
                            end
                        )
                    }
                }
                is ForegroundColorSpan -> {
                    addStyle(SpanStyle(color = Color(span.foregroundColor)), start, end)
                }
            }
        }
    }
}

@OptIn(UnstableApi::class)
fun extractTracksByType(tracks: Tracks, trackType: @C.TrackType Int): List<MediaTrackInfo> {
    val result = mutableListOf<MediaTrackInfo>()

    tracks.groups
        .filter { it.type == trackType }
        .forEach { group ->
            for (index in 0 until group.length) {
                if (!group.isTrackSupported(index)) continue

                val format = group.getTrackFormat(index)
                val languageName = format.language?.let { code ->
                    Locale.forLanguageTag(code).displayLanguage
                        .takeIf { it.isNotBlank() && !it.equals("und", ignoreCase = true) }
                }

                val channelTag = if (trackType == C.TRACK_TYPE_AUDIO && format.channelCount > 0) {
                    when (format.channelCount) {
                        1 -> "Mono"
                        2 -> "Stereo"
                        6 -> "5.1"
                        8 -> "7.1"
                        else -> "${format.channelCount}ch"
                    }
                } else null

                val displayLabel = buildString {
                    append(languageName ?: "Track ${result.size + 1}")
                    if (!format.label.isNullOrBlank() && !format.label.equals(languageName, ignoreCase = true)) {
                        append(" • ${format.label}")
                    }
                    if (channelTag != null) {
                        append(" ($channelTag)")
                    }
                }

                result.add(
                    MediaTrackInfo(
                        group = group,
                        trackIndex = index,
                        label = displayLabel,
                        isSelected = group.isTrackSelected(index)
                    )
                )
            }
        }

    return result
}

fun selectMediaTrack(player: Player, track: MediaTrackInfo) {
    val override = TrackSelectionOverride(
        track.group.mediaTrackGroup,
        listOf(track.trackIndex)
    )
    player.trackSelectionParameters = player.trackSelectionParameters
        .buildUpon()
        .setTrackTypeDisabled(track.group.type, false)
        .clearOverridesOfType(track.group.type)
        .addOverride(override)
        .build()
}

fun disableSubtitleTracks(player: Player) {
    player.trackSelectionParameters = player.trackSelectionParameters
        .buildUpon()
        .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
        .clearOverridesOfType(C.TRACK_TYPE_TEXT)
        .build()
}

@Composable
private fun PlayerPlaylistRow(
    currentItem: MediaDetailModel,
    isCurrentlyPlaying: Boolean,
    modifier: Modifier,
    onCardClick: (MediaDetailModel) -> Unit,
) {
    Row(
        modifier = modifier
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .height(68.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onCardClick(currentItem) }
            .background(
                if (isCurrentlyPlaying) MaterialTheme.colorScheme.primary else Color.Transparent
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(vertical = 6.dp, horizontal = 6.dp)
                .clip(RoundedCornerShape(10.dp))
                .fillMaxHeight()
                .aspectRatio(16f / 9f)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
        ) {
            AsyncImage(
                model = currentItem.mediaURI,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Text(
            text = currentItem.mediaTitle,
            fontSize = 12.sp,
            color = if (isCurrentlyPlaying) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurface,
            fontFamily = FontFamily(Font(R.font.poppins_semibold)),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(end = 8.dp)
        )
    }
}

@Composable
fun MediaAudioDetailRow(
    audio: String,
    isCurrentlyPlaying: Boolean,
    modifier: Modifier,
    onCardClick: (String) -> Unit,
) {
    Row(
        modifier = modifier
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .height(52.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isCurrentlyPlaying) MaterialTheme.colorScheme.primary else Color.Transparent
            )
            .clickable { onCardClick(audio) }
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        RadioButton(
            selected = isCurrentlyPlaying,
            onClick = null,
            colors = RadioButtonDefaults.colors(
                selectedColor = MaterialTheme.colorScheme.onPrimary,
                unselectedColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
        Text(
            text = audio,
            fontSize = 12.sp,
            color = if (isCurrentlyPlaying) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurface,
            fontFamily = FontFamily(Font(R.font.poppins_semibold)),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun MediaSubtitlesDetailRow(
    subtitle: String,
    isCurrentlySelected: Boolean,
    modifier: Modifier,
    onCardClick: (String) -> Unit,
) {
    Row(
        modifier = modifier
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .height(52.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isCurrentlySelected) MaterialTheme.colorScheme.primary else Color.Transparent
            )
            .clickable { onCardClick(subtitle) }
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        RadioButton(
            selected = isCurrentlySelected,
            onClick = null,
            colors = RadioButtonDefaults.colors(
                selectedColor = MaterialTheme.colorScheme.onPrimary,
                unselectedColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
        Text(
            text = subtitle,
            fontSize = 12.sp,
            color = if (isCurrentlySelected) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurface,
            fontFamily = FontFamily(Font(R.font.poppins_semibold)),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}