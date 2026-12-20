package io.github.winneryuriy.mailmanager

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.annotation.StringRes
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.winneryuriy.mailmanager.core.MailManagerCore
import io.github.winneryuriy.mailmanager.locale.AppLanguage
import io.github.winneryuriy.mailmanager.locale.LocaleController
import io.github.winneryuriy.mailmanager.ui.theme.MailManagerTheme
import io.github.winneryuriy.mailmanager.ui.theme.StatusError
import io.github.winneryuriy.mailmanager.ui.theme.StatusOk
import io.github.winneryuriy.mailmanager.ui.theme.StatusWarning
import io.github.winneryuriy.mailmanager.ui.theme.ThemeMode
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

// AppCompatActivity потрібна для перемикання мови на Android 10–12 (TASK-01.06).
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var mode by rememberSaveable { mutableStateOf(ThemeMode.System) }
            MailManagerTheme(mode) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    StartScreen(
                        mode = mode,
                        onModeChange = { mode = it },
                        language = LocaleController.current(),
                        onLanguageChange = LocaleController::apply,
                    )
                }
            }
        }
    }
}

@Composable
private fun StartScreen(
    mode: ThemeMode,
    onModeChange: (ThemeMode) -> Unit,
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
) {
    val locale = LocalConfiguration.current.locales[0]
    val today = LocalDate.now().format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(locale))
    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
        val maxAccounts = MailManagerCore.MAX_ACCOUNTS
        Text(
            pluralStringResource(R.plurals.start_subtitle, maxAccounts, maxAccounts),
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(stringResource(R.string.today, today), style = MaterialTheme.typography.bodyMedium)
        Text(
            stringResource(R.string.start_stage),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
        )

        ChoiceRow(
            title = R.string.theme_title,
            options = listOf(
                ThemeMode.System to R.string.theme_system,
                ThemeMode.Light to R.string.theme_light,
                ThemeMode.Dark to R.string.theme_dark,
            ),
            selected = mode,
            onSelect = onModeChange,
        )

        ChoiceRow(
            title = R.string.language_title,
            options = listOf(
                AppLanguage.System to R.string.language_system,
                AppLanguage.Ukrainian to R.string.language_ukrainian,
                AppLanguage.English to R.string.language_english,
            ),
            selected = language,
            onSelect = { if (it != language) onLanguageChange(it) },
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.sample_card_title), style = MaterialTheme.typography.titleMedium)
                StatusRow(StatusOk, stringResource(R.string.status_ok))
                StatusRow(StatusWarning, stringResource(R.string.status_warning))
                StatusRow(StatusError, stringResource(R.string.status_error))
            }
        }
    }
}

/** Заголовок і ряд сегментованих кнопок для вибору одного з варіантів. */
@Composable
private fun <T> ChoiceRow(
    @StringRes title: Int,
    options: List<Pair<T, Int>>,
    selected: T,
    onSelect: (T) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, (option, label) ->
                SegmentedButton(
                    selected = selected == option,
                    onClick = { onSelect(option) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                ) { Text(stringResource(label)) }
            }
        }
    }
}

@Composable
private fun StatusRow(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(12.dp).background(color, CircleShape))
        Spacer(modifier = Modifier.size(12.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}
