package com.jdt.infusion.doctor.ui.monitor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jdt.infusion.doctor.data.repository.InfusionRepository
import com.jdt.infusion.doctor.data.utils.InfusionCalculator
import com.jdt.infusion.doctor.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface MonitorUiState {
    object Loading : MonitorUiState
    data class Success(
        val records: List<InfusionRecord>,
        val activeCount: Int,
        val totalCount: Int,
        val alarmCount: Int,
        val pendingEndCount: Int
    ) : MonitorUiState
    data class Error(val message: String) : MonitorUiState
}

@HiltViewModel
class DoctorMonitorViewModel @Inject constructor(
    private val repository: InfusionRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedFilter = MutableStateFlow(MonitorFilter.ALL)
    val selectedFilter: StateFlow<MonitorFilter> = _selectedFilter.asStateFlow()

    private val _selectedSort = MutableStateFlow(MonitorSort.BED_NUMBER)
    val selectedSort: StateFlow<MonitorSort> = _selectedSort.asStateFlow()

    private val _selectedWard = MutableStateFlow("ALL") 
    val selectedWard: StateFlow<String> = _selectedWard.asStateFlow()

    private val _isMultiBedMode = MutableStateFlow(false) 
    val isMultiBedMode: StateFlow<Boolean> = _isMultiBedMode.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val timeTicker = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1000)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), System.currentTimeMillis())

    val uiState: StateFlow<MonitorUiState> = combine(
        repository.observeRecords(),
        _searchQuery,
        _selectedFilter,
        _selectedSort,
        _selectedWard,
        timeTicker
    ) { array ->
        @Suppress("UNCHECKED_CAST")
        val rawRecords = array[0] as List<InfusionRecord>
        val query = array[1] as String
        val filter = array[2] as MonitorFilter
        val sort = array[3] as MonitorSort
        val ward = array[4] as String
        val currentTime = array[5] as Long

        if (rawRecords.isEmpty()) {
            repository.initializeMockDataIfNeeded()
        }

        var filtered = rawRecords

        if (ward != "ALL") {
            filtered = filtered.filter { it.wardId == ward }
        }

        if (query.isNotBlank()) {
            val q = query.trim().lowercase()
            filtered = filtered.filter {
                it.patientName.lowercase().contains(q) ||
                it.bedNumber.lowercase().contains(q) ||
                it.inpatientNumber.lowercase().contains(q) ||
                (it.medicineName?.lowercase()?.contains(q) ?: false)
            }
        }

        val wardRecords = if (ward != "ALL") rawRecords.filter { it.wardId == ward } else rawRecords
        val totalCount = wardRecords.size
        val activeCount = wardRecords.count { 
            it.status == DeviceStatus.RUNNING && 
            it.isDeviceBound && 
            !it.hasDeviceConflict && 
            it.dataConnectionStatus && 
            it.alarmType != AlarmType.WIRELESS_DISCONNECTED 
        }
        val alarmCount = wardRecords.count { 
            val displayState = InfusionCalculator.resolveDisplayState(it, currentTime)
            displayState == InfusionDisplayState.CRITICAL_ALARM || displayState == InfusionDisplayState.DEVICE_CONFLICT
        }
        val pendingEndCount = wardRecords.count {
            InfusionCalculator.isPendingEnd(it)
        }

        filtered = when (filter) {
            MonitorFilter.ALL -> filtered
            MonitorFilter.RUNNING -> filtered.filter {
                InfusionCalculator.resolveDisplayState(it, currentTime) == InfusionDisplayState.RUNNING
            }
            MonitorFilter.PENDING_END -> filtered.filter {
                InfusionCalculator.resolveDisplayState(it, currentTime) == InfusionDisplayState.PENDING_END
            }
            MonitorFilter.ALARM -> filtered.filter {
                val state = InfusionCalculator.resolveDisplayState(it, currentTime)
                state == InfusionDisplayState.CRITICAL_ALARM || state == InfusionDisplayState.DEVICE_CONFLICT
            }
            MonitorFilter.REMINDER -> filtered.filter {
                val state = InfusionCalculator.resolveDisplayState(it, currentTime)
                state == InfusionDisplayState.LOW_BATTERY || state == InfusionDisplayState.PAUSED
            }
            MonitorFilter.HOME_CARE -> filtered.filter { it.isHomeCare }
            MonitorFilter.PATIENT_ABNORMAL -> filtered.filter { it.isPatientAbnormal }
        }

        filtered = when (sort) {
            MonitorSort.BED_NUMBER -> filtered.sortedBy { it.bedNumber }
            MonitorSort.INPATIENT_NUMBER -> filtered.sortedBy { it.inpatientNumber }
            MonitorSort.MONITOR_DURATION -> filtered.sortedByDescending { it.startTime ?: 0L }
            MonitorSort.REMAINING_TIME -> filtered.sortedWith { a, b ->
                val remA = InfusionCalculator.calculateRemainingMinutes(a.volumeInfused, a.volumeTotal, a.infusionRate) ?: Double.MAX_VALUE
                val remB = InfusionCalculator.calculateRemainingMinutes(b.volumeInfused, b.volumeTotal, b.infusionRate) ?: Double.MAX_VALUE
                remA.compareTo(remB)
            }
            MonitorSort.PROGRESS -> filtered.sortedByDescending {
                InfusionCalculator.calculateProgress(it.volumeInfused, it.volumeTotal)
            }
        }

        val successState: MonitorUiState = MonitorUiState.Success(
            records = filtered,
            activeCount = activeCount,
            totalCount = totalCount,
            alarmCount = alarmCount,
            pendingEndCount = pendingEndCount
        )
        successState
    }.catch { e ->
        emit(MonitorUiState.Error(e.message ?: "未知错误"))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MonitorUiState.Loading)

    init {
        viewModelScope.launch {
            repository.initializeMockDataIfNeeded()
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onFilterSelected(filter: MonitorFilter) {
        _selectedFilter.value = filter
    }

    fun onSortSelected(sort: MonitorSort) {
        _selectedSort.value = sort
    }

    fun onWardSelected(wardId: String) {
        _selectedWard.value = wardId
    }

    fun toggleMultiBedMode() {
        _isMultiBedMode.value = !_isMultiBedMode.value
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                repository.refreshTelemetry()
            } catch (e: Exception) {
                // Log
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    fun silenceAlarm(recordId: String) {
        viewModelScope.launch {
            repository.getRecordById(recordId)?.let { record ->
                val updated = record.copy(
                    alarmProcessingStatus = AlarmProcessingStatus.MUTED,
                    alarmType = if (record.alarmType == AlarmType.WIRELESS_DISCONNECTED) AlarmType.NONE else record.alarmType,
                    dataConnectionStatus = true,
                    lastUpdateTime = System.currentTimeMillis()
                )
                repository.updateRecord(updated)
            }
        }
    }

    fun resolveAlarm(recordId: String) {
        viewModelScope.launch {
            repository.getRecordById(recordId)?.let { record ->
                val updated = record.copy(
                    alarmType = AlarmType.NONE,
                    alarmProcessingStatus = AlarmProcessingStatus.RESOLVED,
                    dataConnectionStatus = true,
                    runningPressure = if (record.alarmType == AlarmType.OCCLUSION) 12.0 else record.runningPressure,
                    lastUpdateTime = System.currentTimeMillis()
                )
                repository.updateRecord(updated)
            }
        }
    }
}
