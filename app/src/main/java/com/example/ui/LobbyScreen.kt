package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Dangerous
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HatType
import com.example.data.PetType
import com.example.data.RolePreference
import com.example.data.UserProfile
import com.example.ui.theme.AlertGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanDim
import com.example.ui.theme.ImpostorCrimson
import com.example.ui.theme.ImpostorCrimsonDark
import com.example.ui.theme.SpaceBorder
import com.example.ui.theme.SpaceBorderBright
import com.example.ui.theme.SpaceDeep
import com.example.ui.theme.SpacePanel
import com.example.ui.theme.SpacePanelElevated
import com.example.ui.theme.SpaceVoid
import com.example.ui.theme.SuitPalette
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.parseHexColor

@Composable
fun LobbyScreen(
    profile: UserProfile,
    botCount: Int,
    rolePreference: RolePreference,
    onUpdateProfile: (String, String, HatType, PetType) -> Unit,
    onSetBotCount: (Int) -> Unit,
    onSetRolePreference: (RolePreference) -> Unit,
    onLaunchMatch: (String, String, HatType, PetType, Boolean) -> Unit,
) {
    var nickname by rememberSaveable(profile.nickname) {
        mutableStateOf(profile.nickname.ifBlank { "Orange" })
    }
    var selectedColorHex by rememberSaveable(profile.suitColor) {
        mutableStateOf(profile.suitColor.ifBlank { "#F37021" })
    }
    var selectedHatName by rememberSaveable(profile.hat.name) {
        mutableStateOf(profile.hat.name)
    }
    var selectedPetName by rememberSaveable(profile.pet.name) {
        mutableStateOf(profile.pet.name)
    }

    val selectedHat = HatType.valueOf(selectedHatName)
    val selectedPet = PetType.valueOf(selectedPetName)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF132238), SpaceDeep, SpaceVoid),
                ),
            )
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val isLandscape = maxWidth >= 560.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 960.dp)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Compact Top Hangar Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "SPACE MATES — THE SKELD",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = ElectricCyan,
                    )
                    if (isLandscape) {
                        Text(
                            text = "14 ROOMS · TOUCH JOYSTICK · RAYCAST VISION",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Surface(
                    color = SpacePanelElevated,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.border(1.dp, SpaceBorder, RoundedCornerShape(20.dp)),
                ) {
                    Text(
                        text = "${profile.wins}W / ${profile.matchesPlayed}M",
                        style = MaterialTheme.typography.labelSmall,
                        color = AlertGold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
            }

            if (isLandscape) {
                // Mobile Landscape Two-Column Hangar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1.06f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                    ) {
                        CustomizationCard(
                            nickname = nickname,
                            selectedColorHex = selectedColorHex,
                            selectedHat = selectedHat,
                            selectedPet = selectedPet,
                            onNicknameChange = {
                                nickname = it
                                onUpdateProfile(it, selectedColorHex, selectedHat, selectedPet)
                            },
                            onColorChange = { hex ->
                                selectedColorHex = hex
                                onUpdateProfile(nickname, hex, selectedHat, selectedPet)
                            },
                            onHatChange = { hat ->
                                selectedHatName = hat.name
                                onUpdateProfile(nickname, selectedColorHex, hat, selectedPet)
                            },
                            onPetChange = { pet ->
                                selectedPetName = pet.name
                                onUpdateProfile(nickname, selectedColorHex, selectedHat, pet)
                            },
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(0.94f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        MatchSetupCard(
                            botCount = botCount,
                            rolePreference = rolePreference,
                            onSetBotCount = onSetBotCount,
                            onSetRolePreference = onSetRolePreference,
                            onPlaySolo = { onLaunchMatch(nickname, selectedColorHex, selectedHat, selectedPet, false) },
                            onPracticeImpostor = { onLaunchMatch(nickname, selectedColorHex, selectedHat, selectedPet, true) },
                        )
                        BriefingStrip()
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CustomizationCard(
                        nickname = nickname,
                        selectedColorHex = selectedColorHex,
                        selectedHat = selectedHat,
                        selectedPet = selectedPet,
                        onNicknameChange = {
                            nickname = it
                            onUpdateProfile(it, selectedColorHex, selectedHat, selectedPet)
                        },
                        onColorChange = { hex ->
                            selectedColorHex = hex
                            onUpdateProfile(nickname, hex, selectedHat, selectedPet)
                        },
                        onHatChange = { hat ->
                            selectedHatName = hat.name
                            onUpdateProfile(nickname, selectedColorHex, hat, selectedPet)
                        },
                        onPetChange = { pet ->
                            selectedPetName = pet.name
                            onUpdateProfile(nickname, selectedColorHex, selectedHat, pet)
                        },
                    )
                    MatchSetupCard(
                        botCount = botCount,
                        rolePreference = rolePreference,
                        onSetBotCount = onSetBotCount,
                        onSetRolePreference = onSetRolePreference,
                        onPlaySolo = { onLaunchMatch(nickname, selectedColorHex, selectedHat, selectedPet, false) },
                        onPracticeImpostor = { onLaunchMatch(nickname, selectedColorHex, selectedHat, selectedPet, true) },
                    )
                    BriefingStrip()
                }
            }
        }
    }
}

@Composable
private fun CustomizationCard(
    nickname: String,
    selectedColorHex: String,
    selectedHat: HatType,
    selectedPet: PetType,
    onNicknameChange: (String) -> Unit,
    onColorChange: (String) -> Unit,
    onHatChange: (HatType) -> Unit,
    onPetChange: (PetType) -> Unit,
) {
    Surface(
        color = SpacePanel,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, SpaceBorderBright, RoundedCornerShape(18.dp)),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CrewmatePreviewAvatar(
                    color = parseHexColor(selectedColorHex),
                    hat = selectedHat,
                    pet = selectedPet,
                    modifier = Modifier.size(58.dp),
                )
                OutlinedTextField(
                    value = nickname,
                    onValueChange = { if (it.length <= 12) onNicknameChange(it) },
                    label = { Text("Your Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = SpaceBorderBright,
                        focusedLabelColor = ElectricCyan,
                        unfocusedLabelColor = TextMuted,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nickname_input"),
                )
            }

            Text("SUIT COLOR (11)", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SuitPalette.forEach { option ->
                    val selected = option.hex.equals(selectedColorHex, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(option.color)
                            .border(
                                width = if (selected) 3.dp else 1.dp,
                                color = if (selected) Color.White else SpaceVoid,
                                shape = CircleShape,
                            )
                            .clickable { onColorChange(option.hex) }
                            .testTag("suit_color_${option.name.lowercase()}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "${option.name} selected",
                                tint = SpaceVoid,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            Text("HAT", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                HatType.entries.forEach { hat ->
                    SelectorChip(
                        label = hat.label,
                        selected = hat == selectedHat,
                        onClick = { onHatChange(hat) },
                        tag = "hat_${hat.id}",
                    )
                }
            }

            Text("COMPANION PET", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                PetType.entries.forEach { pet ->
                    SelectorChip(
                        label = pet.label,
                        selected = pet == selectedPet,
                        onClick = { onPetChange(pet) },
                        tag = "pet_${pet.id}",
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchSetupCard(
    botCount: Int,
    rolePreference: RolePreference,
    onSetBotCount: (Int) -> Unit,
    onSetRolePreference: (RolePreference) -> Unit,
    onPlaySolo: () -> Unit,
    onPracticeImpostor: () -> Unit,
) {
    Surface(
        color = SpacePanel,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, SpaceBorderBright, RoundedCornerShape(18.dp)),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SpaceDeep, RoundedCornerShape(12.dp))
                    .border(1.dp, SpaceBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("SKELD CREW SIZE", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Text(
                        text = "${botCount + 1} Astronauts (You + $botCount Bots)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onSetBotCount(botCount - 1) },
                        enabled = botCount > 3,
                        modifier = Modifier.testTag("decrease_bots_button"),
                    ) {
                        Icon(
                            Icons.Default.Remove,
                            contentDescription = "Decrease bots",
                            tint = if (botCount > 3) ElectricCyan else TextMuted,
                        )
                    }
                    Text(
                        text = "${botCount + 1}",
                        style = MaterialTheme.typography.titleMedium,
                        color = AlertGold,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                    IconButton(
                        onClick = { onSetBotCount(botCount + 1) },
                        enabled = botCount < 7,
                        modifier = Modifier.testTag("increase_bots_button"),
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Increase bots",
                            tint = if (botCount < 7) ElectricCyan else TextMuted,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                RolePreference.entries.forEach { pref ->
                    val selected = rolePreference == pref
                    val accent = when (pref) {
                        RolePreference.IMPOSTOR -> ImpostorCrimson
                        RolePreference.CREW -> ElectricCyan
                        RolePreference.RANDOM -> AlertGold
                    }
                    Surface(
                        color = if (selected) accent.copy(alpha = 0.22f) else SpaceDeep,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) accent else SpaceBorder,
                                shape = RoundedCornerShape(10.dp),
                            )
                            .clickable { onSetRolePreference(pref) }
                            .testTag("role_pref_${pref.name.lowercase()}"),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                            Text(
                                text = pref.label.uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) accent else TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onPlaySolo,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricCyanDim,
                    contentColor = TextPrimary,
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .border(1.dp, ElectricCyan, RoundedCornerShape(12.dp))
                    .testTag("launch_match_button"),
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("PLAY SOLO + AI BOTS", style = MaterialTheme.typography.labelLarge)
            }

            OutlinedButton(
                onClick = onPracticeImpostor,
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = ImpostorCrimsonDark.copy(alpha = 0.55f),
                    contentColor = ImpostorCrimson,
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("practice_impostor_button"),
            ) {
                Icon(Icons.Default.Dangerous, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("PRACTICE AS IMPOSTOR", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun BriefingStrip() {
    Surface(
        color = SpacePanel.copy(alpha = 0.85f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SpaceBorder, RoundedCornerShape(14.dp)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text("MOBILE TOUCH CONTROLS", fontSize = 10.sp, fontWeight = FontWeight.Black, color = AlertGold)
            Text(
                "Left thumb golden joystick to move · Right corner badges for USE, REPORT, KILL, VENT & SABOTAGE.",
                fontSize = 11.sp,
                color = TextMuted,
            )
        }
    }
}

@Composable
private fun SelectorChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
) {
    Surface(
        color = if (selected) ElectricCyan.copy(alpha = 0.2f) else SpaceDeep,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .height(48.dp)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) ElectricCyan else SpaceBorder,
                shape = RoundedCornerShape(10.dp),
            )
            .clickable(onClick = onClick)
            .testTag(tag),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) ElectricCyan else TextPrimary,
            )
        }
    }
}

@Composable
fun CrewmatePreviewAvatar(
    color: Color,
    hat: HatType,
    pet: PetType,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.54f
        val cy = h * 0.56f
        val s = minOf(w, h) / 68f

        if (pet == PetType.ALIEN) {
            drawOval(color = Color(0xFF3FE04B), topLeft = Offset(cx - 28f * s, cy + 4f * s), size = Size(14f * s, 18f * s))
            drawCircle(color = Color.White, radius = 3f * s, center = Offset(cx - 21f * s, cy + 10f * s))
            drawCircle(color = Color.Black, radius = 1.4f * s, center = Offset(cx - 21f * s, cy + 10f * s))
        } else if (pet == PetType.MINI) {
            drawRoundRect(color = color, topLeft = Offset(cx - 28f * s, cy + 5f * s), size = Size(13f * s, 16f * s), cornerRadius = CornerRadius(5f * s, 5f * s))
            drawOval(color = Color(0xFF9BE8F5), topLeft = Offset(cx - 23f * s, cy + 8f * s), size = Size(9f * s, 5f * s))
        }

        drawRoundRect(color = color.copy(alpha = 0.85f), topLeft = Offset(cx - 20f * s, cy - 8f * s), size = Size(10f * s, 22f * s), cornerRadius = CornerRadius(5f * s, 5f * s))
        drawRoundRect(color = color, topLeft = Offset(cx - 12f * s, cy + 10f * s), size = Size(9f * s, 12f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
        drawRoundRect(color = color, topLeft = Offset(cx + 2f * s, cy + 10f * s), size = Size(9f * s, 12f * s), cornerRadius = CornerRadius(4f * s, 4f * s))

        drawRoundRect(color = color, topLeft = Offset(cx - 14f * s, cy - 18f * s), size = Size(28f * s, 32f * s), cornerRadius = CornerRadius(13f * s, 13f * s))
        drawRoundRect(color = Color(0xFF0C1016), topLeft = Offset(cx - 14f * s, cy - 18f * s), size = Size(28f * s, 32f * s), cornerRadius = CornerRadius(13f * s, 13f * s), style = Stroke(width = 2.6f * s))
        drawOval(color = Color(0xFF89E3F5), topLeft = Offset(cx - 5f * s, cy - 13f * s), size = Size(21f * s, 14f * s))
        drawOval(color = Color(0xFF0C1016), topLeft = Offset(cx - 5f * s, cy - 13f * s), size = Size(21f * s, 14f * s), style = Stroke(width = 2.2f * s))

        when (hat) {
            HatType.EARS -> {
                val earL = Path().apply {
                    moveTo(cx - 10f * s, cy - 16f * s)
                    lineTo(cx - 14f * s, cy - 29f * s)
                    lineTo(cx - 2f * s, cy - 18f * s)
                    close()
                }
                val earR = Path().apply {
                    moveTo(cx + 2f * s, cy - 18f * s)
                    lineTo(cx + 10f * s, cy - 29f * s)
                    lineTo(cx + 12f * s, cy - 16f * s)
                    close()
                }
                drawPath(earL, Color(0xFF4E342E))
                drawPath(earR, Color(0xFF4E342E))
            }
            HatType.CROWN -> {
                val crown = Path().apply {
                    moveTo(cx - 10f * s, cy - 17f * s)
                    lineTo(cx - 12f * s, cy - 28f * s)
                    lineTo(cx - 4f * s, cy - 22f * s)
                    lineTo(cx, cy - 30f * s)
                    lineTo(cx + 5f * s, cy - 22f * s)
                    lineTo(cx + 12f * s, cy - 28f * s)
                    lineTo(cx + 10f * s, cy - 17f * s)
                    close()
                }
                drawPath(crown, Color(0xFFFFD54F))
            }
            HatType.LEAF -> {
                drawLine(Color(0xFF2E7D32), Offset(cx, cy - 18f * s), Offset(cx, cy - 27f * s), strokeWidth = 2.6f * s)
                drawOval(color = Color(0xFF66BB6A), topLeft = Offset(cx - 1f * s, cy - 31f * s), size = Size(13f * s, 7f * s))
            }
            HatType.CAP -> {
                drawRoundRect(color = Color(0xFF1E88E5), topLeft = Offset(cx - 12f * s, cy - 24f * s), size = Size(24f * s, 9f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
                drawRect(color = Color(0xFF1E88E5), topLeft = Offset(cx + 6f * s, cy - 19f * s), size = Size(12f * s, 4f * s))
            }
            HatType.NONE -> Unit
        }
    }
}
