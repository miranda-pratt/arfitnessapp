package com.example.activesphere.achievements

class Achievement (imageId: Int, altText: String, title: String, description: String, achieved: Boolean) {
    private var imageId: Int = 0
    private var imageAltText: String = ""
    private var title: String = ""
    private var description: String = ""
    private var isAchieved: Boolean = false

    init {
        this.imageId = imageId
        this.imageAltText = altText
        this.title = title
        this.description = description
        this.isAchieved = achieved
    }

    fun getImageId() : Int {
        return this.imageId
    }

    fun getImageAltText() : String {
        return this.imageAltText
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

    fun setImageID(imageId: Int) {
        this.imageId = imageId
    }
}