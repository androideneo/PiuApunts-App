package com.example.ui.components

import android.os.Build
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.memory.MemoryCache
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.MascotCatalog
import com.example.ui.theme.LocalPiuExtras
import com.example.ui.theme.PiuTurquoise

enum class MascotMood {
    NEUTRAL,
    THINKING,
    HAPPY,
    CELEBRATING,
    ENCOURAGING,
    LOADING
}

private object PiuGifLoaderHolder {
    @Volatile
    private var instance: ImageLoader? = null

    fun get(context: android.content.Context): ImageLoader {
        return instance ?: synchronized(this) {
            instance ?: ImageLoader.Builder(context.applicationContext)
                .components {
                    if (Build.VERSION.SDK_INT >= 28) {
                        add(ImageDecoderDecoder.Factory())
                    } else {
                        add(GifDecoder.Factory())
                    }
                }
                .memoryCache {
                    MemoryCache.Builder(context.applicationContext)
                        .maxSizePercent(0.10)
                        .build()
                }
                .diskCachePolicy(CachePolicy.DISABLED)
                .build()
                .also { instance = it }
        }
    }
}

@Composable
fun rememberGifImageLoader(): ImageLoader {
    val context = LocalContext.current
    return remember(context) { PiuGifLoaderHolder.get(context) }
}

/** GameMaker-style multiplicative image_blend ColorFilter (white = no tint). */
fun mascotBlendFilter(blendColorArgb: Long): ColorFilter? {
    val rgbOnly = blendColorArgb and 0x00FFFFFFL
    return if (rgbOnly == 0x00FFFFFFL) {
        null
    } else {
        ColorFilter.tint(Color(blendColorArgb.toInt()), BlendMode.Modulate)
    }
}

private val DefaultWhatsAppBg = Color(0xFFCFD8DC)
private val DefaultWhatsAppSilhouette = Color(0xFF607D8B)

/** Animated 3 bouncing thinking dots shown when no mascot is equipped (or during WhatsApp teacher typing). */
@Composable
fun ThreeDotsThinkingIndicator(
    modifier: Modifier = Modifier,
    dotSize: Dp = 8.dp,
    dotColor: Color = PiuTurquoise,
    animated: Boolean = true
) {
    val infinite = rememberInfiniteTransition(label = "three_dots")
    val d1 by infinite.animateFloat(
        initialValue = 0f,
        targetValue = if (animated) -5f else 0f,
        animationSpec = infiniteRepeatable(tween(420, delayMillis = 0), RepeatMode.Reverse),
        label = "d1"
    )
    val d2 by infinite.animateFloat(
        initialValue = 0f,
        targetValue = if (animated) -5f else 0f,
        animationSpec = infiniteRepeatable(tween(420, delayMillis = 140), RepeatMode.Reverse),
        label = "d2"
    )
    val d3 by infinite.animateFloat(
        initialValue = 0f,
        targetValue = if (animated) -5f else 0f,
        animationSpec = infiniteRepeatable(tween(420, delayMillis = 280), RepeatMode.Reverse),
        label = "d3"
    )
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(d1, d2, d3).forEachIndexed { i, y ->
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .offset(y = y.dp)
                    .clip(CircleShape)
                    .background(dotColor.copy(alpha = if (i == 1) 0.85f else 1f))
            )
        }
    }
}

@Composable
fun PiuMascot(
    mood: MascotMood,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
    showBadgeBackground: Boolean = true,
    overrideMascotId: String? = null,
    overrideBlendColorArgb: Long? = null,
    contentDescription: String = "Mascota de PiuApunts"
) {
    val extras = LocalPiuExtras.current
    val mascotId = overrideMascotId ?: extras.selectedMascotId
    val blendArgb = overrideBlendColorArgb ?: extras.mascotBlendColorArgb
    val spec = remember(mascotId) { MascotCatalog.byIdOrNull(mascotId) }

    // No mascot equipped -> show 3 bouncing thinking dots while thinking/loading,
    // or classic WhatsApp gray person silhouette otherwise.
    if (spec == null) {
        val isThinking = mood == MascotMood.THINKING || mood == MascotMood.LOADING
        val bg = if (isThinking) extras.turquoiseSoft else DefaultWhatsAppBg
        val border = if (isThinking) PiuTurquoise.copy(alpha = 0.6f) else DefaultWhatsAppSilhouette.copy(alpha = 0.35f)
        val baseMod = if (showBadgeBackground) {
            modifier
                .size(size)
                .clip(CircleShape)
                .background(bg)
                .border(1.5.dp, border, CircleShape)
        } else {
            modifier.size(size)
        }
        Box(modifier = baseMod, contentAlignment = Alignment.Center) {
            if (isThinking) {
                ThreeDotsThinkingIndicator(
                    dotSize = (size.value * 0.13f).coerceIn(5f, 10f).dp,
                    dotColor = PiuTurquoise,
                    animated = !extras.reducedAnimations
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = "Sense mascota equipada",
                    tint = DefaultWhatsAppSilhouette,
                    modifier = Modifier.size(size * 0.64f)
                )
            }
        }
        return
    }

    val blendFilter = remember(blendArgb) { mascotBlendFilter(blendArgb) }
    val isAnimated = !extras.reducedAnimations && mood != MascotMood.NEUTRAL
    val useChickGif = spec.usesAnimatedGifForChick && isAnimated && blendFilter == null

    val infinite = rememberInfiniteTransition(label = "mascot_idle")
    val bounceY by infinite.animateFloat(
        initialValue = 0f,
        targetValue = when {
            !isAnimated -> 0f
            mood == MascotMood.CELEBRATING -> -6f
            mood == MascotMood.THINKING || mood == MascotMood.LOADING -> -4f
            else -> -2.5f
        },
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (mood) {
                    MascotMood.CELEBRATING -> 420
                    MascotMood.THINKING, MascotMood.LOADING -> 680
                    else -> 1250
                },
                easing = EaseInOutSine
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascotBounce"
    )
    val tiltDeg by infinite.animateFloat(
        initialValue = when {
            !isAnimated -> 0f
            mood == MascotMood.THINKING || mood == MascotMood.LOADING -> -7f
            mood == MascotMood.CELEBRATING -> -6f
            else -> -2f
        },
        targetValue = when {
            !isAnimated -> 0f
            mood == MascotMood.THINKING || mood == MascotMood.LOADING -> 7f
            mood == MascotMood.CELEBRATING -> 6f
            else -> 2f
        },
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (mood == MascotMood.THINKING || mood == MascotMood.LOADING) 900 else 1400,
                easing = EaseInOutSine
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascotTilt"
    )

    val scale by animateFloatAsState(
        targetValue = if (mood == MascotMood.CELEBRATING && !extras.reducedAnimations) 1.07f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "mascotScale"
    )

    val borderColor = if ((blendArgb and 0x00FFFFFFL) != 0x00FFFFFFL) {
        Color(blendArgb.toInt()).copy(alpha = 0.85f)
    } else {
        extras.yellowAccent.copy(alpha = 0.7f)
    }

    val containerModifier = if (showBadgeBackground) {
        val bgColor = if (useChickGif) Color.White else extras.mascotFrameColor
        modifier
            .size(size)
            .scale(scale)
            .clip(CircleShape)
            .background(bgColor)
            .border(2.dp, borderColor, CircleShape)
    } else {
        modifier
            .size(size)
            .scale(scale)
    }

    Box(
        modifier = containerModifier,
        contentAlignment = Alignment.Center
    ) {
        if (!useChickGif) {
            Image(
                painter = painterResource(id = spec.drawableRes),
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                colorFilter = blendFilter,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (showBadgeBackground) (size * 0.08f) else 0.dp)
                    .offset(y = bounceY.dp)
                    .rotate(tiltDeg)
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

/** Compact circular mascot profile avatar (classic WhatsApp gray silhouette when unequipped). */
@Composable
fun MascotAvatar(
    mascotId: String,
    blendColorArgb: Long = MascotCatalog.DEFAULT_BLEND_ARGB,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
    contentDescription: String = "Avatar de perfil"
) {
    val extras = LocalPiuExtras.current
    val spec = remember(mascotId) { MascotCatalog.byIdOrNull(mascotId) }
    if (spec == null) {
        Box(
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .background(DefaultWhatsAppBg)
                .border(1.dp, DefaultWhatsAppSilhouette.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = contentDescription,
                tint = DefaultWhatsAppSilhouette,
                modifier = Modifier.size(size * 0.64f)
            )
        }
        return
    }
    val filter = remember(blendColorArgb) { mascotBlendFilter(blendColorArgb) }
    val borderCol = if ((blendColorArgb and 0x00FFFFFFL) != 0x00FFFFFFL) {
        Color(blendColorArgb.toInt()).copy(alpha = 0.85f)
    } else {
        extras.yellowAccent.copy(alpha = 0.65f)
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(extras.mascotFrameColor)
            .border(1.5.dp, borderCol, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = spec.drawableRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            colorFilter = filter,
            modifier = Modifier
                .fillMaxSize()
                .padding(size * 0.10f)
        )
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
            .clip(RoundedCornerShape(size * 0.26f))
    )
}
