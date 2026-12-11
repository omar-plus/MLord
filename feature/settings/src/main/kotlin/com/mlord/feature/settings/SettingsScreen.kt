package com.mlord.feature.settings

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.FormatColorFill
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mlord.core.designsystem.component.BrandLogo
import com.mlord.core.designsystem.component.GuestAvatar
import com.mlord.core.designsystem.component.SectionHeader
import com.mlord.core.designsystem.component.SettingRow
import com.mlord.core.designsystem.component.SettingSwitchRow
import com.mlord.core.designsystem.component.SettingValueRow
import com.mlord.core.designsystem.theme.MlordSpacing
import com.mlord.domain.model.AppLanguage
import com.mlord.domain.model.AppSettings
import com.mlord.domain.model.FontScale
import com.mlord.domain.model.ReaderBackground
import com.mlord.domain.model.ReadingDirection
import com.mlord.domain.model.ThemeMode

private enum class SettingsDialog {
    LANGUAGE,
    THEME,
    FONT_SIZE,
    READING_DIRECTION,
    READER_BACKGROUND,
    LICENSES,
}

@Composable
fun SettingsRoute(
    versionName: String,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val settings by viewModel.uiState.collectAsStateWithLifecycle()

    SettingsScreen(
        settings = settings,
        versionName = versionName,
        onThemeChange = viewModel::setThemeMode,
        onLanguageChange = viewModel::setLanguage,
        onFontScaleChange = viewModel::setFontScale,
        onReadingDirectionChange = viewModel::setReadingDirection,
        onKeepScreenOnChange = viewModel::setKeepScreenOn,
        onReaderBackgroundChange = viewModel::setReaderBackground,
        onNotificationsChange = viewModel::setNotificationsEnabled,
    )
}

@Composable
private fun SettingsScreen(
    settings: AppSettings,
    versionName: String,
    onThemeChange: (ThemeMode) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onFontScaleChange: (FontScale) -> Unit,
    onReadingDirectionChange: (ReadingDirection) -> Unit,
    onKeepScreenOnChange: (Boolean) -> Unit,
    onReaderBackgroundChange: (ReaderBackground) -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
) {
    var dialog by rememberSaveable { mutableStateOf<SettingsDialog?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = MlordSpacing.lg,
            end = MlordSpacing.lg,
            top = MlordSpacing.lg,
            bottom = MlordSpacing.xxl,
        ),
    ) {
        item(key = "profile") {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                GuestAvatar(size = 86.dp)
                Spacer(Modifier.height(MlordSpacing.md))
                Text(
                    text = stringResource(R.string.set_username),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(MlordSpacing.xxs))
                Text(
                    text = stringResource(R.string.set_display_name),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(MlordSpacing.lg))
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
        }

        item(key = "display_header") {
            SectionHeader(
                title = stringResource(R.string.set_section_display),
                icon = Icons.Outlined.Palette,
            )
        }
        item(key = "language") {
            SettingValueRow(
                title = stringResource(R.string.set_language),
                value = languageLabel(settings.language),
                icon = Icons.Outlined.Language,
                onClick = { dialog = SettingsDialog.LANGUAGE },
            )
        }
        item(key = "theme") {
            SettingValueRow(
                title = stringResource(R.string.set_theme),
                value = themeLabel(settings.themeMode),
                icon = Icons.Outlined.Palette,
                onClick = { dialog = SettingsDialog.THEME },
            )
        }
        item(key = "font") {
            SettingValueRow(
                title = stringResource(R.string.set_font_size),
                value = fontLabel(settings.fontScale),
                icon = Icons.Outlined.TextFields,
                onClick = { dialog = SettingsDialog.FONT_SIZE },
            )
        }

        item(key = "reader_divider") {
            HorizontalDivider(
                modifier = Modifier.padding(top = MlordSpacing.md),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
            )
        }
        item(key = "reader_header") {
            SectionHeader(
                title = stringResource(R.string.set_section_reader),
                icon = Icons.Outlined.LightMode,
            )
        }
        item(key = "direction") {
            SettingValueRow(
                title = stringResource(R.string.set_reading_direction),
                value = if (settings.readingDirection == ReadingDirection.RTL) {
                    stringResource(R.string.set_direction_rtl)
                } else {
                    stringResource(R.string.set_direction_ltr)
                },
                icon = Icons.Outlined.SwapHoriz,
                onClick = { dialog = SettingsDialog.READING_DIRECTION },
            )
        }
        item(key = "keep_awake") {
            SettingSwitchRow(
                title = stringResource(R.string.set_keep_screen_on),
                subtitle = stringResource(R.string.set_keep_screen_on_hint),
                icon = Icons.Outlined.LightMode,
                checked = settings.keepScreenOn,
                onCheckedChange = onKeepScreenOnChange,
            )
        }
        item(key = "reader_bg") {
            SettingValueRow(
                title = stringResource(R.string.set_reader_background),
                value = readerBackgroundLabel(settings.readerBackground),
                icon = Icons.Outlined.FormatColorFill,
                onClick = { dialog = SettingsDialog.READER_BACKGROUND },
            )
        }

        item(key = "notifications_divider") {
            HorizontalDivider(
                modifier = Modifier.padding(top = MlordSpacing.md),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
            )
        }
        item(key = "notifications_header") {
            SectionHeader(
                title = stringResource(R.string.set_section_notifications),
                icon = Icons.Outlined.NotificationsNone,
            )
        }
        item(key = "notifications") {
            SettingSwitchRow(
                title = stringResource(R.string.set_new_chapters),
                subtitle = stringResource(R.string.set_new_chapters_hint),
                icon = Icons.Outlined.NotificationsNone,
                checked = settings.notificationsEnabled,
                onCheckedChange = onNotificationsChange,
            )
        }

        item(key = "sources_divider") {
            HorizontalDivider(
                modifier = Modifier.padding(top = MlordSpacing.md),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
            )
        }
        item(key = "sources_header") {
            SectionHeader(
                title = stringResource(R.string.set_section_sources),
                icon = Icons.Outlined.Storage,
            )
        }
        item(key = "sources_repos") {
            SettingRow(
                title = stringResource(R.string.set_repositories),
                subtitle = stringResource(R.string.set_repositories_empty),
                icon = Icons.Outlined.Storage,
            )
        }
        item(key = "sources_installed") {
            SettingRow(
                title = stringResource(R.string.set_extensions_installed),
                subtitle = stringResource(R.string.set_extensions_installed_value, 0),
                icon = Icons.Outlined.Extension,
            )
        }
        item(key = "sources_available") {
            SettingRow(
                title = stringResource(R.string.set_extensions_available),
                subtitle = stringResource(R.string.set_extensions_available_value, 0),
                icon = Icons.Outlined.Extension,
            )
        }
        item(key = "sources_note") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = MlordSpacing.sm)
                    .background(
                        MaterialTheme.colorScheme.surfaceContainerLow,
                        RoundedCornerShape(MlordSpacing.md),
                    )
                    .padding(MlordSpacing.lg),
            ) {
                Text(
                    text = stringResource(R.string.set_sources_empty_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Start,
                )
            }
        }

        item(key = "about_divider") {
            HorizontalDivider(
                modifier = Modifier.padding(top = MlordSpacing.md),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
            )
        }
        item(key = "about_header") {
            SectionHeader(
                title = stringResource(R.string.set_section_about),
                icon = Icons.Outlined.Info,
            )
        }
        item(key = "about_logo") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = MlordSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start,
            ) {
                BrandLogo(modifier = Modifier.size(44.dp))
                Spacer(Modifier.size(MlordSpacing.md))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.set_app_summary),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        item(key = "version") {
            SettingValueRow(
                title = stringResource(R.string.set_version),
                value = versionName,
                icon = Icons.Outlined.Info,
                onClick = {},
            )
        }
        item(key = "licenses") {
            SettingRow(
                title = stringResource(R.string.set_licenses),
                icon = Icons.Outlined.Info,
                onClick = { dialog = SettingsDialog.LICENSES },
            )
        }
    }

    when (dialog) {
        SettingsDialog.LANGUAGE -> OptionDialog(
            title = stringResource(R.string.set_language),
            options = listOf(
                AppLanguage.ARABIC to stringResource(R.string.lang_arabic),
                AppLanguage.ENGLISH to stringResource(R.string.lang_english),
            ),
            selected = settings.language,
            onSelect = onLanguageChange,
            onDismiss = { dialog = null },
        )

        SettingsDialog.THEME -> OptionDialog(
            title = stringResource(R.string.set_theme),
            options = listOf(
                ThemeMode.SYSTEM to stringResource(R.string.theme_system),
                ThemeMode.LIGHT to stringResource(R.string.theme_light),
                ThemeMode.DARK to stringResource(R.string.theme_dark),
                ThemeMode.BLACK to stringResource(R.string.theme_black),
            ),
            selected = settings.themeMode,
            onSelect = onThemeChange,
            onDismiss = { dialog = null },
        )

        SettingsDialog.FONT_SIZE -> OptionDialog(
            title = stringResource(R.string.set_font_size),
            options = listOf(
                FontScale.SMALL to stringResource(R.string.font_small),
                FontScale.NORMAL to stringResource(R.string.font_normal),
                FontScale.LARGE to stringResource(R.string.font_large),
                FontScale.EXTRA_LARGE to stringResource(R.string.font_xlarge),
            ),
            selected = settings.fontScale,
            onSelect = onFontScaleChange,
            onDismiss = { dialog = null },
        )

        SettingsDialog.READING_DIRECTION -> OptionDialog(
            title = stringResource(R.string.set_reading_direction),
            options = listOf(
                ReadingDirection.RTL to stringResource(R.string.set_direction_rtl),
                ReadingDirection.LTR to stringResource(R.string.set_direction_ltr),
            ),
            selected = settings.readingDirection,
            onSelect = onReadingDirectionChange,
            onDismiss = { dialog = null },
        )

        SettingsDialog.READER_BACKGROUND -> OptionDialog(
            title = stringResource(R.string.set_reader_background),
            options = listOf(
                ReaderBackground.PAPER to stringResource(R.string.reader_bg_paper),
                ReaderBackground.SEPIA to stringResource(R.string.reader_bg_sepia),
                ReaderBackground.DARK to stringResource(R.string.reader_bg_dark),
                ReaderBackground.BLACK to stringResource(R.string.reader_bg_black),
            ),
            selected = settings.readerBackground,
            onSelect = onReaderBackgroundChange,
            onDismiss = { dialog = null },
        )

        SettingsDialog.LICENSES -> AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text(stringResource(R.string.set_licenses)) },
            text = {
                Text(
                    text = stringResource(R.string.set_licenses_body),
                    style = MaterialTheme.typography.bodySmall,
                )
            },
            confirmButton = {
                TextButton(onClick = { dialog = null }) {
                    Text(stringResource(R.string.set_close))
                }
            },
        )

        null -> Unit
    }
}

@Composable
private fun <T> OptionDialog(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                options.forEach { (value, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelect(value)
                                onDismiss()
                            }
                            .padding(vertical = MlordSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = value == selected, onClick = null)
                        Spacer(Modifier.size(MlordSpacing.sm))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.set_close))
            }
        },
    )
}

@Composable
private fun languageLabel(language: AppLanguage): String = when (language) {
    AppLanguage.ARABIC -> stringResource(R.string.lang_arabic)
    AppLanguage.ENGLISH -> stringResource(R.string.lang_english)
}

@Composable
private fun themeLabel(mode: ThemeMode): String = when (mode) {
    ThemeMode.SYSTEM -> stringResource(R.string.theme_system)
    ThemeMode.LIGHT -> stringResource(R.string.theme_light)
    ThemeMode.DARK -> stringResource(R.string.theme_dark)
    ThemeMode.BLACK -> stringResource(R.string.theme_black)
}

@Composable
private fun fontLabel(scale: FontScale): String = when (scale) {
    FontScale.SMALL -> stringResource(R.string.font_small)
    FontScale.NORMAL -> stringResource(R.string.font_normal)
    FontScale.LARGE -> stringResource(R.string.font_large)
    FontScale.EXTRA_LARGE -> stringResource(R.string.font_xlarge)
}

@Composable
private fun readerBackgroundLabel(background: ReaderBackground): String = when (background) {
    ReaderBackground.PAPER -> stringResource(R.string.reader_bg_paper)
    ReaderBackground.SEPIA -> stringResource(R.string.reader_bg_sepia)
    ReaderBackground.DARK -> stringResource(R.string.reader_bg_dark)
    ReaderBackground.BLACK -> stringResource(R.string.reader_bg_black)
}
