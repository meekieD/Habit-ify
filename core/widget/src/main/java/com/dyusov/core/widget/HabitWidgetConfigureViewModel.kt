package com.dyusov.core.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dyusov.core.common.utils.onSuccess
import com.dyusov.core.domain.habit.GetAllHabitsUseCase
import com.dyusov.core.model.Habit
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HabitWidgetConfigureViewModel @Inject constructor(
    private val getAllHabitsUseCase: GetAllHabitsUseCase,
    @param:ApplicationContext private val context: Context,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val appWidgetId: Int = savedStateHandle[AppWidgetManager.EXTRA_APPWIDGET_ID]
        ?: AppWidgetManager.INVALID_APPWIDGET_ID

    private val _uiState = MutableStateFlow<WidgetConfigUiState>(WidgetConfigUiState.Loading)
    val uiState: StateFlow<WidgetConfigUiState> = _uiState.asStateFlow()

    private val _eventChannel = Channel<WidgetConfigEvent>(Channel.BUFFERED)
    val events = _eventChannel.receiveAsFlow()

    init {
        loadHabits()
    }

    private fun loadHabits() {
        viewModelScope.launch {
            getAllHabitsUseCase().onSuccess { habits ->
                _uiState.value = WidgetConfigUiState.Success(habits)
            }
        }
    }

    fun onHabitSelected(habitId: Long) {
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            return
        }

        viewModelScope.launch {
            val glanceId = GlanceAppWidgetManager(context).getGlanceIdBy(appWidgetId)

            updateAppWidgetState(context, glanceId) { prefs ->
                prefs[HabitWidget.HABIT_ID_KEY] = habitId
            }

            HabitWidget().update(context, glanceId)
            _eventChannel.send(WidgetConfigEvent.FinishWithSuccess(appWidgetId))
        }
    }
}

sealed interface WidgetConfigUiState {
    data object Loading : WidgetConfigUiState
    data class Success(val habits: List<Habit>) : WidgetConfigUiState
}

sealed interface WidgetConfigEvent {
    data class FinishWithSuccess(val appWidgetId: Int) : WidgetConfigEvent
}