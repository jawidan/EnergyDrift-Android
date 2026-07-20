package com.energydrift.android

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.energydrift.android.core.ResultsLogger
import com.energydrift.android.core.TestRunner
import com.energydrift.android.core.TestScenario
import com.energydrift.android.scenarios.IdleBaselineScenario
import com.energydrift.android.scenarios.networking.ConcurrentGetScenario
import com.energydrift.android.scenarios.networking.ImageDownloadScenario
import com.energydrift.android.scenarios.networking.PostBatchScenario
import com.energydrift.android.scenarios.networking.SequentialGetLargeScenario
import com.energydrift.android.scenarios.networking.SequentialGetSmallScenario
import com.energydrift.android.ui.theme.EnergyDriftAndroidTheme
import kotlinx.coroutines.launch

/** One selectable scenario. Scenarios that call the library under test need the base URL, which
 * is only known once the user has entered it, so construction is deferred to Run-click time. */
private data class ScenarioEntry(val name: String, val create: (baseUrl: String) -> TestScenario)

// Scenario list for the current branch. `main` carries no library under test.
private val SCENARIO_ENTRIES = listOf(
    ScenarioEntry("idle_baseline") { IdleBaselineScenario() },
    ScenarioEntry("sequential_get_small") { baseUrl -> SequentialGetSmallScenario(baseUrl) },
    ScenarioEntry("sequential_get_large") { baseUrl -> SequentialGetLargeScenario(baseUrl) },
    ScenarioEntry("post_batch") { baseUrl -> PostBatchScenario(baseUrl) },
    ScenarioEntry("concurrent_get") { baseUrl -> ConcurrentGetScenario(baseUrl) },
    ScenarioEntry("image_download") { baseUrl -> ImageDownloadScenario(baseUrl) },
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        enableEdgeToEdge()

        val settingsStore = SettingsStore(applicationContext)

        setContent {
            EnergyDriftAndroidTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    HarnessScreen(
                        settingsStore = settingsStore,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
private fun HarnessScreen(
    settingsStore: SettingsStore,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedEntry by remember { mutableStateOf(SCENARIO_ENTRIES.first()) }
    var iterationsText by remember { mutableStateOf("30") }
    var baseUrl by remember { mutableStateOf(settingsStore.baseUrl) }
    var isRunning by remember { mutableStateOf(false) }
    var progressText by remember { mutableStateOf("") }
    var doneMessage by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("EnergyDrift", style = MaterialTheme.typography.headlineSmall)

        Text("Scenario", style = MaterialTheme.typography.titleSmall)
        SCENARIO_ENTRIES.forEach { entry ->
            Row {
                RadioButton(
                    selected = selectedEntry.name == entry.name,
                    onClick = { selectedEntry = entry },
                    enabled = !isRunning
                )
                Text(entry.name)
            }
        }

        TextField(
            value = iterationsText,
            onValueChange = { iterationsText = it },
            enabled = !isRunning,
            label = { Text("Iterations") }
        )

        TextField(
            value = baseUrl,
            onValueChange = {
                baseUrl = it
                settingsStore.baseUrl = it
            },
            enabled = !isRunning,
            label = { Text("Base URL") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            enabled = !isRunning,
            onClick = {
                val iterations = iterationsText.toIntOrNull() ?: 30
                val scenario = selectedEntry.create(baseUrl)
                isRunning = true
                progressText = "0/$iterations"
                doneMessage = ""
                scope.launch {
                    val logger = ResultsLogger(
                        context = context,
                        library = scenario.libraryName,
                        version = scenario.libraryVersion
                    )
                    TestRunner(context).run(
                        scenario = scenario,
                        iterations = iterations,
                        resultsLogger = logger,
                        onProgress = { completed, total -> progressText = "$completed/$total" }
                    )
                    logger.closeSession()
                    doneMessage = "Done — CSV saved: ${logger.fileName}"
                    isRunning = false
                }
            }
        ) {
            Text(if (isRunning) "Running..." else "Run")
        }

        if (progressText.isNotEmpty()) {
            Text(progressText)
        }
        if (doneMessage.isNotEmpty()) {
            Text(doneMessage)
        }
    }
}
