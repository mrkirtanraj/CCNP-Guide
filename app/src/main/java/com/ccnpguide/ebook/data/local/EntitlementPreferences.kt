package com.ccnpguide.ebook.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ccnpguide.ebook.model.ReaderThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.entitlementDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ccnp_entitlement_prefs"
)

data class OfflineAppPreferences(
    val isFullComboUnlocked: Boolean = false,
    val isPendingPurchase: Boolean = false,
    val purchaseToken: String = "",
    val orderId: String = "",
    val purchaseTimeMillis: Long = 0L,
    val lastReadPdfPage: Int = 0,
    val readerThemeMode: ReaderThemeMode = ReaderThemeMode.PAPER
)

class EntitlementPreferences(private val context: Context) {

    private object Keys {
        val IS_FULL_UNLOCKED = booleanPreferencesKey("is_full_combo_unlocked")
        val IS_PENDING_PURCHASE = booleanPreferencesKey("is_pending_purchase")
        val PURCHASE_TOKEN = stringPreferencesKey("purchase_token")
        val ORDER_ID = stringPreferencesKey("order_id")
        val PURCHASE_TIME = longPreferencesKey("purchase_time_millis")
        val LAST_READ_PAGE = intPreferencesKey("last_read_pdf_page")
        val READER_THEME = stringPreferencesKey("reader_theme_mode")
    }

    val preferencesFlow: Flow<OfflineAppPreferences> = context.entitlementDataStore.data.map { prefs ->
        val themeName = prefs[Keys.READER_THEME] ?: ReaderThemeMode.PAPER.name
        val theme = runCatching { ReaderThemeMode.valueOf(themeName) }
            .getOrDefault(ReaderThemeMode.PAPER)
        OfflineAppPreferences(
            isFullComboUnlocked = prefs[Keys.IS_FULL_UNLOCKED] ?: false,
            isPendingPurchase = prefs[Keys.IS_PENDING_PURCHASE] ?: false,
            purchaseToken = prefs[Keys.PURCHASE_TOKEN] ?: "",
            orderId = prefs[Keys.ORDER_ID] ?: "",
            purchaseTimeMillis = prefs[Keys.PURCHASE_TIME] ?: 0L,
            lastReadPdfPage = prefs[Keys.LAST_READ_PAGE] ?: 0,
            readerThemeMode = theme
        )
    }

    suspend fun saveUnlockedPurchase(
        purchaseToken: String,
        orderId: String?,
        purchaseTimeMillis: Long
    ) {
        context.entitlementDataStore.edit { prefs ->
            prefs[Keys.IS_FULL_UNLOCKED] = true
            prefs[Keys.IS_PENDING_PURCHASE] = false
            prefs[Keys.PURCHASE_TOKEN] = purchaseToken
            prefs[Keys.ORDER_ID] = orderId.orEmpty()
            prefs[Keys.PURCHASE_TIME] = purchaseTimeMillis
        }
    }

    suspend fun setPendingPurchase(isPending: Boolean) {
        context.entitlementDataStore.edit { prefs ->
            prefs[Keys.IS_PENDING_PURCHASE] = isPending
        }
    }

    suspend fun revokeEntitlementIfRefunded() {
        context.entitlementDataStore.edit { prefs ->
            prefs[Keys.IS_FULL_UNLOCKED] = false
            prefs[Keys.IS_PENDING_PURCHASE] = false
            prefs[Keys.PURCHASE_TOKEN] = ""
            prefs[Keys.ORDER_ID] = ""
            prefs[Keys.PURCHASE_TIME] = 0L
        }
    }

    suspend fun updateLastReadPage(pageIndex: Int) {
        context.entitlementDataStore.edit { prefs ->
            prefs[Keys.LAST_READ_PAGE] = pageIndex
        }
    }

    suspend fun updateReaderTheme(mode: ReaderThemeMode) {
        context.entitlementDataStore.edit { prefs ->
            prefs[Keys.READER_THEME] = mode.name
        }
    }
}
