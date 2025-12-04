package com.example.lab5_25_26

import android.opengl.GLSurfaceView
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import android.opengl.GLU
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.max
import kotlin.math.sin

class MyRenderer : GLSurfaceView.Renderer {

    private var ballX = 0f
    private var velocityX = 0f
    private var accelX = 0f

    private var ballRadius = 0.1f
    private var lastTime: Long = System.currentTimeMillis()

    // trochę słabsze przyspieszenie i mniejsza max prędkość
    private val accelScale = 0.2f
    private val maxSpeed = 1.0f

    private val N = 60

    override fun onSurfaceCreated(gl: GL10?, p1: EGLConfig?) {
        gl?.glClearColor(0f, 1f, 0f, 1.0f)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        gl?.glViewport(0, 0, width, height)
        gl?.glMatrixMode(GL10.GL_PROJECTION)
        gl?.glLoadIdentity()

        val ratio = width.toFloat() / height.toFloat()
        val left = -1.0f
        val right = 1.0f
        val bottom = -1.0f / ratio
        val top = 1.0f / ratio
        if (gl != null) {
            GLU.gluOrtho2D(gl, left, right, bottom, top)
        }

        gl?.glMatrixMode(GL10.GL_MODELVIEW)
        gl?.glLoadIdentity()

        val longerEdge = max(width, height).toFloat()
        ballRadius = 0.1f * longerEdge / min(width, height)
        ballX = 0f
        velocityX = 0f
        accelX = 0f
        lastTime = System.currentTimeMillis()
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = System.currentTimeMillis()
        var dtSec = (now - lastTime) / 1000f
        lastTime = now
        // zabezpieczenie przed ogromnym skokiem czasu
        if (dtSec > 0.05f) dtSec = 0.05f

        velocityX += accelX * accelScale * dtSec
        velocityX = max(-maxSpeed, min(maxSpeed, velocityX))

        ballX += velocityX * dtSec

        val rightLimit = 1f - ballRadius
        val leftLimit = -1f + ballRadius

        if (ballX > rightLimit) {
            ballX = rightLimit
            velocityX = 0f
        } else if (ballX < leftLimit) {
            ballX = leftLimit
            velocityX = 0f
        }

        gl?.glClear(GL10.GL_COLOR_BUFFER_BIT)

        val circleVertices = FloatArray((N + 2) * 2)
        circleVertices[0] = 0f
        circleVertices[1] = 0f

        for (i in 0..N) {
            val angle = (2.0 * Math.PI * i / N).toFloat()
            circleVertices[(i + 1) * 2] =
                ballRadius * cos(angle.toDouble()).toFloat()
            circleVertices[(i + 1) * 2 + 1] =
                ballRadius * sin(angle.toDouble()).toFloat()
        }

        val buffer: ByteBuffer = ByteBuffer.allocateDirect(circleVertices.size * 4)
            .order(ByteOrder.nativeOrder())
        val circleBuffer: FloatBuffer = buffer.asFloatBuffer()
        circleBuffer.put(circleVertices)
        circleBuffer.position(0)

        gl?.glColor4f(0f, 0f, 1f, 1f)
        gl?.glLoadIdentity()
        gl?.glTranslatef(ballX, 0f, 0f)

        gl?.glEnableClientState(GL10.GL_VERTEX_ARRAY)
        gl?.glVertexPointer(2, GL10.GL_FLOAT, 0, circleBuffer)
        gl?.glDrawArrays(GL10.GL_TRIANGLE_FAN, 0, N + 2)
        gl?.glDisableClientState(GL10.GL_VERTEX_ARRAY)
    }

    fun setAcceleration(ax: Float) {
        // odwracamy znak, żeby przechył w prawo przesuwał piłkę w prawo
        accelX = -ax
    }
}
