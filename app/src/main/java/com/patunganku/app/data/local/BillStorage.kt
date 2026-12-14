package com.patunganku.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.patunganku.app.domain.model.Bill
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.billDataStore: DataStore<Preferences> by preferencesDataStore(name = "patunganku_bills")

class BillStorage(private val context: Context) {

    private val gson = Gson()
    private val billsKey = stringPreferencesKey("saved_bills_json")

    val billsFlow: Flow<List<Bill>> = context.billDataStore.data.map { preferences ->
        val json = preferences[billsKey]
        if (json.isNullOrBlank()) {
            emptyList()
        } else {
            try {
                val type = object : TypeToken<List<Bill>>() {}.type
                gson.fromJson<List<Bill>>(json, type) ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    suspend fun saveOrUpdateBill(bill: Bill) {
        context.billDataStore.edit { preferences ->
            val currentList = parseBills(preferences[billsKey]).toMutableList()
            val existingIndex = currentList.indexOfFirst { it.id == bill.id }
            if (existingIndex >= 0) {
                currentList[existingIndex] = bill
            } else {
                currentList.add(0, bill)
            }
            preferences[billsKey] = gson.toJson(currentList)
        }
    }

    suspend fun toggleParticipantPaid(billId: String, participantId: String) {
        context.billDataStore.edit { preferences ->
            val currentList = parseBills(preferences[billsKey]).map { bill ->
                if (bill.id == billId) {
                    val updatedParticipants = bill.participants.map { participant ->
                        if (participant.id == participantId) {
                            participant.copy(isPaid = !participant.isPaid)
                        } else {
                            participant
                        }
                    }
                    bill.copy(participants = updatedParticipants)
                } else {
                    bill
                }
            }
            preferences[billsKey] = gson.toJson(currentList)
        }
    }

    suspend fun deleteBill(billId: String) {
        context.billDataStore.edit { preferences ->
            val updatedList = parseBills(preferences[billsKey]).filterNot { it.id == billId }
            preferences[billsKey] = gson.toJson(updatedList)
        }
    }

    private fun parseBills(json: String?): List<Bill> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val type = object : TypeToken<List<Bill>>() {}.type
            gson.fromJson<List<Bill>>(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}