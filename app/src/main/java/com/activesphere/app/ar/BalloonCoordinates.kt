package com.activesphere.app.ar

/**
 * Class to store balloon coordinate info for each balloon
 * @param balloonNumber : number of balloon
 * @param x : x-coordinate of balloon
 * @param y : y-coordinate of balloon
 */
class BalloonCoordinates(balloonNumber: Int, x: Float, y: Float) {
    private var balloonNumber: Int = 0
    private var x: Float = 0f
    private var y: Float = 0f

    // Initialise balloonCoordinates object from the parameters in the constructor
    init {
        this.balloonNumber = balloonNumber
        this.x = x
        this.y = y
    }

    /**
     * Method to get the number of the balloon
     * @return balloonNumber
     */
    fun getBalloonNumber() : Int {
        return this.balloonNumber
    }

    /**
     * Method to get x coordinate of balloon
     * @return x
     */
    fun getXCoordinate() : Float {
        return this.x
    }

    /**
     * Method to get y coordinate of balloon
     * @return y
     */
    fun getYCoordinate() : Float {
        return this.y
    }
}