package ai.venice.legionsix.ui

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Lightweight procedural 3D anatomical mannequin. It uses shaded ellipsoids,
 * articulated limb segments and OpenGL ES 2.0; no external model or engine.
 */
@Composable
fun AnatomicalTrainingModel(
    mode: String,
    paused: Boolean,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            TrainingModelSurface(context, mode, paused).apply {
                setEGLContextClientVersion(2)
                setRenderer(AnatomyRenderer(mode, paused))
                renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
            }
        },
        update = { view -> view.update(mode, paused) }
    )
}

private class TrainingModelSurface(
    context: Context,
    private var mode: String,
    private var paused: Boolean
) : GLSurfaceView(context) {
    private var anatomyRenderer: AnatomyRenderer? = null
    fun update(newMode: String, isPaused: Boolean) {
        mode = newMode
        paused = isPaused
        queueEvent { anatomyRenderer?.setState(newMode, isPaused) }
    }
    override fun setRenderer(renderer: Renderer) {
        super.setRenderer(renderer)
        anatomyRenderer = renderer as? AnatomyRenderer
    }
}

private class AnatomyRenderer(initialMode: String, initialPaused: Boolean) : GLSurfaceView.Renderer {
    @Volatile private var mode = initialMode
    @Volatile private var paused = initialPaused
    private var program = 0
    private var positionHandle = 0
    private var normalHandle = 0
    private var mvpHandle = 0
    private var modelHandle = 0
    private lateinit var vertices: FloatBuffer
    private lateinit var indices: ShortBuffer
    private var indexCount = 0
    private val projection = FloatArray(16)
    private val view = FloatArray(16)
    private val model = FloatArray(16)
    private val mvp = FloatArray(16)
    private val scratch = FloatArray(16)
    private var phase = 0f
    private var lastTime = 0L

    fun setState(newMode: String, isPaused: Boolean) {
        mode = newMode
        paused = isPaused
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.055f, 0.065f, 0.075f, 1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        program = linkProgram(VERTEX_SHADER, FRAGMENT_SHADER)
        positionHandle = GLES20.glGetAttribLocation(program, "aPosition")
        normalHandle = GLES20.glGetAttribLocation(program, "aNormal")
        mvpHandle = GLES20.glGetUniformLocation(program, "uMvp")
        modelHandle = GLES20.glGetUniformLocation(program, "uModel")
        makeSphere()
        Matrix.setLookAtM(view, 0, 0f, 1.15f, 5.0f, 0f, 0.85f, 0f, 0f, 1f, 0f)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        Matrix.perspectiveM(projection, 0, 35f, width.toFloat() / height.coerceAtLeast(1), 0.1f, 30f)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(program)
        val now = System.nanoTime()
        if (lastTime != 0L && !paused) phase += ((now - lastTime) / 1_000_000_000f) * 1.6f
        lastTime = now
        val wave = if (paused || mode == "RECOVER") 0f else sin(phase) * 0.035f
        val combat = mode.contains("GUARD") || mode.contains("FOOTWORK")
        val squat = mode.contains("SQUAT")
        val jack = mode.contains("JACK")
        val run = mode.contains("RUN") || mode.contains("MARCH")
        val armLift = if (jack) 0.85f else if (combat) 0.35f else if (run) 0.18f else 0f
        val stance = if (combat) 0.23f else if (jack) 0.32f else 0.16f
        val bodyDrop = if (squat) 0.13f else 0f
        val bounce = if (run || jack) wave * 1.8f else wave

        // Ground shadow and softly shaded body volumes.
        ellipsoid(0f, 0.015f, 0f, 0.72f, 0.025f, 0.34f, 0.18f, 0.20f, 0.22f)
        val hipY = 0.92f - bodyDrop + bounce
        val shoulderY = 1.72f - bodyDrop + bounce
        ellipsoid(0f, shoulderY - 0.28f, 0f, 0.34f, 0.43f, 0.19f, 0.68f, 0.70f, 0.72f) // rib cage
        ellipsoid(0f, hipY, 0f, 0.29f, 0.22f, 0.19f, 0.54f, 0.57f, 0.60f) // pelvis
        ellipsoid(0f, shoulderY + 0.20f, 0f, 0.145f, 0.19f, 0.14f, 0.70f, 0.72f, 0.74f) // neck
        ellipsoid(0f, shoulderY + 0.48f, 0f, 0.205f, 0.245f, 0.19f, 0.76f, 0.77f, 0.79f) // head

        for (side in listOf(-1f, 1f)) {
            val sx = side * 0.34f
            ellipsoid(sx, shoulderY - 0.02f, 0f, 0.17f, 0.18f, 0.18f, 0.62f, 0.64f, 0.67f)
            val elbowX = side * (0.48f + if (jack) 0.12f else 0f)
            val elbowY = shoulderY - if (combat) 0.12f else 0.24f - armLift * 0.28f
            val handX = side * (if (combat) 0.29f else 0.53f + if (jack) 0.20f else 0f)
            val handY = shoulderY - if (combat) -0.12f else 0.48f - armLift * 0.55f
            segment(sx, shoulderY - 0.02f, 0f, elbowX, elbowY, 0.03f, 0.105f, 0.10f, 0.12f, 0.60f, 0.62f, 0.65f)
            ellipsoid(elbowX, elbowY, 0.03f, 0.105f, 0.11f, 0.10f, 0.64f, 0.66f, 0.69f)
            segment(elbowX, elbowY, 0.03f, handX, handY, 0.08f, 0.075f, 0.085f, 0.08f, 0.66f, 0.68f, 0.71f)
            ellipsoid(handX, handY, 0.08f, 0.085f, 0.105f, 0.065f, 0.72f, 0.73f, 0.75f)

            val kneeX = side * (0.18f + stance)
            val footX = side * (0.19f + stance + if (combat) 0.12f else 0f)
            val kneeY = 0.48f - bodyDrop * 0.65f + if (run) side * wave * 0.5f else 0f
            val footY = 0.12f + if (run) side * wave * 0.28f else 0f
            segment(side * 0.15f, hipY - 0.05f, 0f, kneeX, kneeY, 0.02f, 0.145f, 0.16f, 0.14f, 0.60f, 0.62f, 0.65f)
            ellipsoid(kneeX, kneeY, 0.02f, 0.12f, 0.13f, 0.12f, 0.65f, 0.67f, 0.69f)
            segment(kneeX, kneeY, 0.02f, footX, footY + 0.10f, 0.06f, 0.105f, 0.13f, 0.11f, 0.57f, 0.59f, 0.62f)
            ellipsoid(footX, footY, 0.14f, 0.12f, 0.075f, 0.22f, 0.40f, 0.43f, 0.47f)
        }
    }

    private fun ellipsoid(x: Float, y: Float, z: Float, rx: Float, ry: Float, rz: Float, r: Float, g: Float, b: Float) {
        Matrix.setIdentityM(model, 0)
        Matrix.translateM(model, 0, x, y, z)
        Matrix.scaleM(model, 0, rx, ry, rz)
        draw(r, g, b)
    }

    private fun segment(ax: Float, ay: Float, az: Float, bx: Float, by: Float, bz: Float,
                        radius: Float, r: Float, g: Float, red: Float, green: Float, blue: Float) {
        val dx = bx - ax; val dy = by - ay; val dz = bz - az
        val length = sqrt(dx * dx + dy * dy + dz * dz).coerceAtLeast(0.01f)
        val dot = (dy / length).coerceIn(-1f, 1f)
        val angle = Math.toDegrees(acos(dot).toDouble()).toFloat()
        val axisX = dz
        val axisY = 0f
        val axisZ = -dx
        Matrix.setIdentityM(model, 0)
        Matrix.translateM(model, 0, (ax + bx) / 2f, (ay + by) / 2f, (az + bz) / 2f)
        if (angle > 0.01f) Matrix.rotateM(model, 0, angle, axisX, axisY, axisZ)
        Matrix.scaleM(model, 0, radius, length * 0.58f, r)
        draw(red, green, blue)
    }

    private fun draw(red: Float, green: Float, blue: Float) {
        Matrix.multiplyMM(scratch, 0, view, 0, model, 0)
        Matrix.multiplyMM(mvp, 0, projection, 0, scratch, 0)
        GLES20.glUniformMatrix4fv(mvpHandle, 1, false, mvp, 0)
        GLES20.glUniformMatrix4fv(modelHandle, 1, false, model, 0)
        GLES20.glUniform3f(GLES20.glGetUniformLocation(program, "uColor"), red, green, blue)
        vertices.position(0)
        GLES20.glVertexAttribPointer(positionHandle, 3, GLES20.GL_FLOAT, false, 24, vertices)
        GLES20.glEnableVertexAttribArray(positionHandle)
        vertices.position(3)
        GLES20.glVertexAttribPointer(normalHandle, 3, GLES20.GL_FLOAT, false, 24, vertices)
        GLES20.glEnableVertexAttribArray(normalHandle)
        indices.position(0)
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, indexCount, GLES20.GL_UNSIGNED_SHORT, indices)
    }

    private fun makeSphere() {
        val rows = 18; val cols = 24
        val data = ArrayList<Float>()
        for (i in 0..rows) {
            val lat = Math.PI * (-0.5 + i.toDouble() / rows)
            for (j in 0..cols) {
                val lon = 2.0 * Math.PI * j.toDouble() / cols
                val x = cos(lat) * cos(lon); val y = sin(lat); val z = cos(lat) * sin(lon)
                data.add(x.toFloat()); data.add(y.toFloat()); data.add(z.toFloat())
                data.add(x.toFloat()); data.add(y.toFloat()); data.add(z.toFloat())
            }
        }
        val idx = ArrayList<Short>()
        for (i in 0 until rows) for (j in 0 until cols) {
            val a = (i * (cols + 1) + j).toShort()
            val b = (a.toInt() + cols + 1).toShort()
            idx.add(a); idx.add(b); idx.add((a.toInt() + 1).toShort())
            idx.add((a.toInt() + 1).toShort()); idx.add(b); idx.add((b.toInt() + 1).toShort())
        }
        val vb = ByteBuffer.allocateDirect(data.size * 4).order(ByteOrder.nativeOrder())
        vertices = vb.asFloatBuffer().apply { data.forEach { put(it) }; position(0) }
        val ib = ByteBuffer.allocateDirect(idx.size * 2).order(ByteOrder.nativeOrder())
        indices = ib.asShortBuffer().apply { idx.forEach { put(it) }; position(0) }
        indexCount = idx.size
    }

    private fun linkProgram(vertex: String, fragment: String): Int {
        fun shader(type: Int, source: String): Int {
            val id = GLES20.glCreateShader(type)
            GLES20.glShaderSource(id, source); GLES20.glCompileShader(id)
            return id
        }
        val vs = shader(GLES20.GL_VERTEX_SHADER, vertex)
        val fs = shader(GLES20.GL_FRAGMENT_SHADER, fragment)
        return GLES20.glCreateProgram().also {
            GLES20.glAttachShader(it, vs); GLES20.glAttachShader(it, fs); GLES20.glLinkProgram(it)
        }
    }

    companion object {
        private const val VERTEX_SHADER = """
            uniform mat4 uMvp;
            uniform mat4 uModel;
            attribute vec3 aPosition;
            attribute vec3 aNormal;
            varying vec3 vNormal;
            void main() {
                gl_Position = uMvp * vec4(aPosition, 1.0);
                vNormal = normalize(mat3(uModel) * aNormal);
            }
        """
        private const val FRAGMENT_SHADER = """
            precision mediump float;
            uniform vec3 uColor;
            varying vec3 vNormal;
            void main() {
                vec3 light = normalize(vec3(-0.45, 0.8, 0.65));
                float diffuse = max(dot(normalize(vNormal), light), 0.0);
                float shade = 0.38 + diffuse * 0.62;
                gl_FragColor = vec4(uColor * shade, 1.0);
            }
        """
    }
}
