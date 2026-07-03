package com.manalejandro.alzgame.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.manalejandro.alzgame.data.GameRepository
import com.manalejandro.alzgame.data.models.DailyReport
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class ReportViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(application.applicationContext)

    private val _dailyReport = MutableStateFlow<DailyReport?>(null)
    val dailyReport: StateFlow<DailyReport?> = _dailyReport.asStateFlow()

    private val _weeklyReports = MutableStateFlow<List<DailyReport>>(emptyList())
    val weeklyReports: StateFlow<List<DailyReport>> = _weeklyReports.asStateFlow()

    private val _monthlyReports = MutableStateFlow<List<DailyReport>>(emptyList())
    val monthlyReports: StateFlow<List<DailyReport>> = _monthlyReports.asStateFlow()

    init {
        loadReports()
    }

    fun loadReports() {
        viewModelScope.launch {
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            _dailyReport.value = repository.getDailyReport(today)
            _weeklyReports.value = repository.getWeeklyReport()
            _monthlyReports.value = repository.getMonthlyReport()
        }
    }
}
