package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ThemeMode
import com.example.ui.theme.CatGoldBright
import com.example.ui.theme.CatNavy
import com.example.ui.theme.DarkSurface

enum class MainNavTab(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
) {
  BERANDA(
    route = "home",
    label = "Beranda",
    selectedIcon = Icons.Rounded.Home,
    unselectedIcon = Icons.Outlined.Home,
    testTag = "bottom_nav_beranda",
  ),
  MODUL(
    route = "modul",
    label = "Modul",
    selectedIcon = Icons.Rounded.AutoStories,
    unselectedIcon = Icons.Outlined.AutoStories,
    testTag = "bottom_nav_modul",
  ),
  MATERI(
    route = "materi",
    label = "Materi",
    selectedIcon = Icons.Rounded.MenuBook,
    unselectedIcon = Icons.Outlined.MenuBook,
    testTag = "bottom_nav_materi",
  ),
  RIWAYAT(
    route = "history",
    label = "Riwayat",
    selectedIcon = Icons.Rounded.Assessment,
    unselectedIcon = Icons.Outlined.Assessment,
    testTag = "bottom_nav_riwayat",
  ),
  TUTOR_AI(
    route = "ai_tutor",
    label = "Tutor AI",
    selectedIcon = Icons.Rounded.AutoAwesome,
    unselectedIcon = Icons.Outlined.AutoAwesome,
    testTag = "bottom_nav_ai_tutor",
  ),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatOfficialTopBar(
  title: String,
  subtitle: String? = null,
  themeMode: ThemeMode,
  actions: @Composable RowScope.() -> Unit = {},
) {
  val containerColor = if (themeMode == ThemeMode.DARK) DarkSurface else CatNavy
  val contentColor = Color.White

  TopAppBar(
    title = {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color.White.copy(alpha = 0.14f),
          modifier = Modifier.size(38.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.Shield,
              contentDescription = null,
              tint = CatGoldBright,
              modifier = Modifier.size(21.dp),
            )
          }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
          Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (!subtitle.isNullOrBlank()) {
            Text(
              text = subtitle,
              style = MaterialTheme.typography.labelSmall,
              color = contentColor.copy(alpha = 0.82f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    },
    actions = actions,
    colors =
      TopAppBarDefaults.topAppBarColors(
        containerColor = containerColor,
        scrolledContainerColor = containerColor,
        titleContentColor = contentColor,
        actionIconContentColor = contentColor,
        navigationIconContentColor = contentColor,
      ),
  )
}

@Composable
fun CatMainBottomBar(
  currentTab: MainNavTab,
  onSelectTab: (MainNavTab) -> Unit,
) {
  Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    NavigationBar(
      containerColor = MaterialTheme.colorScheme.surface,
      tonalElevation = 0.dp,
      windowInsets = WindowInsets.navigationBars,
    ) {
      MainNavTab.entries.forEach { tab ->
        val selected = currentTab == tab
        NavigationBarItem(
          selected = selected,
          onClick = { if (!selected) onSelectTab(tab) },
          icon = {
            Icon(
              imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
              contentDescription = tab.label,
            )
          },
          label = {
            Text(
              text = tab.label,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
          colors =
            NavigationBarItemDefaults.colors(
              selectedIconColor = MaterialTheme.colorScheme.primary,
              selectedTextColor = MaterialTheme.colorScheme.primary,
              indicatorColor = MaterialTheme.colorScheme.primaryContainer,
              unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
              unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
          modifier = Modifier.testTag(tab.testTag),
        )
      }
    }
  }
}
