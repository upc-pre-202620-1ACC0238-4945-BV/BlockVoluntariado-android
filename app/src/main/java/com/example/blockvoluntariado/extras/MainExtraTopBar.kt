package com.example.blockvoluntariado.extras

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.MusicOff
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.blockvoluntariado.core.ui.theme.AppearanceControls
import com.example.blockvoluntariado.core.ui.theme.BvUi
import com.example.blockvoluntariado.core.ui.theme.bvText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainExtraTopBar(
    showBack: Boolean,
    onBack: () -> Unit,
    isMusicPlaying: Boolean? = null,
    onToggleMusic: (() -> Unit)? = null,
    unreadNotificationsCount: Int = 0,
    onOpenNotifications: (() -> Unit)? = null
) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = BvUi.header,
            titleContentColor = BvUi.headerText,
            navigationIconContentColor = BvUi.headerText
        ),
        title = {
            Text(
                text = bvText("BlockVoluntariado"),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        navigationIcon = {
            if (showBack) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = bvText("Atrás"),
                        tint = BvUi.headerText
                    )
                }
            }
        },
        actions = {
            if (onOpenNotifications != null) {
                IconButton(onClick = onOpenNotifications) {
                    BadgedBox(
                        badge = {
                            if (unreadNotificationsCount > 0) {
                                Badge {
                                    Text(
                                        text = if (unreadNotificationsCount > 99) "99+" else unreadNotificationsCount.toString()
                                    )
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = bvText("Notificaciones"),
                            tint = BvUi.headerText,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }
            if (isMusicPlaying != null && onToggleMusic != null) {
                IconButton(onClick = onToggleMusic) {
                    Icon(
                        imageVector = if (isMusicPlaying) Icons.Outlined.MusicNote else Icons.Outlined.MusicOff,
                        contentDescription = bvText("Música"),
                        tint = BvUi.headerText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            AppearanceControls(onDarkHeader = true)
        }
    )
}
