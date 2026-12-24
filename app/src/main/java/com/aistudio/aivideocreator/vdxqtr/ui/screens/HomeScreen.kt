package com.aistudio.aivideocreator.vdxqtr.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aistudio.aivideocreator.vdxqtr.R
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeSummary(
    val projectCount: Int,
)

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Error(val message: String) : HomeUiState
    data class Success(val summary: HomeSummary) : HomeUiState
}

private fun interface HomeRepository {
    suspend fun loadSummary(): HomeSummary
}

private class DefaultHomeRepository : HomeRepository {
    override suspend fun loadSummary(): HomeSummary = HomeSummary(projectCount = 0)
}

class HomeViewModel : ViewModel() {
    private val repository: HomeRepository = DefaultHomeRepository()
    private val mutableUiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState = mutableUiState.asStateFlow()

    init {
        load()
    }

    fun retry() {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            mutableUiState.value = HomeUiState.Loading
            try {
                mutableUiState.value = HomeUiState.Success(repository.loadSummary())
            } catch (exception: IOException) {
                mutableUiState.value = HomeUiState.Error(
                    exception.message ?: "حدث خطأ أثناء تحميل بيانات الاستوديو.",
                )
            }
        }
    }
}

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold { contentPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            when (val state = uiState) {
                HomeUiState.Loading -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        CircularProgressIndicator()
                        Text(stringResource(R.string.home_loading))
                    }
                }

                is HomeUiState.Error -> {
                    HomeMessageCard(
                        title = stringResource(R.string.home_error_title),
                        message = state.message,
                        actionLabel = stringResource(R.string.home_retry),
                        onAction = viewModel::retry,
                    )
                }

                is HomeUiState.Success -> {
                    HomeMessageCard(
                        title = stringResource(R.string.home_title),
                        message = stringResource(
                            R.string.home_ready_message,
                            state.summary.projectCount,
                        ),
                        actionLabel = null,
                        onAction = null,
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeMessageCard(
    title: String,
    message: String,
    actionLabel: String?,
    onAction: (() -> Unit)?,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(title, style = MaterialTheme.typography.headlineSmall)
            Text(message, style = MaterialTheme.typography.bodyLarge)
            if (actionLabel != null && onAction != null) {
                Button(onClick = onAction) {
                    Text(actionLabel)
                }
            }
        }
    }
}
