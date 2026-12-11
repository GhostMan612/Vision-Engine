// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
package com.visionengine.app

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.visionengine.android.saf.GrantDiscovery
import com.visionengine.android.saf.GrantEntry
import com.visionengine.android.saf.GrantStore
import com.visionengine.android.saf.SafDiscovery
import com.visionengine.android.saf.grantFlags
import com.visionengine.android.saf.persistedGrantUris
import com.visionengine.android.saf.resolveFolderDisplayName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import java.io.IOException

data class AppUiState(
    val appName: String = "Vision Engine",
    val ready: Boolean = true,
)

/** One sealed state for the folder screen instead of four parallel flows. */
sealed interface FoldersUiState {
    data object Loading : FoldersUiState

    data class Loaded(
        val entries: List<GrantEntry>,
        val persistedUris: Set<String>,
        val lastDiscovery: Map<String, GrantDiscovery>,
        val pickFailure: String?,
    ) : FoldersUiState
}

class MainViewModel(
    private val store: GrantStore,
    private val discoveryFactory: (ContentResolver) -> SafDiscovery =
        { resolver -> SafDiscovery.withResolver(resolver) },
) : ViewModel() {
    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    private val _persistedUris = MutableStateFlow<Set<String>>(emptySet())

    private val _lastDiscovery =
        MutableStateFlow<Map<String, GrantDiscovery>>(emptyMap())

    private val _pickFailure = MutableStateFlow<String?>(null)

    val foldersUiState: Flow<FoldersUiState> = combine(
        store.entries,
        _persistedUris,
        _lastDiscovery,
        _pickFailure,
    ) { entries, persisted, discovery, failure ->
        FoldersUiState.Loaded(entries, persisted, discovery, failure)
            as FoldersUiState
    }

    suspend fun refreshHealth(resolver: ContentResolver) {
        _persistedUris.value = persistedGrantUris(resolver)
        val nowMs = System.currentTimeMillis()
        for (entry in store.entries.first()) {
            if (entry.uri !in _persistedUris.value) {
                continue
            }
            val healthy = try {
                withContext(Dispatchers.IO) {
                    discoveryFactory(resolver).discover(Uri.parse(entry.uri))
                }.warnings.isEmpty()
            } catch (e: Exception) {
                false
            }
            if (healthy) {
                store.markHealthy(entry.uri, nowMs)
            } else {
                store.markUnhealthy(entry.uri)
            }
        }
    }

    suspend fun handlePickedFolder(treeUri: Uri, resolver: ContentResolver) {
        val nowMs = System.currentTimeMillis()
        try {
            resolver.takePersistableUriPermission(treeUri, grantFlags())
        } catch (e: SecurityException) {
            _pickFailure.value =
                "Vision could not keep access to this folder."
            return
        }
        val (displayName, source) = resolveFolderDisplayName(resolver, treeUri)
        val outcome = withContext(Dispatchers.IO) {
            SafDiscovery.withResolver(resolver).discover(treeUri)
        }
        val healthy = outcome.warnings.isEmpty()
        val entry = GrantEntry(
            uri = treeUri.toString(),
            displayName = displayName,
            displayNameSource = source,
            grantedMs = nowMs,
            lastSeenHealthyMs = if (healthy) nowMs else null,
        )
        try {
            store.save(entry)
        } catch (e: IOException) {
            _pickFailure.value = "Vision could not save this folder."
            return
        }
        _lastDiscovery.value = _lastDiscovery.value + (
            entry.uri to GrantDiscovery(outcome.sources.size, outcome.warnings)
            )
        _pickFailure.value = null
        refreshHealth(resolver)
    }

    suspend fun handleRepickedFolder(
        oldUri: String,
        newUri: Uri,
        resolver: ContentResolver,
    ) {
        val nowMs = System.currentTimeMillis()
        try {
            resolver.takePersistableUriPermission(newUri, grantFlags())
        } catch (e: SecurityException) {
            _pickFailure.value =
                "Vision could not keep access to this folder."
            return
        }
        val (displayName, source) = resolveFolderDisplayName(resolver, newUri)
        val outcome = withContext(Dispatchers.IO) {
            SafDiscovery.withResolver(resolver).discover(newUri)
        }
        val healthy = outcome.warnings.isEmpty()
        val entry = GrantEntry(
            uri = newUri.toString(),
            displayName = displayName,
            displayNameSource = source,
            grantedMs = nowMs,
            lastSeenHealthyMs = if (healthy) nowMs else null,
        )
        try {
            store.replaceUri(oldUri, entry)
        } catch (e: IOException) {
            _pickFailure.value = "Vision could not save this folder."
            return
        }
        if (oldUri != entry.uri) {
            try {
                resolver.releasePersistableUriPermission(
                    Uri.parse(oldUri),
                    grantFlags(),
                )
            } catch (e: Exception) {
            }
            _lastDiscovery.value = _lastDiscovery.value - oldUri
        }
        _lastDiscovery.value = _lastDiscovery.value + (
            entry.uri to GrantDiscovery(outcome.sources.size, outcome.warnings)
            )
        _pickFailure.value = null
        refreshHealth(resolver)
    }

    suspend fun forgetFolder(uri: String, resolver: ContentResolver) {
        try {
            store.forget(uri)
        } catch (e: IOException) {
            _pickFailure.value = "Vision could not forget this folder."
            return
        }
        try {
            resolver.releasePersistableUriPermission(
                Uri.parse(uri),
                grantFlags(),
            )
        } catch (e: Exception) {
        }
        _lastDiscovery.value = _lastDiscovery.value - uri
        refreshHealth(resolver)
    }

    fun dismissPickFailure() {
        _pickFailure.value = null
    }
}

class MainViewModelFactory(
    private val store: GrantStore,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(store) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
