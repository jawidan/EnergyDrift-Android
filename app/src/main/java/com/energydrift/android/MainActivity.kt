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
import com.energydrift.android.ui.theme.EnergyDriftAndroidTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    // Scenario list for the current branch. `main` carries no library under test.
    private val scenarios: List<TestScenario> = listOf(IdleBaselineScenario())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        enableEdgeToEdge()

        val settingsStore = SettingsStore(applicationContext)

        setContent {
            EnergyDriftAndroidTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    HarnessScreen(
                        scenarios = scenarios,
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
    scenarios: List<TestScenario>,
    settingsStore: SettingsStore,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedScenario by remember { mutableStateOf(scenarios.first()) }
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
        scenarios.forEach { scenario ->
            Row {
                RadioButton(
                    selected = selectedScenario.scenarioName == scenario.scenarioName,
                    onClick = { selectedScenario = scenario },
                    enabled = !isRunning
                )
                Text(scenario.scenarioName)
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
                isRunning = true
                progressText = "0/$iterations"
                doneMessage = ""
                scope.launch {
                    val logger = ResultsLogger(
                        context = context,
                        library = selectedScenario.libraryName,
                        version = selectedScenario.libraryVersion
                    )
                    TestRunner(context).run(
                        scenario = selectedScenario,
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
