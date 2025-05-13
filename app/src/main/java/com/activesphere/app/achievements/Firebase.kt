package com.activesphere.app.achievements

import android.util.Log
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class Firebase {

    /**
     * Method to read an achievement item from Firebase by key
     * Reference: [106]
     * @param key : representing achievement id of achievement to be obtained
     * @returns boolean : representing unlocked status (true/false) of achievement
     */
    private suspend fun readItem(key: String) : Boolean {
        val database = Firebase.database
        val ref = database.getReference("achievements/$key/unlocked")

        return suspendCoroutine { continuation ->
            ref.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val item = snapshot.value
                    if (item != null && item is Boolean) {
                        continuation.resume(item)
                    } else {
                        Log.w("FirebaseData", "Value is null")
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.w("FirebaseData", "Failed to read value.", error.toException())
                }
            })
        }
    }

    /**
     * Method that reads all achievements from Firebase
     * Calls readItem method to read the specific item by key from Firebase
     * @returns HasMap<Int, Boolean> : int is achievement ID, boolean is unlocked status of achievement
     */
    suspend fun readAchievements() : HashMap<Int, Boolean> {
        val keys = listOf("achievement1", "achievement2", "achievement3", "achievement4", "achievement5", "achievement6")
        val unlockedStatusList : List<Boolean> = keys.map { key ->
            CoroutineScope(Dispatchers.IO).async {
                readItem(key)
            }
        }.awaitAll()

        val achievementsAndUnlockStatus = HashMap<Int, Boolean>()
        for (achievementNumber in 1..6) {
            achievementsAndUnlockStatus[achievementNumber] = unlockedStatusList[achievementNumber - 1]
        }
        return achievementsAndUnlockStatus
    }

    /**
     * Method to unlock an achievement by setting unlocked status from 'false' to 'true'
     * Reference: [106]
     * @param achievementId : a string representing ID of achievement to be unlocked
     */
    fun unlockAchievement(achievementId: String) {
        val database = Firebase.database
        val achievementRef = database.getReference("achievements/$achievementId/unlocked")

        // Update 'unlocked' value to true
        achievementRef.setValue(true)
            .addOnSuccessListener {
                // Handle success
                println("Achievement unlocked successfully!")
            }
            .addOnFailureListener { e ->
                // Handle error
                println("Error unlocking achievement: ${e.message}")
            }
    }
}