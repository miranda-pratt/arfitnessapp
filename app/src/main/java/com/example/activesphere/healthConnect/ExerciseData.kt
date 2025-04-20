package com.example.activesphere.healthConnect

import java.time.Duration
import java.time.Instant

class ExerciseData(private val startTime: Instant, private val endTime: Instant) {

    fun getDurationOfExercise() : Duration
    {
        return Duration.between(startTime, endTime)
    }
}