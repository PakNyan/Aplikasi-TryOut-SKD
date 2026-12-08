package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.UnfoldLess
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.PetaJadwalModuleData
import com.example.data.local.TiuModuleData
import com.example.data.local.TkpModuleData
import com.example.data.local.TwkModuleData
import com.example.model.ModuleSubtesTab
import com.example.model.SectionType
import com.example.model.StudyBlock
import com.example.model.StudySection
import com.example.model.ThemeMode
import com.example.ui.components.CatMainBottomBar
import com.example.ui.components.CatOfficialTopBar
import com.example.ui.components.MainNavTab
import com.example.ui.components.StudyBlockView
import com.example.ui.components.ThemeToggleIconButton
import com.example.ui.theme.CatGold
import com.example.ui.theme.CatNavy
import com.example.ui.theme.LocalCatColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModulBelajarScreen(
  themeMode: ThemeMode,
  checkedItemIds: Set<String>,
  onToggleTheme: () -> Unit,
  onToggleChecklist: (String) -> Unit,
  onStartSubtopicPractice: (SectionType, String) -> Unit,
  onOpenAiTutorWithTopic: (String) -> Unit,
  onNavigateTab: (MainNavTab) -> Unit,
) {
  var selectedTab by remember { mutableStateOf(ModuleSubtesTab.PETA_SKD) }
  var searchVisible by remember { mutableStateOf(false) }
  var searchQuery by remember { mutableStateOf("") }

  val expandedMap =
    remember {
      mutableStateMapOf<String, Boolean>().apply {
        put("peta_0_1", true)
        put("peta_0_2", true)
        put("twk_1_1", true)
        put("tiu_2_1", true)
        put("tkp_3_1", true)
        put("jadwal_4_1", true)
      }
    }

  val allSectionsForTab =
    remember(selectedTab) {
      when (selectedTab) {
        ModuleSubtesTab.PETA_SKD -> PetaJadwalModuleData.petaSections
        ModuleSubtesTab.TWK -> TwkModuleData.sections
        ModuleSubtesTab.TIU -> TiuModuleData.sections
        ModuleSubtesTab.TKP -> TkpModuleData.sections
        ModuleSubtesTab.JADWAL_30 -> PetaJadwalModuleData.jadwalSections
      }
    }

  val filteredSections =
    remember(allSectionsForTab, searchQuery) {
      val q = searchQuery.trim().lowercase()
      if (q.isEmpty()) allSectionsForTab
      else allSectionsForTab.filter { section -> sectionMatchesQuery(section, q) }
    }

  val catColors = LocalCatColors.current
  val tabAccentColor =
    when (selectedTab) {
      ModuleSubtesTab.PETA_SKD -> MaterialTheme.colorScheme.primary
      ModuleSubtesTab.TWK -> catColors.twkAccent
      ModuleSubtesTab.TIU -> catColors.tiuAccent
      ModuleSubtesTab.TKP -> catColors.tkpAccent
      ModuleSubtesTab.JADWAL_30 -> CatGold
    }

  Scaffold(
    topBar = {
      CatOfficialTopBar(
        title = "Modul Belajar",
        subtitle = "Ringkasan Materi SKD 2026 per Subtes",
        themeMode = themeMode,
        actions = {
          IconButton(
            onClick = {
              searchVisible = !searchVisible
              if (!searchVisible) searchQuery = ""
            },
            modifier = Modifier.testTag("modul_search_button"),
          ) {
            Icon(
              imageVector = if (searchVisible) Icons.Outlined.Close else Icons.Outlined.Search,
              contentDescription = if (searchVisible) "Tutup pencarian" else "Cari materi modul",
            )
          }
          ThemeToggleIconButton(
            themeMode = themeMode,
            onToggle = onToggleTheme,
            tintWhite = true,
          )
        },
      )
    },
    bottomBar = {
      CatMainBottomBar(
        currentTab = MainNavTab.MODUL,
        onSelectTab = onNavigateTab,
      )
    },
  ) { innerPadding ->
    Box(
      contentAlignment = Alignment.TopCenter,
      modifier = Modifier.fillMaxSize().padding(innerPadding),
    ) {
      Column(modifier = Modifier.widthIn(max = 720.dp).fillMaxSize()) {
        SecondaryScrollableTabRow(
          selectedTabIndex = ModuleSubtesTab.entries.indexOf(selectedTab),
          edgePadding = 12.dp,
          containerColor = MaterialTheme.colorScheme.surface,
        ) {
          ModuleSubtesTab.entries.forEach { tab ->
            val isSelected = selectedTab == tab
            Tab(
              selected = isSelected,
              onClick = { selectedTab = tab },
              text = {
                Text(
                  text = tab.label,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                  maxLines = 1,
                )
              },
              modifier = Modifier.testTag("modul_tab_${tab.code}"),
            )
          }
        }

        AnimatedVisibility(visible = searchVisible) {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            singleLine = true,
            placeholder = { Text("Cari kata kunci di ${selectedTab.label} (mis. pasal, silogisme)...") },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            trailingIcon = {
              if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { searchQuery = "" }) {
                  Icon(Icons.Outlined.Close, contentDescription = "Bersihkan pencarian")
                }
              }
            },
            shape = RoundedCornerShape(12.dp),
            modifier =
              Modifier.fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("modul_search_input"),
          )
        }

        val allExpanded = filteredSections.isNotEmpty() && filteredSections.all { expandedMap[it.id] == true }

        LazyColumn(
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.fillMaxSize(),
        ) {
          item(key = "header_${selectedTab.code}") {
            ModuleChapterBanner(
              tab = selectedTab,
              accentColor = tabAccentColor,
              allExpanded = allExpanded,
              onToggleExpandAll = {
                val target = !allExpanded
                filteredSections.forEach { expandedMap[it.id] = target }
              },
            )
          }

          if (filteredSections.isEmpty()) {
            item(key = "empty_search") {
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  modifier = Modifier.padding(24.dp),
                ) {
                  Text(
                    text = "Tidak ditemukan di tab ${selectedTab.label}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = "Coba kata kunci lain atau pilih subtes lain di atas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          } else {
            items(filteredSections, key = { it.id }) { section ->
              val isExpanded = searchQuery.isNotBlank() || (expandedMap[section.id] == true)
              StudySectionCard(
                section = section,
                accentColor = tabAccentColor,
                expanded = isExpanded,
                checkedItemIds = checkedItemIds,
                onToggleExpand = {
                  expandedMap[section.id] = !(expandedMap[section.id] == true)
                },
                onToggleChecklist = onToggleChecklist,
                onStartPractice = { shortcut ->
                  shortcut.subtopic?.let { onStartSubtopicPractice(shortcut.section, it) }
                },
                onAskAi = {
                  onOpenAiTutorWithTopic(
                    "Jelaskan secara ringkas dan beri contoh soal untuk materi ${selectedTab.label} - ${section.title}."
                  )
                },
              )
            }
          }

          item { Spacer(modifier = Modifier.height(8.dp)) }
        }
      }
    }
  }
}

@Composable
private fun ModuleChapterBanner(
  tab: ModuleSubtesTab,
  accentColor: Color,
  allExpanded: Boolean,
  onToggleExpandAll: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = accentColor.copy(alpha = 0.14f),
        ) {
          Text(
            text = tab.label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = accentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
        TextButton(
          onClick = onToggleExpandAll,
          modifier = Modifier.testTag("modul_expand_all_button"),
        ) {
          Icon(
            imageVector = if (allExpanded) Icons.Rounded.UnfoldLess else Icons.Rounded.UnfoldMore,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(if (allExpanded) "Tutup Semua" else "Buka Semua")
        }
      }
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = tab.title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = tab.subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun StudySectionCard(
  section: StudySection,
  accentColor: Color,
  expanded: Boolean,
  checkedItemIds: Set<String>,
  onToggleExpand: () -> Unit,
  onToggleChecklist: (String) -> Unit,
  onStartPractice: (com.example.model.PracticeShortcut) -> Unit,
  onAskAi: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = 1.dp,
        color =
          if (expanded) accentColor.copy(alpha = 0.5f)
          else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
      ),
    modifier = Modifier.fillMaxWidth().testTag("modul_section_${section.id}"),
  ) {
    Column {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
          Modifier.fillMaxWidth()
            .clickable { onToggleExpand() }
            .padding(horizontal = 14.dp, vertical = 14.dp),
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier.clip(RoundedCornerShape(10.dp))
              .background(if (expanded) CatNavy else accentColor.copy(alpha = 0.14f))
              .padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
          Text(
            text = section.numberBadge,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (expanded) Color.White else accentColor,
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = section.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = section.summary,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = if (expanded) 3 else 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
          imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
          contentDescription = if (expanded) "Tutup bagian" else "Buka bagian",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      AnimatedVisibility(visible = expanded) {
        Column(
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
        ) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

          section.blocks.forEach { block ->
            StudyBlockView(
              block = block,
              accentColor = accentColor,
              checkedItemIds = checkedItemIds,
              onToggleChecklist = onToggleChecklist,
            )
          }

          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
          ) {
            section.practiceShortcut?.let { shortcut ->
              FilledTonalButton(
                onClick = { onStartPractice(shortcut) },
                modifier = Modifier.weight(1f).height(44.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.PlayArrow,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = shortcut.buttonLabel,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
            OutlinedButton(
              onClick = onAskAi,
              modifier =
                if (section.practiceShortcut == null) Modifier.fillMaxWidth().height(44.dp)
                else Modifier.height(44.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text("Tanya AI")
            }
          }
        }
      }
    }
  }
}

private fun sectionMatchesQuery(section: StudySection, query: String): Boolean {
  if (section.title.lowercase().contains(query) || section.summary.lowercase().contains(query)) {
    return true
  }
  return section.blocks.any { block ->
    when (block) {
      is StudyBlock.Subheading -> block.text.lowercase().contains(query)
      is StudyBlock.Paragraph -> block.text.lowercase().contains(query)
      is StudyBlock.BulletList -> block.items.any { it.lowercase().contains(query) }
      is StudyBlock.Callout ->
        block.title.lowercase().contains(query) || block.body.lowercase().contains(query)
      is StudyBlock.Table ->
        block.headers.any { it.lowercase().contains(query) } ||
          block.rows.any { row -> row.any { it.lowercase().contains(query) } }
      is StudyBlock.Checklist -> block.items.any { it.label.lowercase().contains(query) }
    }
  }
}
