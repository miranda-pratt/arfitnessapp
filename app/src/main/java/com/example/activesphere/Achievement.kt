package com.example.activesphere

class Achievement (imageId: Int, title: String, description: String, achieved: Boolean) {
    private val imageId: Int = 0
    private val title: String = ""
    private val description: String = ""
    private val isAchieved: Boolean = false

    fun getImageId() : Int {
        return this.imageId
    }

    fun getTitle() : String {
        return this.title
    }

    fun getDescription() : String {
        return this.description
    }

    fun getAchieved() : Boolean {
        return this.isAchieved
    }
}