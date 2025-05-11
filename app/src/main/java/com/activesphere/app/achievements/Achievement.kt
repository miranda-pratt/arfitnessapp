package com.activesphere.app.achievements

/**
 * Achievement class to manage key information for an achievement
 * @param imageId : ID of achievement image
 * @param altText : altText of achievement image
 * @param title : title of achievement
 * @param description : description of achievement
 * @param achieved : boolean representing if an achievement has been unlocked
 */

class Achievement (imageId: Int, altText: String, title: String, description: String, achieved: Boolean) {
    private var imageId: Int = 0
    private var imageAltText: String = ""
    private var title: String = ""
    private var description: String = ""
    private var isAchieved: Boolean = false

    // Initialise achievement object in constructor
    init {
        this.imageId = imageId
        this.imageAltText = altText
        this.title = title
        this.description = description
        this.isAchieved = achieved
    }

    /**
     * Get achievement id
     * @returns imageId
     */
    fun getImageId() : Int {
        return this.imageId
    }

    /**
     * Get achievement image alt text
     * @return imageAltText
     */
    fun getImageAltText() : String {
        return this.imageAltText
    }

    /**
     * Get achievement title
     * @returns title
     */
    fun getTitle() : String {
        return this.title
    }

    /**
     * Get achievement description
     * @returns description
     */
    fun getDescription() : String {
        return this.description
    }

    /**
     * Get achieved status of achievement
     * @return isAchieved
     */
    fun getAchieved() : Boolean {
        return this.isAchieved
    }

    /**
     * Set image ID - this is used to change the image displayed when an achievement is unlocked
     * @param imageId of representing new id of achievement image id
     */
    fun setImageID(imageId: Int) {
        this.imageId = imageId
    }
}