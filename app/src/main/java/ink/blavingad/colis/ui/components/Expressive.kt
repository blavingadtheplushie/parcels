package ink.blavingad.colis.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AssignmentReturn
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.*
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.toPath
import ink.blavingad.colis.data.ParcelStatus
import ink.blavingad.colis.data.ParcelStatus.*
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/* ---------- Statuts : icône, forme, couleurs, progression ---------- */

val ParcelStatus.icon: ImageVector get() = when (this) {
    UNKNOWN -> Icons.Rounded.QuestionMark
    INFO_RECEIVED -> Icons.Rounded.Inventory2
    IN_TRANSIT -> Icons.Rounded.LocalShipping
    OUT_FOR_DELIVERY -> Icons.Rounded.DeliveryDining
    AVAILABLE_FOR_PICKUP -> Icons.Rounded.Storefront
    DELIVERED -> Icons.Rounded.TaskAlt
    EXCEPTION -> Icons.Rounded.Report
    RETURNED -> Icons.AutoMirrored.Rounded.AssignmentReturn
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val ParcelStatus.polygon: RoundedPolygon get() = when (this) {
    UNKNOWN -> MaterialShapes.Circle
    INFO_RECEIVED -> MaterialShapes.Square
    IN_TRANSIT -> MaterialShapes.Cookie6Sided
    OUT_FOR_DELIVERY -> MaterialShapes.Sunny
    AVAILABLE_FOR_PICKUP -> MaterialShapes.Clover4Leaf
    DELIVERED -> MaterialShapes.SoftBurst
    EXCEPTION -> MaterialShapes.Burst
    RETURNED -> MaterialShapes.Arrow
}

val ParcelStatus.progress: Float get() = when (this) {
    UNKNOWN -> 0.05f; INFO_RECEIVED -> 0.15f; IN_TRANSIT -> 0.5f; OUT_FOR_DELIVERY -> 0.82f
    AVAILABLE_FOR_PICKUP -> 0.92f; DELIVERED -> 1f; EXCEPTION -> 0.5f; RETURNED -> 1f
}

@Composable fun ParcelStatus.containerColor(): Color = with(MaterialTheme.colorScheme) {
    when (this@containerColor) {
        OUT_FOR_DELIVERY -> primaryContainer
        AVAILABLE_FOR_PICKUP -> secondaryContainer
        DELIVERED -> tertiaryContainer
        EXCEPTION -> errorContainer
        else -> surfaceContainerHighest
    }
}

@Composable fun ParcelStatus.contentColor(): Color = with(MaterialTheme.colorScheme) {
    when (this@contentColor) {
        OUT_FOR_DELIVERY -> onPrimaryContainer
        AVAILABLE_FOR_PICKUP -> onSecondaryContainer
 DELIVERED -> onTertiaryContainer
 EXCEPTION -> onErrorContainer
        else -> onSurfaceVariant
    }
}

/* ---------- Forme qui se transforme (morph) entre deux polygones ---------- */

class MorphShape(private val morph: Morph, private val progress: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val path = morph.toPath(progress).asComposePath()
        path.transform(Matrix().apply { scale(size.width, size.height) })
        return Outline.Generic(path)
    }
}

/** Badge de statut : la forme se transforme et tourne quand le statut change. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun StatusShapeIcon(status: ParcelStatus, modifier: Modifier = Modifier, size: Dp = 48.dp) {
    var from by remember { mutableStateOf(status) }
    var to by remember { mutableStateOf(status) }
    val progress = remember { Animatable(1f) }
    val spatial = MaterialTheme.motionScheme.slowSpatialSpec<Float>()
    LaunchedEffect(status) {
 if (status != to) {
            from = to; to = status
     progress.snapTo(0f)
     progress.animateTo(1f, spatial)
        }
    }
    val morph = remember(from, to) { Morph(from.polygon.normalized(), to.polygon.normalized()) }
    val container by animateColorAsState(to.containerColor(), MaterialTheme.motionScheme.defaultEffectsSpec(), label = "c")
    val content by animateColorAsState(to.contentColor(), MaterialTheme.motionScheme.defaultEffectsSpec(), label = "o")
    val iconSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()

    Box(
        modifier
     .size(size)
     .graphicsLayer { rotationZ = (1f - progress.value) * 120f }
     .clip(MorphShape(morph, progress.value))
     .background(container),
 contentAlignment = Alignment.Center,
    ) {
 AnimatedContent(
     targetState = to.icon,
     transitionSpec = {
         (scaleIn(iconSpec) + fadeIn()) togetherWith (scaleOut() + fadeOut())
     },
     label = "icon",
        ) { ic ->
            Icon(ic, null, tint = content,
         modifier = Modifier.size(size * 0.45f).graphicsLayer { rotationZ = -(1f - progress.value) * 120f })
        }
    }
}

/** Barre ondulée (wavy) animée selon l'avancement du colis. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun StatusProgress(status: ParcelStatus, modifier: Modifier = Modifier) {
    val p by animateFloatAsState(status.progress, MaterialTheme.motionScheme.slowSpatialSpec(), label = "p")
    LinearWavyProgressIndicator(
        progress = { p },
        modifier = modifier.fillMaxWidth(),
        color = if (status == EXCEPTION) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
    )
}

/** Léger rebond au toucher, piloté par le MotionScheme expressif. */
@Composable
fun Modifier.pressBounce(source: MutableInteractionSource): Modifier {
    val pressed by source.collectIsPressedAsState()
    val s by animateFloatAsState(if (pressed) 0.95f else 1f, MaterialTheme.motionScheme.fastSpatialSpec(), label = "press")
    return this.graphicsLayer { scaleX = s; scaleY = s }
}

object Fmt {
    private val dt = DateTimeFormatter.ofPattern("EEE d MMM · HH:mm", Locale.ENGLISH)
    private val d = DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.ENGLISH)
    private val short = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.ENGLISH)
    private fun z(ms: Long) = Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault())
    fun dateTime(ms: Long): String = z(ms).format(dt)
    fun date(ms: Long): String = z(ms).format(d)
    fun short(ms: Long): String = z(ms).format(short)
    fun parseShort(s: String): Long? = runCatching {
 java.time.LocalDate.parse(s.trim(), short).atTime(23, 59).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }.getOrNull()
}

/** Indicateur de chargement (wavy circulaire). */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LoadingIndicator(modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.primary) {
    CircularWavyProgressIndicator(
        modifier = modifier.size(40.dp),
        color = color,
    )
}
