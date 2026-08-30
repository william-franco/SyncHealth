package br.com.williamfranco.synchealthwear.src.ble

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.pairedDeviceStore: DataStore<Preferences> by preferencesDataStore(
    name = "synchealth_paired_device",
)

class PairedDeviceStore(private val context: Context) {
    private val addressKey = stringPreferencesKey("last_device_address")

    suspend fun saveAddress(address: String) {
        context.pairedDeviceStore.edit { prefs -> prefs[addressKey] = address }
    }

    suspend fun getAddress(): String? {
        return context.pairedDeviceStore.data.map { it[addressKey] }.first()
    }

    suspend fun clear() {
        context.pairedDeviceStore.edit { it.remove(addressKey) }
    }
}
