package com.probabilitylab.app.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.probabilitylab.app.core.design.LabIcons
import com.probabilitylab.app.core.design.LabType
import com.probabilitylab.app.core.design.LocalPalette
import com.probabilitylab.app.core.design.Radii
import com.probabilitylab.app.core.design.Spacing
import com.probabilitylab.app.core.window.navigationRailWidth
import com.probabilitylab.app.core.window.LocalWindowInfo
import com.probabilitylab.app.core.window.WindowWidthClass

data class NavigationItem(val route: String, val label: String, val icon: ImageVector)

val navigationItems = listOf(
    NavigationItem(Routes.HOME, "首页", LabIcons.Target),
    NavigationItem(Routes.LAB, "实验室", LabIcons.Flask),
    NavigationItem(Routes.ANALYTICS, "数据分析", LabIcons.Chart),
    NavigationItem(Routes.SETTINGS, "设置", Icons.Filled.Settings)
)

@Composable
fun LabBottomNavigation(currentRoute: String, onNavigate: (String) -> Unit) {
    val palette = LocalPalette.current
    Surface(color = palette.background.copy(alpha = 0.97f), tonalElevation = 0.dp) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding()) {
            HorizontalDivider(color = palette.border.copy(alpha = 0.8f), thickness = 1.dp)
            Row(
                Modifier.fillMaxWidth().height(66.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                navigationItems.forEach { item ->
                    val selected = item.route == currentRoute
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable { if (!selected) onNavigate(item.route) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            Modifier
                                .clip(Radii.pillShape)
                                .background(if (selected) palette.accentSoft else androidx.compose.ui.graphics.Color.Transparent)
                                .padding(horizontal = 14.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                item.icon,
                                contentDescription = item.label,
                                tint = if (selected) palette.accent else palette.textTertiary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            item.label,
                            style = LabType.Label,
                            color = if (selected) palette.textPrimary else palette.textTertiary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LabSideNavigation(currentRoute: String, onNavigate: (String) -> Unit) {
    val palette = LocalPalette.current
    val info = LocalWindowInfo.current
    val expanded = info.widthClass == WindowWidthClass.EXPANDED
    Surface(
        modifier = Modifier
            .width(navigationRailWidth(info.width))
            .fillMaxHeight(),
        color = palette.background.copy(alpha = 0.78f),
        tonalElevation = 0.dp
    ) {
        Column(
            Modifier
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = if (expanded) Spacing.lg else 10.dp, vertical = 18.dp),
            horizontalAlignment = if (expanded) Alignment.Start else Alignment.CenterHorizontally
        ) {
            if (expanded) {
                Text("PROBABILITY", style = LabType.Label, color = palette.accent)
                Text("LAB", style = LabType.Title, color = palette.textPrimary)
                Spacer(Modifier.height(22.dp))
            } else {
                Box(
                    Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(palette.accentSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Text("P", style = LabType.NumberLarge, color = palette.accent)
                }
                Spacer(Modifier.height(22.dp))
            }
            navigationItems.forEach { item ->
                val selected = item.route == currentRoute
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .clip(Radii.small)
                        .background(if (selected) palette.accentSoft else androidx.compose.ui.graphics.Color.Transparent)
                        .clickable { if (!selected) onNavigate(item.route) }
                        .padding(horizontal = if (expanded) 12.dp else 0.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = if (expanded) Arrangement.Start else Arrangement.Center
                ) {
                    Icon(
                        item.icon,
                        contentDescription = item.label,
                        tint = if (selected) palette.accent else palette.textTertiary,
                        modifier = Modifier.size(19.dp)
                    )
                    if (expanded) {
                        Spacer(Modifier.width(12.dp))
                        Text(
                            item.label,
                            style = LabType.Body,
                            color = if (selected) palette.textPrimary else palette.textSecondary
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
            Spacer(Modifier.weight(1f))
            if (expanded) {
                Text(
                    "离线 · 无账号 · 无网络权限",
                    style = LabType.Caption,
                    color = palette.textTertiary
                )
            }
        }
    }
}

/** 供详情页使用的返回式标题区。 */
@Composable
fun BackHeader(title: String, subtitle: String, onBack: () -> Unit) {
    val palette = LocalPalette.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(palette.surfaceCard)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "返回",
                tint = palette.textPrimary,
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = LabType.Title, color = palette.textPrimary)
            Text(subtitle, style = LabType.Caption, color = palette.textSecondary)
        }
    }
}
