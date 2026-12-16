package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ProfilePreferencesStore
import com.example.data.RoomPhase
import com.example.ui.GameScreen
import com.example.ui.LobbyScreen
import com.example.ui.SpaceMatesViewModel
import com.example.ui.theme.SpaceMatesTheme
import com.example.ui.theme.SpacePanelElevated
import com.example.ui.theme.SpaceVoid
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
        setContent {
            SpaceMatesTheme {
                SpaceMatesApp()
            }
        }
    }
}

@Composable
fun SpaceMatesApp() {
    val viewModel: SpaceMatesViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                SpaceMatesViewModel(ProfilePreferencesStore(app))
            }
        },
    )

    val profile by viewModel.profileState.collectAsStateWithLifecycle()
    val bundle by viewModel.roomBundle.collectAsStateWithLifecycle()
    val botCount by viewModel.botCount.collectAsStateWithLifecycle()
    val rolePreference by viewModel.rolePreference.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val activeTaskStation by viewModel.activeTaskStation.collectAsStateWithLifecycle()
    val monitorOverlay by viewModel.monitorOverlay.collectAsStateWithLifecycle()
    val killCooldownSec by viewModel.killCooldownSec.collectAsStateWithLifecycle()
    val eventBanner by viewModel.eventBanner.collectAsStateWithLifecycle()
    val killCutscene by viewModel.killCutscene.collectAsStateWithLifecycle()
    val ejectionSequence by viewModel.ejectionSequence.collectAsStateWithLifecycle()
    val visualTaskEffects by viewModel.visualTaskEffects.collectAsStateWithLifecycle()
    val ventFlashPos by viewModel.ventFlashPos.collectAsStateWithLifecycle()
    val isMuted by viewModel.isMuted.collectAsStateWithLifecycle()

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2400L)
            viewModel.clearToast()
        }
    }

    val inMatch = bundle.room.roomPhase != RoomPhase.LOBBY
    if (inMatch) {
        BackHandler {
            viewModel.returnToHangar()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = SpaceVoid,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (!inMatch) {
                LobbyScreen(
                    profile = profile,
                    botCount = botCount,
                    rolePreference = rolePreference,
                    onUpdateProfile = viewModel::updateProfile,
                    onSetBotCount = viewModel::setBotCount,
                    onSetRolePreference = viewModel::setRolePreference,
                    onLaunchMatch = viewModel::startMatch,
                )
            } else {
                GameScreen(
                    room = bundle.room,
                    players = bundle.players,
                    bodies = bundle.bodies,
                    logs = bundle.logs,
                    currentUserId = viewModel.currentUserId,
                    activeTaskStation = activeTaskStation,
                    monitorOverlay = monitorOverlay,
                    killCooldownSec = killCooldownSec,
                    eventBanner = eventBanner,
                    killCutscene = killCutscene,
                    ejectionSequence = ejectionSequence,
                    visualTaskEffects = visualTaskEffects,
                    ventFlashPos = ventFlashPos,
                    isMuted = isMuted,
                    onJoystickMove = viewModel::setJoystickInput,
                    onUseAction = viewModel::handleUseAction,
                    onCloseTask = viewModel::closeTask,
                    onCloseMonitor = viewModel::closeMonitorOverlay,
                    onReportBody = viewModel::reportNearestBody,
                    onKill = viewModel::killNearestCrewmate,
                    onToggleVent = viewModel::toggleOrHopVent,
                    onTriggerSabotage = viewModel::triggerSabotage,
                    onVote = viewModel::submitVote,
                    onSendChat = viewModel::sendMeetingChat,
                    onFinishMeeting = viewModel::finishMeeting,
                    onToggleMute = viewModel::toggleMute,
                    onLeaveRoom = viewModel::returnToHangar,
                )
            }

            toastMessage?.let { msg ->
                Snackbar(
                    containerColor = SpacePanelElevated,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .safeDrawingPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Text(text = msg)
                }
            }
        }
    }
}
