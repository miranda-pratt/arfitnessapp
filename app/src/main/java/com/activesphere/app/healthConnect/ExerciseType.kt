package com.activesphere.app.healthConnect

class ExerciseType {

    /**
     * getExerciseType method takes an exercise type int into and returns string text of exercise type
     * For more info see [105]
     * @param exerciseType : exercise type int to be converting into string
     * @returns string representing exercise name for associated int
     */
    fun getExerciseType(exerciseType: Int) : String
    {
        // Convert exercise Type into string
        val result = when (exerciseType)
        {
            2 -> "Badminton"
            4 -> "Baseball"
            5 -> "Basketball"
            8 -> "Biking"
            9 -> "Biking Stationary"
            10 -> "Boot Camp"
            11 -> "Boxing"
            13 -> "Calisthenics"
            14 -> "Cricket"
            16 -> "Dancing"
            25 -> "Elliptical"
            26 -> "Exercise Class"
            27 -> "Fencing"
            28 -> "American Football"
            29 -> "Australian Football"
            31 -> "Frisbee"
            32 -> "Golf"
            33 -> "Guided Breathing"
            34 -> "Gymnastics"
            35 -> "Handball"
            36 -> "HIIT"
            37 -> "Hiking"
            38 -> "Ice Hockey"
            39 -> "Ice Skating"
            44 -> "Martial Arts"
            0 -> "Other Workout"
            46 -> "Paddling"
            47 -> "Paragliding"
            48 -> "Pilates"
            50 -> "Racquetball"
            51 -> "Rock Climbing"
            52 -> "Roller Hockey"
            53 -> "Rowing"
            54 -> "Rowing Machine"
            55 -> "Rugby"
            56 -> "Running"
            57 -> "Running (Treadmill)"
            58 -> "Sailing"
            59 -> "Scuba Diving"
            60 -> "Skating"
            61 -> "Skiing"
            62 -> "Snowboarding"
            63 -> "Snowshoeing"
            64 -> "Soccer"
            65 -> "Softball"
            66 -> "Squash"
            68 -> "Stair Climbing"
            69 -> "Stair Climbing Machine"
            70 -> "Strength Training"
            71 -> "Stretching"
            72 -> "Surfing"
            73 -> "Swimming (open water)"
            74 -> "Swimming (pool)"
            75 -> "Table Tennis"
            76 -> "Tennis"
            78 -> "Volleyball"
            79 -> "Walking"
            80 -> "Water Polo"
            81 -> "Weightlifting"
            82 -> "Wheelchair"
            83 -> "Yoga"
            else -> "Exercise Type Undefined"
        }
        return result
    }
}