package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BookmarkEntity
import com.example.data.preferences.BrowserSettings
import com.example.model.BrowserTheme
import com.example.model.DefaultSpeedDialItems
import com.example.model.NETCOM_HOME_URL
import com.example.model.UrlUtils
import com.example.ui.theme.AeroAquaMint
import com.example.ui.theme.AeroCerulean
import com.example.ui.theme.AeroDarkBg
import com.example.ui.theme.AeroSkyCyan
import com.example.ui.theme.EleganceBurnishedGold
import com.example.ui.theme.EleganceChampagneGold
import com.example.ui.theme.EleganceDarkBg
import com.example.ui.theme.EleganceIvory
import com.example.ui.theme.EleganceRoseGold
import com.example.ui.theme.LocalNetComThemeExtras
import com.example.ui.theme.NetBlack
import com.example.ui.theme.NetCyanElectric
import com.example.ui.theme.NetSecureGreen
import com.example.ui.theme.NetWhite
import com.example.ui.theme.RetroAmber
import com.example.ui.theme.RetroDarkBg
import com.example.ui.theme.RetroPhosphorGreen
import com.example.ui.theme.RetroTeal
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StartPageScreen(
    isIncognito: Boolean,
    settings: BrowserSettings,
    sessionBlockedCount: Int,
    bookmarks: List<BookmarkEntity>,
    onQuickSearchClick: () -> Unit,
    onNavigateUrl: (String) -> Unit,
    onOpenShield: () -> Unit,
    onToggleIncognito: () -> Unit,
    onPurgeIncognito: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val extras = LocalNetComThemeExtras.current
    val cardShape = RoundedCornerShape(extras.cardCornerRadius)
    val heroShape = RoundedCornerShape(extras.heroCornerRadius)
    val hasCustomHome = settings.homePageUrl != NETCOM_HOME_URL

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val columns = if (maxWidth >= 600.dp) 4 else 2

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Theme-Adaptive NetCom Hero Card
                ThemeHeroBanner(
                    theme = if (isIncognito) BrowserTheme.CYBER else settings.theme,
                    isDark = extras.isDark,
                    isIncognito = isIncognito,
                    heroShape = heroShape,
                    borderWidth = extras.borderWidth,
                    onToggleIncognito = onToggleIncognito,
                )

                // Prominent Quick Search Bar Launcher
                Surface(
                    shape = cardShape,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(
                        extras.borderWidth + 0.5.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                    ),
                    tonalElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(cardShape)
                        .clickable(onClick = onQuickSearchClick)
                        .testTag("start_quick_search_bar"),
                ) {
                    Box {
                        if (extras.glossySheenAlpha > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(26.dp)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color.White.copy(alpha = extras.glossySheenAlpha),
                                                Color.Transparent,
                                            ),
                                        ),
                                    ),
                            )
                        }
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Quick search",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                            Text(
                                text = "Quick search via ${settings.searchEngine.displayName} or paste URL…",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(extras.pillCornerRadius / 2))
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    text = settings.searchEngine.shortCode,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }

                // Custom Home Page Quick Launch Chip (when user configured a custom Home Page)
                if (hasCustomHome && !isIncognito) {
                    Surface(
                        shape = cardShape,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(extras.borderWidth, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(cardShape)
                            .clickable { onNavigateUrl(settings.homePageUrl) }
                            .testTag("start_custom_home_shortcut"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Home,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "HOME PAGE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = UrlUtils.formatDisplayHost(settings.homePageUrl),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = "OPEN",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }

                // Incognito Purge Banner (when in Incognito)
                if (isIncognito) {
                    Surface(
                        shape = cardShape,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(
                            extras.borderWidth,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Private Session Active",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "History disabled • 3rd-party cookies blocked",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            OutlinedButton(
                                onClick = onPurgeIncognito,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.primary,
                                ),
                                modifier = Modifier.testTag("start_purge_incognito_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteSweep,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Purge")
                            }
                        }
                    }
                }

                // Built-in Ad Blocker Telemetry HUD
                Surface(
                    shape = cardShape,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(extras.borderWidth, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(cardShape)
                        .clickable(onClick = onOpenShield)
                        .testTag("start_shield_card"),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = if (settings.adBlockEnabled) Icons.Filled.Shield else Icons.Outlined.Shield,
                                    contentDescription = null,
                                    tint = if (settings.adBlockEnabled) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = "NETCOM SHIELD",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Text(
                                text = if (settings.adBlockEnabled) "ACTIVE" else "PAUSED",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (settings.adBlockEnabled) NetSecureGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            TelemetryMetricTile(
                                label = "TOTAL BLOCKED",
                                value = settings.totalAdsBlocked.toString(),
                                modifier = Modifier.weight(1f),
                            )
                            TelemetryMetricTile(
                                label = "SESSION",
                                value = sessionBlockedCount.toString(),
                                modifier = Modifier.weight(1f),
                            )
                            val savedMb = String.format(
                                Locale.US,
                                "%.1f MB",
                                settings.totalAdsBlocked * 0.045,
                            )
                            TelemetryMetricTile(
                                label = "DATA SAVED",
                                value = savedMb,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // Bookmarks Strip (if user has bookmarks)
                if (bookmarks.isNotEmpty()) {
                    Text(
                        text = "PINNED BOOKMARKS",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        maxItemsInEachRow = columns,
                    ) {
                        bookmarks.take(4).forEach { bookmark ->
                            SpeedDialTile(
                                title = bookmark.title,
                                badge = UrlUtils.formatDisplayHost(bookmark.url).take(3).uppercase(),
                                isBookmark = true,
                                onClick = { onNavigateUrl(bookmark.url) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // Quick Access Speed Dial
                Text(
                    text = "QUICK NAVIGATION",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    maxItemsInEachRow = columns,
                ) {
                    DefaultSpeedDialItems.forEach { item ->
                        SpeedDialTile(
                            title = item.title,
                            badge = item.badge,
                            isBookmark = false,
                            onClick = { onNavigateUrl(item.url) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ThemeHeroBanner(
    theme: BrowserTheme,
    isDark: Boolean,
    isIncognito: Boolean,
    heroShape: RoundedCornerShape,
    borderWidth: androidx.compose.ui.unit.Dp,
    onToggleIncognito: () -> Unit,
) {
    val isMinimalLight = theme == BrowserTheme.MINIMALISM && !isDark && !isIncognito
    val isRetroLight = theme == BrowserTheme.RETRO && !isDark && !isIncognito
    val isEleganceLight = theme == BrowserTheme.ELEGANCE && !isDark && !isIncognito
    val useDarkHeroText = isMinimalLight || isRetroLight || isEleganceLight

    val titleColor = if (useDarkHeroText) MaterialTheme.colorScheme.onSurface else NetWhite
    val subtitleColor = if (useDarkHeroText) {
        MaterialTheme.colorScheme.onSurfaceVariant
    } else {
        NetWhite.copy(alpha = 0.82f)
    }
    val accentColor = when {
        isIncognito -> NetCyanElectric
        theme == BrowserTheme.CYBER -> NetCyanElectric
        theme == BrowserTheme.FRUTIGER_AERO -> if (isDark) AeroSkyCyan else Color.White
        theme == BrowserTheme.RETRO -> if (isDark) RetroAmber else RetroTeal
        theme == BrowserTheme.MINIMALISM -> MaterialTheme.colorScheme.primary
        theme == BrowserTheme.ELEGANCE -> if (isDark) EleganceChampagneGold else EleganceBurnishedGold
        else -> MaterialTheme.colorScheme.primary
    }

    Surface(
        shape = heroShape,
        border = BorderStroke(
            borderWidth,
            if (isIncognito) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.outline
            },
        ),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(164.dp),
        ) {
            when (theme) {
                BrowserTheme.CYBER -> {
                    Image(
                        painter = painterResource(id = R.drawable.img_netcom_banner),
                        contentDescription = "NetCom Cyber banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        NetBlack.copy(alpha = 0.35f),
                                        NetBlack.copy(alpha = 0.82f),
                                    ),
                                ),
                            ),
                    )
                }

                BrowserTheme.FRUTIGER_AERO -> {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val bgBrush = if (isDark) {
                            Brush.linearGradient(
                                colors = listOf(
                                    AeroDarkBg,
                                    Color(0xFF0A4B6E),
                                    Color(0xFF0A7D79),
                                ),
                                start = Offset.Zero,
                                end = Offset(size.width, size.height),
                            )
                        } else {
                            Brush.linearGradient(
                                colors = listOf(
                                    AeroCerulean,
                                    Color(0xFF00B4DB),
                                    AeroAquaMint,
                                ),
                                start = Offset.Zero,
                                end = Offset(size.width, size.height),
                            )
                        }
                        drawRect(brush = bgBrush)

                        // Floating glossy aqua orbs
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.42f),
                                    AeroSkyCyan.copy(alpha = 0.14f),
                                    Color.Transparent,
                                ),
                                center = Offset(size.width * 0.82f, size.height * 0.32f),
                                radius = size.height * 0.55f,
                            ),
                            radius = size.height * 0.55f,
                            center = Offset(size.width * 0.82f, size.height * 0.32f),
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    AeroAquaMint.copy(alpha = 0.35f),
                                    Color.Transparent,
                                ),
                                center = Offset(size.width * 0.18f, size.height * 0.88f),
                                radius = size.height * 0.50f,
                            ),
                            radius = size.height * 0.50f,
                            center = Offset(size.width * 0.18f, size.height * 0.88f),
                        )

                        // Signature Frutiger Aero curved glass reflection arc
                        val glossPath = Path().apply {
                            moveTo(0f, 0f)
                            lineTo(size.width, 0f)
                            lineTo(size.width, size.height * 0.38f)
                            quadraticTo(
                                size.width * 0.5f,
                                size.height * 0.62f,
                                0f,
                                size.height * 0.36f,
                            )
                            close()
                        }
                        drawPath(
                            path = glossPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = if (isDark) 0.18f else 0.34f),
                                    Color.White.copy(alpha = 0.02f),
                                ),
                                startY = 0f,
                                endY = size.height * 0.6f,
                            ),
                        )
                    }
                }

                BrowserTheme.RETRO -> {
                    val baseBg = if (isDark) RetroDarkBg else MaterialTheme.colorScheme.surfaceContainer
                    val gridColor = if (isDark) {
                        RetroAmber.copy(alpha = 0.16f)
                    } else {
                        RetroTeal.copy(alpha = 0.14f)
                    }
                    val scanColor = if (isDark) {
                        RetroPhosphorGreen.copy(alpha = 0.06f)
                    } else {
                        Color.Black.copy(alpha = 0.03f)
                    }
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(color = baseBg)
                        // Retro perspective grid
                        val step = 28.dp.toPx()
                        var x = 0f
                        while (x < size.width) {
                            drawLine(
                                color = gridColor,
                                start = Offset(x, 0f),
                                end = Offset(x, size.height),
                                strokeWidth = 1f,
                            )
                            x += step
                        }
                        var y = 0f
                        while (y < size.height) {
                            drawLine(
                                color = gridColor,
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 1f,
                            )
                            y += step
                        }
                        // CRT horizontal scanlines
                        var sy = 0f
                        while (sy < size.height) {
                            drawLine(
                                color = scanColor,
                                start = Offset(0f, sy),
                                end = Offset(size.width, sy),
                                strokeWidth = 1.5f,
                            )
                            sy += 6f
                        }
                    }
                }

                BrowserTheme.MINIMALISM -> {
                    val bg = MaterialTheme.colorScheme.surfaceContainer
                    val line = MaterialTheme.colorScheme.outline
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(color = bg)
                        drawLine(
                            color = line,
                            start = Offset(size.width * 0.72f, 0f),
                            end = Offset(size.width * 0.72f, size.height),
                            strokeWidth = 1f,
                        )
                        drawLine(
                            color = line,
                            start = Offset(0f, size.height * 0.56f),
                            end = Offset(size.width, size.height * 0.56f),
                            strokeWidth = 1f,
                        )
                    }
                }

                BrowserTheme.ELEGANCE -> {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val bgBrush = if (isDark) {
                            Brush.linearGradient(
                                colors = listOf(
                                    EleganceDarkBg,
                                    Color(0xFF1F1722),
                                    Color(0xFF281F1A),
                                ),
                                start = Offset.Zero,
                                end = Offset(size.width, size.height),
                            )
                        } else {
                            Brush.linearGradient(
                                colors = listOf(
                                    EleganceIvory,
                                    Color(0xFFF3E9D7),
                                    Color(0xFFECE0C8),
                                ),
                                start = Offset.Zero,
                                end = Offset(size.width, size.height),
                            )
                        }
                        drawRect(brush = bgBrush)

                        val goldLine = (if (isDark) EleganceChampagneGold else EleganceBurnishedGold)
                            .copy(alpha = if (isDark) 0.25f else 0.22f)
                        val center = Offset(size.width * 0.88f, size.height * 0.5f)
                        listOf(0.45f, 0.72f, 0.98f).forEach { factor ->
                            drawCircle(
                                color = goldLine,
                                radius = size.height * factor,
                                center = center,
                                style = Stroke(width = 1.2.dp.toPx()),
                            )
                        }
                        if (isDark) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        EleganceRoseGold.copy(alpha = 0.14f),
                                        Color.Transparent,
                                    ),
                                    center = Offset(size.width * 0.15f, size.height * 0.2f),
                                    radius = size.height * 0.7f,
                                ),
                                radius = size.height * 0.7f,
                                center = Offset(size.width * 0.15f, size.height * 0.2f),
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(if (theme == BrowserTheme.RETRO) RoundedCornerShape(1.dp) else CircleShape)
                                .background(accentColor),
                        )
                        Text(
                            text = if (isIncognito) {
                                stringResource(R.string.incognito_banner)
                            } else {
                                theme.tagline
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = accentColor,
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(
                            if (theme == BrowserTheme.RETRO) 4.dp else 20.dp,
                        ),
                        color = if (useDarkHeroText) {
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                        } else {
                            Color.Black.copy(alpha = 0.52f)
                        },
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(if (theme == BrowserTheme.RETRO) 4.dp else 20.dp))
                            .clickable(onClick = onToggleIncognito)
                            .testTag("start_incognito_toggle"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VisibilityOff,
                                contentDescription = "Toggle incognito",
                                tint = accentColor,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = if (isIncognito) "Standard" else "Incognito",
                                style = MaterialTheme.typography.labelLarge,
                                color = titleColor,
                            )
                        }
                    }
                }

                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.displayLarge,
                        color = titleColor,
                    )
                    Text(
                        text = if (isIncognito) {
                            stringResource(R.string.incognito_description)
                        } else {
                            "Zero-clutter Chromium browsing with active ad & tracker defense"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = subtitleColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun TelemetryMetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val extras = LocalNetComThemeExtras.current
    val tileShape = RoundedCornerShape((extras.cardCornerRadius - 4.dp).coerceAtLeast(3.dp))
    Surface(
        shape = tileShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(extras.borderWidth, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SpeedDialTile(
    title: String,
    badge: String,
    isBookmark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = LocalNetComThemeExtras.current
    val tileShape = RoundedCornerShape(extras.pillCornerRadius)
    val badgeShape = RoundedCornerShape((extras.pillCornerRadius - 4.dp).coerceAtLeast(3.dp))

    Surface(
        shape = tileShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(extras.borderWidth, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(tileShape)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(badgeShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                if (isBookmark) {
                    Icon(
                        imageVector = Icons.Filled.Bookmark,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                } else {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
