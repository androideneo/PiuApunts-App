package com.example.ui.components

import android.os.Build
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.request.ImageRequest
import com.example.R
import com.example.ui.theme.LocalPiuExtras

enum class MascotMood {
    NEUTRAL,     // chickstatic_dd7aad42.png
    THINKING,    // chick1 animated GIF
    HAPPY,       // chick2 animated GIF
    CELEBRATING, // chick2 animated GIF with gentle bounce
    ENCOURAGING, // chick3 animated GIF
    LOADING      // chick3 animated GIF
}

@Composable
fun rememberGifImageLoader(): ImageLoader {
    val context = LocalContext.current
    return remember(context) {
        ImageLoader.Builder(context)
            .components {
                if (Build.VERSION.SDK_INT >= 28) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .build()
    }
}

@Composable
fun PiuMascot(
    mood: MascotMood,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
    showBadgeBackground: Boolean = true,
    contentDescription: String = "Mascota oficial de PiuApunts"
) {
    val extras = LocalPiuExtras.current
    val useAnimatedGif = !extras.reducedAnimations && mood != MascotMood.NEUTRAL
    val scale by animateFloatAsState(
        targetValue = if (mood == MascotMood.CELEBRATING && !extras.reducedAnimations) 1.05f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "mascotScale"
    )

    val containerModifier = if (showBadgeBackground) {
        val bgColor = if (useAnimatedGif) Color.White else extras.mascotFrameColor
        modifier
            .size(size)
            .scale(scale)
            .clip(CircleShape)
            .background(bgColor)
            .border(2.dp, extras.yellowAccent.copy(alpha = 0.7f), CircleShape)
    } else {
        modifier
            .size(size)
            .scale(scale)
    }

    Box(
        modifier = containerModifier,
        contentAlignment = Alignment.Center
    ) {
        if (!useAnimatedGif) {
            Image(
                painter = painterResource(id = R.drawable.mascot_chick_static),
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (showBadgeBackground) 6.dp else 0.dp)
            )
        } else {
            val rawRes = when (mood) {
                MascotMood.THINKING -> R.raw.chick_thinking
                MascotMood.HAPPY, MascotMood.CELEBRATING -> R.raw.chick_happy
                MascotMood.ENCOURAGING, MascotMood.LOADING -> R.raw.chick_encouraging
                MascotMood.NEUTRAL -> R.raw.chick_happy
            }
            val context = LocalContext.current
            val imageLoader = rememberGifImageLoader()
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(rawRes)
                    .crossfade(false)
                    .build(),
                imageLoader = imageLoader,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }
    }
}

@Composable
fun PiuBrandIcon(
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(id = R.drawable.piu_app_icon),
        contentDescription = "Logotip oficial de PiuApunts",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(size * 0.26f))
    )
}
