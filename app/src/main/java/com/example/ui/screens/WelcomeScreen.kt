package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.mqtt.MqttConnectionState
import com.example.ui.theme.DtoMidnightNavy
import kotlin.math.roundToInt

@Composable
fun WelcomeScreen(
    hasBusinessProfile: Boolean,
    hasUserProfile: Boolean,
    mqttState: MqttConnectionState,
    onRetryMqtt: () -> Unit,
    onBusinessClick: () -> Unit,
    onJobsClick: () -> Unit
) {
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(DtoMidnightNavy)
            .windowInsetsPadding(WindowInsets.statusBars.only(WindowInsetsSides.Top))
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(bottom = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        val containerW = with(density) { maxWidth.toPx() }
        val containerH = with(density) { maxHeight.toPx() }

        val imgW = 1152f
        val imgH = 2048f

        // Keep full-bleed large presence on portrait phones while clearing system/physical navigation buttons
        val isPortraitLike = containerW <= containerH * 0.78f
        val scale = if (isPortraitLike) {
            maxOf(containerW / imgW, containerH / imgH)
        } else {
            minOf(containerW / imgW, containerH / imgH)
        }

        val renderedW = imgW * scale
        val renderedH = imgH * scale
        val offsetX = (containerW - renderedW) / 2f
        val offsetY = (containerH - renderedH) / 2f

        val cardLeftFrac = 0.088f
        val cardWidthFrac = 0.824f
        val bizTopFrac = 0.601f
        val jobsTopFrac = 0.739f
        val cardHeightFrac = 0.114f

        val cardWidthDp = with(density) { (renderedW * cardWidthFrac).toDp() }
        val cardHeightDp = with(density) { (renderedH * cardHeightFrac).toDp() }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_welcome_attached),
                contentDescription = "Pantalla de bienvenida Dtó",
                contentScale = if (isPortraitLike) ContentScale.Crop else ContentScale.Fit,
                alignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            )

            // Interactive hitbox over "Empresa o negocio" card in the image
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (offsetX + renderedW * cardLeftFrac).roundToInt(),
                            y = (offsetY + renderedH * bizTopFrac).roundToInt()
                        )
                    }
                    .size(width = cardWidthDp, height = cardHeightDp)
                    .clip(RoundedCornerShape(22.dp))
                    .semantics {
                        contentDescription = "Empresa o negocio: Publica ofertas y encuentra talento"
                    }
                    .clickable(
                        role = Role.Button,
                        onClick = onBusinessClick
                    )
                    .testTag("welcome_business_button")
            )

            // Interactive hitbox over "Trabajos y Ofertas" card in the image
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (offsetX + renderedW * cardLeftFrac).roundToInt(),
                            y = (offsetY + renderedH * jobsTopFrac).roundToInt()
                        )
                    }
                    .size(width = cardWidthDp, height = cardHeightDp)
                    .clip(RoundedCornerShape(22.dp))
                    .semantics {
                        contentDescription = "Trabajos y Ofertas: Explora vacantes y postúlate"
                    }
                    .clickable(
                        role = Role.Button,
                        onClick = onJobsClick
                    )
                    .testTag("welcome_jobs_button")
            )
        }
    }
}

