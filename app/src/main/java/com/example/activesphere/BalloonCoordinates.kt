package com.example.activesphere

class BalloonCoordinates(balloonNumber: Int, x: Float, y: Float, z: Float) {

    private var balloonNumber: Int = 0
    private var x: Float = 0f
    private var y: Float = 0f
    private var z: Float = 0f

    init {
        this.balloonNumber = balloonNumber
        this.x = x
        this.y = y
        this.z = z
    }

    fun getBalloonNumber() : Int {
        return this.balloonNumber
    }

    fun getXCoordinate() : Float {
        return this.x
    }

    fun getYCoordinate() : Float {
        return this.y
    }

    fun getZCoordinate() : Float {
        return this.z
    }

    fun setXCoordinate(x: Float) {
        this.x = x
    }

    fun setYCoordinate(y: Float) {
        this.y = y
    }

    fun setZCoordinate(z: Float) {
        this.z = z
    }
}