package com.activesphere.app.healthConnect

import java.time.Duration
import java.time.Instant

/**
 * ExerciseData manages key characteristics of an exercise record
 * @param startTime : startTime of exercise
 * @param endTime: endTime of exercise
 */
class ExerciseData(private val startTime: Instant, private val endTime: Instant) {

    /**
     * getDurationOfExercise finds length of exercise from start and end time
     * @returns duration of exercise
     */
    fun getDurationOfExercise() : Duration
    {
        return Duration.between(startTime, endTime)
    }
}