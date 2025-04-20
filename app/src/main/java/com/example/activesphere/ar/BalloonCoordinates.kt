package com.example.activesphere.ar

class BalloonCoordinates(balloonNumber: Int, x: Float, y: Float) {

    private var balloonNumber: Int = 0
    private var x: Float = 0f
    private var y: Float = 0f

    init {
        this.balloonNumber = balloonNumber
        this.x = x
        this.y = y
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
}