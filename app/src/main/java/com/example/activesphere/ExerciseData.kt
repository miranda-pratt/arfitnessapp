package com.example.activesphere

import java.time.Duration
import java.time.Instant

class ExerciseData(startTime: Instant, endTime: Instant) {
    private val startTime: Instant = startTime
    private val endTime: Instant = endTime

    fun getDurationOfExercise() : Duration
    {
        return Duration.between(startTime, endTime)
    }

}