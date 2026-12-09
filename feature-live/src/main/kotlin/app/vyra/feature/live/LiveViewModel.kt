package app.vyra.feature.live

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.vyra.core.data.model.ApiResult
import app.vyra.core.data.model.LiveSnapshot
import app.vyra.core.data.repository.FavoritesStore
import app.vyra.core.data.repository.LiveRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface LiveState {
    data object Loading : LiveState
    data class Error(val message: String) : LiveState

    /** notice: aviso discreto (ex.: a mostrar dados guardados). */
    data class Ready(val snapshot: LiveSnapshot, val notice: String? = null) : LiveState
}

class LiveViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LiveRepository(application)
    private val favoritesStore = FavoritesStore(application)

    private val _state = MutableStateFlow<LiveState>(LiveState.Loading)
    val state: StateFlow<LiveState> = _state.asStateFlow()

    private val _favorites = MutableStateFlow<Set<Int>>(emptySet())
    val favorites: StateFlow<Set<Int>> = _favorites.asStateFlow()

    private val _refreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _refreshing.asStateFlow()

    private var job: Job? = null
    private var favoritesKey: String? = null

    /** Chamar ao abrir a área autenticada. Só vai ao servidor se for preciso. */
    fun ensureLoaded() {
        if (job?.isActive == true) return
        val current = _state.value
        if (current is LiveState.Ready && !repository.isStale(current.snapshot)) return
        load(force = false)
    }

    fun retry() = load(force = true)

    fun refresh() = load(force = true)

    /** Chamar ao terminar sessão: esquece tudo da conta anterior. */
    fun reset() {
        job?.cancel()
        repository.clearMemory()
        favoritesKey = null
        _favorites.value = emptySet()
        _refreshing.value = false
        _state.value = LiveState.Loading
    }

    fun toggleFavorite(channelId: Int) {
        val key = (_state.value as? LiveState.Ready)?.snapshot?.accountKey ?: return
        val updated = LinkedHashSet(_favorites.value)
        if (!updated.add(channelId)) updated.remove(channelId)
        _favorites.value = updated
        viewModelScope.launch(Dispatchers.IO) { favoritesStore.save(key, updated) }
    }

    private fun load(force: Boolean) {
        job?.cancel()
        job = viewModelScope.launch {
            val hadData = _state.value is LiveState.Ready
            if (hadData) _refreshing.value = true else _state.value = LiveState.Loading

            when (val result = repository.load(force)) {
                is ApiResult.Success -> {
                    val snapshot = result.value
                    if (favoritesKey != snapshot.accountKey) {
                        favoritesKey = snapshot.accountKey
                        _favorites.value = withContext(Dispatchers.IO) { favoritesStore.load(snapshot.accountKey) }
                    }
                    val current = _state.value
                    val unchanged = current is LiveState.Ready && current.snapshot === snapshot
                    if (!unchanged) {
                        _state.value = LiveState.Ready(
                            snapshot = snapshot,
                            notice = if (snapshot.isStale) "Sem ligação: a mostrar dados guardados." else null,
                        )
                    }
                }
                is ApiResult.Failure -> {
                    val current = _state.value
                    _state.value = if (current is LiveState.Ready) {
                        current.copy(notice = result.error.userMessage())
                    } else {
                        LiveState.Error(result.error.userMessage())
                    }
                }
            }
            _refreshing.value = false
        }
    }
}
