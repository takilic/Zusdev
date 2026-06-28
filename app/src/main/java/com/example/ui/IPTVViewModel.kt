package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class IPTVViewModel(
    application: Application,
    private val repository: IPTVRepository
) : AndroidViewModel(application) {

    // Language State: "EN" or "BN"
    private val _currentLanguage = MutableStateFlow("EN")
    val currentLanguage: StateFlow<String> = _currentLanguage.asStateFlow()

    // Selected Category
    private val _selectedCategory = MutableStateFlow("Live TV")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // Selected Channel Sub-filter (All, genre...)
    private val _selectedSubFilter = MutableStateFlow("All")
    val selectedSubFilter: StateFlow<String> = _selectedSubFilter.asStateFlow()

    // Search Query
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Selected Channel (Currently Playing)
    private val _selectedChannel = MutableStateFlow<IPTVChannel?>(MockData.Channels[0])
    val selectedChannel: StateFlow<IPTVChannel?> = _selectedChannel.asStateFlow()

    // Parental Controls Pin
    private val _parentalPin = MutableStateFlow("1234")
    val parentalPin: StateFlow<String> = _parentalPin.asStateFlow()

    // Unlocked channels in the current session
    private val _unlockedChannelIds = MutableStateFlow<Set<String>>(emptySet())
    val unlockedChannelIds: StateFlow<Set<String>> = _unlockedChannelIds.asStateFlow()

    // Channel pending unlock
    private val _channelPendingUnlock = MutableStateFlow<IPTVChannel?>(null)
    val channelPendingUnlock: StateFlow<IPTVChannel?> = _channelPendingUnlock.asStateFlow()

    // Pin Error message
    private val _pinError = MutableStateFlow<String?>(null)
    val pinError: StateFlow<String?> = _pinError.asStateFlow()

    // ExoPlayer properties
    private val _autoplayNext = MutableStateFlow(true)
    val autoplayNext: StateFlow<Boolean> = _autoplayNext.asStateFlow()

    // Observe Favorites from Database
    val favoritesList: StateFlow<List<FavoriteEntity>> = repository.allFavorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Observe Recently Watched History
    val recentWatchHistory: StateFlow<List<RecentWatchEntity>> = repository.recentWatchHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered Channels computed dynamically
    val filteredChannels: StateFlow<List<IPTVChannel>> = combine(
        _selectedCategory,
        _selectedSubFilter,
        _searchQuery,
        favoritesList
    ) { category, subFilter, query, favorites ->
        var list = if (category == "Favorites") {
            // Map favorites back to sample channels metadata
            val favIds = favorites.map { it.id }.toSet()
            MockData.Channels.filter { it.id in favIds }
        } else {
            MockData.Channels.filter { it.category == category }
        }

        // Apply subfilter (sub-genre filtering)
        if (subFilter != "All") {
            list = list.filter {
                it.genreEn.contains(subFilter, ignoreCase = true) || 
                it.genreBn.contains(subFilter, ignoreCase = true)
            }
        }

        // Apply search query
        if (query.trim().isNotEmpty()) {
            list = list.filter {
                it.name.contains(query, ignoreCase = true) ||
                it.descriptionEn.contains(query, ignoreCase = true) ||
                it.descriptionBn.contains(query, ignoreCase = true)
            }
        }

        list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MockData.Channels.filter { it.category == "Live TV" })

    // Auto load first channel of category when category changes
    init {
        viewModelScope.launch {
            _selectedCategory.collect { category ->
                _selectedSubFilter.value = "All"
                val list = if (category == "Favorites") {
                    val favIds = favoritesList.value.map { it.id }.toSet()
                    MockData.Channels.filter { it.id in favIds }
                } else {
                    MockData.Channels.filter { it.category == category }
                }
                if (list.isNotEmpty()) {
                    // Try not to auto-trigger PIN lock dialog automatically on category switch
                    val candidate = list.first()
                    _selectedChannel.value = candidate
                }
            }
        }
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun selectSubFilter(subFilter: String) {
        _selectedSubFilter.value = subFilter
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleLanguage() {
        _currentLanguage.value = if (_currentLanguage.value == "EN") "BN" else "EN"
    }

    fun toggleAutoplayNext() {
        _autoplayNext.value = !_autoplayNext.value
    }

    fun selectChannel(channel: IPTVChannel) {
        if (channel.isLocked && !_unlockedChannelIds.value.contains(channel.id)) {
            // Trigger PIN Lock Screen
            _channelPendingUnlock.value = channel
            _pinError.value = null
        } else {
            setChannelActive(channel)
        }
    }

    private fun setChannelActive(channel: IPTVChannel) {
        _selectedChannel.value = channel
        // Log into Recently Watched History
        viewModelScope.launch {
            repository.addRecentWatch(
                RecentWatchEntity(
                    id = channel.id,
                    name = channel.name,
                    logo = channel.logoUrl,
                    streamUrl = channel.streamUrl,
                    category = channel.category,
                    lastWatched = System.currentTimeMillis()
                )
            )
        }
    }

    // Toggle Favorite
    fun toggleFavorite(channel: IPTVChannel) {
        viewModelScope.launch {
            val isFav = favoritesList.value.any { it.id == channel.id }
            if (isFav) {
                repository.removeFavoriteById(channel.id)
            } else {
                repository.addFavorite(
                    FavoriteEntity(
                        id = channel.id,
                        name = channel.name,
                        logo = channel.logoUrl,
                        streamUrl = channel.streamUrl,
                        category = channel.category
                    )
                )
            }
        }
    }

    // PIN dialog responses
    fun attemptUnlock(pinInput: String) {
        if (pinInput == _parentalPin.value) {
            val target = _channelPendingUnlock.value
            if (target != null) {
                _unlockedChannelIds.value = _unlockedChannelIds.value + target.id
                setChannelActive(target)
            }
            _channelPendingUnlock.value = null
            _pinError.value = null
        } else {
            _pinError.value = if (_currentLanguage.value == "EN") "Invalid PASSCODE! Try 1234" else "ভুল পাসকোড! অনুগ্রহ করে পুনরায় চেষ্টা করুন (১২৩৪)"
        }
    }

    fun cancelUnlock() {
        _channelPendingUnlock.value = null
        _pinError.value = null
    }

    fun changeParentalPin(newPin: String) {
        if (newPin.length == 4 && newPin.all { it.isDigit() }) {
            _parentalPin.value = newPin
        }
    }

    // Navigation support (Up, Down, Left, Right keys D-Pad mapping emulation)
    fun moveFocus(direction: String) {
        val currentList = filteredChannels.value
        val active = _selectedChannel.value
        if (currentList.isEmpty() || active == null) return

        val currentIndex = currentList.indexOfFirst { it.id == active.id }
        if (currentIndex == -1) return

        when (direction) {
            "UP" -> {
                if (currentIndex > 0) {
                    selectChannel(currentList[currentIndex - 1])
                }
            }
            "DOWN" -> {
                if (currentIndex < currentList.size - 1) {
                    selectChannel(currentList[currentIndex + 1])
                }
            }
            "LEFT" -> {
                // Navigate Category back index
                val currentCategory = _selectedCategory.value
                val catIndex = MockData.Categories.indexOf(currentCategory)
                if (catIndex > 0) {
                    _selectedCategory.value = MockData.Categories[catIndex - 1]
                }
            }
            "RIGHT" -> {
                // Navigate Category forward index
                val currentCategory = _selectedCategory.value
                val catIndex = MockData.Categories.indexOf(currentCategory)
                if (catIndex < MockData.Categories.size - 1) {
                    _selectedCategory.value = MockData.Categories[catIndex + 1]
                }
            }
        }
    }
}

class IPTVViewModelFactory(
    private val application: Application,
    private val repository: IPTVRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(IPTVViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return IPTVViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
