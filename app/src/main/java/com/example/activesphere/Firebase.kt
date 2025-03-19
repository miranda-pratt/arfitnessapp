package com.example.activesphere

import android.util.Log
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase

class Firebase {

    fun SetUp() {
        val database = Firebase.database
        val rootRef = database.getReference("achievements") // Reference to the root of your database

        rootRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val allData = snapshot.value // Get the entire database as a Map<String, Any>

                if (allData != null) {
                    Log.d("FirebaseData", "All Data: $allData")

                    //Process the data here.  This is a Map, so you would iterate:
                    for ((key, value) in allData as Map<String, Any>){
                        Log.d("FirebaseData", "Key: $key, Value: $value")
                    }

                } else {
                    Log.w("FirebaseData", "No data found.")
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.w("FirebaseData", "Failed to read value.", error.toException())
            }
        })
    }
}

//data class AchievementFirebase(val unlocked: Boolean = false)


