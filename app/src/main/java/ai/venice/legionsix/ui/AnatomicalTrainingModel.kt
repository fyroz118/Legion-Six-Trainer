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
                renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
            }
        },
        update = { view -> view.update(mode, paused) }
    )
}

private class TrainingModelSurface(
    context: Context,
    mode: String,
    paused: Boolean
) : GLSurfaceView(context) {
    private val anatomyRenderer = AnatomyRenderer(mode, paused)
    init {
        setEGLContextClientVersion(2)
        setRenderer(anatomyRenderer)
    }
    fun update(newMode: String, isPaused: Boolean) {
        queueEvent { anatomyRenderer.setState(newMode, isPaused) }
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
        if (lastTime != 0L && !paused) phase += ((now - lastTime) / 1_000_000_000f) * 1.8f
        lastTime = now
        val cycle = (sin(phase) + 1f) * 0.5f
        val moving = if (paused || mode == "RECOVER") 0f else cycle
        val squat = mode == "SQUAT"
        val lunge = mode == "LUNGE"
        val push = mode == "PUSH_UP"
        val plank = mode == "PLANK"
        val sidePlank = mode == "SIDE_PLANK"
        val bridge = mode == "BRIDGE"
        val deadBug = mode == "DEAD_BUG"
        val hinge = mode == "HIP_HINGE"
        val row = mode == "ROW"
        val pull = mode == "PULL"
        val carry = mode == "CARRY"
        val run = mode == "RUN"
        val landing = mode == "LANDING"
        val calf = mode == "CALF_RAISE"
        val combat = mode == "GUARD_FOOTWORK"

        // Ground plane and shadow.
        ellipsoid(0f, 0.015f, 0f, 0.82f, 0.025f, 0.40f, 0.16f, 0.18f, 0.20f)

        if (push || plank || sidePlank) {
            // Horizontal closed-chain position: head, trunk, pelvis and straight legs.
            val dip = if (push) moving * 0.13f else 0f
            val z = if (sidePlank) 0.10f else 0f
            segment(-0.72f, 0.48f - dip, z, 0.42f, 0.48f - dip, z, 0.235f, 0.19f, 0.68f, 0.70f, 0.72f)
            ellipsoid(0.58f, 0.55f - dip, z, 0.19f, 0.20f, 0.18f, 0.76f, 0.77f, 0.79f)
            ellipsoid(-0.28f, 0.48f - dip, z, 0.25f, 0.18f, 0.20f, 0.57f, 0.59f, 0.62f)
            for (side in listOf(-1f, 1f)) {
                val footZ = z + side * if (sidePlank) 0.10f else 0.055f
                segment(-0.68f, 0.47f - dip, footZ, -1.02f, 0.15f, footZ, 0.095f, 0.10f, 0.58f, 0.60f, 0.63f)
                ellipsoid(-1.05f, 0.12f, footZ, 0.14f, 0.07f, 0.09f, 0.42f, 0.44f, 0.47f)
                val elbowY = if (push) 0.20f + dip else 0.16f
                val handY = if (push) 0.12f else 0.14f
                segment(0.28f, 0.48f - dip, side * 0.16f, 0.28f, elbowY, side * 0.25f, 0.09f, 0.09f, 0.61f, 0.63f, 0.66f)
                segment(0.28f, elbowY, side * 0.25f, 0.28f, handY, side * 0.28f, 0.075f, 0.075f, 0.65f, 0.67f, 0.70f)
                ellipsoid(0.28f, handY, side * 0.28f, 0.10f, 0.055f, 0.08f, 0.72f, 0.73f, 0.75f)
            }
            return
        }

        if (bridge || deadBug) {
            // Supine core position. Bridge alternates hip lift; dead bug alternates opposite limbs.
            val hipLift = if (bridge) moving * 0.30f else 0.02f
            segment(-0.68f, 0.34f, 0f, 0.30f, 0.34f + hipLift, 0f, 0.22f, 0.18f, 0.68f, 0.70f, 0.72f)
            ellipsoid(0.48f, 0.43f, 0f, 0.18f, 0.19f, 0.17f, 0.76f, 0.77f, 0.79f)
            ellipsoid(-0.34f, 0.32f + hipLift, 0f, 0.24f, 0.18f, 0.18f, 0.58f, 0.60f, 0.63f)
            for (side in listOf(-1f, 1f)) {
                val kneeX = if (bridge) -0.12f else -0.05f + side * moving * 0.18f
                val kneeY = if (bridge) 0.65f else 0.60f + moving * 0.10f
                segment(-0.40f, 0.32f + hipLift, side * 0.11f, kneeX, kneeY, side * 0.13f, 0.12f, 0.11f, 0.60f, 0.62f, 0.65f)
                segment(kneeX, kneeY, side * 0.13f, -0.75f, 0.12f, side * 0.14f, 0.10f, 0.10f, 0.57f, 0.59f, 0.62f)
                val armX = if (deadBug) 0.72f - moving * 0.22f else 0.25f
                segment(0.20f, 0.38f, side * 0.13f, armX, 0.15f + moving * 0.15f, side * 0.20f, 0.075f, 0.075f, 0.62f, 0.64f, 0.67f)
            }
            return
        }

        // Upright articulated body. Each exercise changes joint locations, not just a label.
        val bob = if (run || landing || calf) sin(phase * 2f) * 0.10f else 0f
        val drop = when {
            squat -> 0.18f + moving * 0.28f
            lunge -> 0.20f + moving * 0.06f
            else -> 0f
        }
        val lean = when {
            hinge -> 0.42f
            row -> 0.12f
            else -> 0f
        }
        val hipX = if (hinge) 0.10f else 0f
        val hipY = 0.91f - drop + bob
        val shoulderX = hipX + lean
        val shoulderY = 1.68f - drop * 0.55f + bob
        segment(hipX, hipY, 0f, shoulderX, shoulderY, 0f, 0.26f, 0.19f, 0.66f, 0.68f, 0.71f)
        ellipsoid(hipX, hipY, 0f, 0.29f, 0.22f, 0.19f, 0.56f, 0.58f, 0.61f)
        // Anatomical torso silhouette: trapezius/neck, broad upper chest, tapered waist.
        segment(shoulderX, shoulderY + 0.18f, 0f, hipX, hipY + 0.10f, 0f, 0.15f, 0.14f, 0.19f, 0.20f, 0.22f)
        ellipsoid(shoulderX, shoulderY - 0.12f, 0f, 0.36f, 0.40f, 0.205f, 0.69f, 0.71f, 0.73f)
        // Dark fitted training suit with sculpted pectoral, abdominal and oblique panels.
        ellipsoid(shoulderX - 0.13f, shoulderY - 0.12f, 0.195f, 0.19f, 0.17f, 0.055f, 0.24f, 0.25f, 0.27f)
        ellipsoid(shoulderX + 0.13f, shoulderY - 0.12f, 0.195f, 0.19f, 0.17f, 0.055f, 0.24f, 0.25f, 0.27f)
        ellipsoid(hipX, hipY + 0.24f, 0.17f, 0.20f, 0.23f, 0.045f, 0.22f, 0.23f, 0.25f)
        ellipsoid(hipX - 0.20f, hipY + 0.05f, 0.02f, 0.12f, 0.20f, 0.13f, 0.18f, 0.19f, 0.21f)
        ellipsoid(hipX + 0.20f, hipY + 0.05f, 0.02f, 0.12f, 0.20f, 0.13f, 0.18f, 0.19f, 0.21f)
        segment(shoulderX - 0.27f, shoulderY + 0.03f, 0.19f, shoulderX + 0.27f, shoulderY + 0.03f, 0.19f, 0.018f, 0.018f, 0.58f, 0.12f, 0.10f)
        ellipsoid(shoulderX - 0.29f, shoulderY - 0.02f, 0.02f, 0.16f, 0.18f, 0.16f, 0.18f, 0.19f, 0.21f)
        ellipsoid(shoulderX + 0.29f, shoulderY - 0.02f, 0.02f, 0.16f, 0.18f, 0.16f, 0.18f, 0.19f, 0.21f)

        // Exposed head, dark hair, red headband, glasses and lower-face covering.
        ellipsoid(shoulderX, shoulderY + 0.49f, 0f, 0.20f, 0.23f, 0.18f, 1.0f, 0.69f, 0.50f)
        ellipsoid(shoulderX, shoulderY + 0.64f, -0.005f, 0.205f, 0.12f, 0.18f, 0.035f, 0.035f, 0.04f)
        ellipsoid(shoulderX, shoulderY + 0.53f, 0.17f, 0.205f, 0.055f, 0.035f, 0.72f, 0.10f, 0.09f)
        ellipsoid(shoulderX, shoulderY + 0.40f, 0.166f, 0.17f, 0.105f, 0.045f, 0.035f, 0.04f, 0.05f)
        // Glasses: brow line and two lens frames on the front-facing plane.
        segment(shoulderX - 0.19f, shoulderY + 0.50f, 0.19f, shoulderX + 0.19f, shoulderY + 0.50f, 0.19f, 0.018f, 0.018f, 0.025f, 0.025f, 0.03f)
        ellipsoid(shoulderX - 0.09f, shoulderY + 0.50f, 0.19f, 0.085f, 0.055f, 0.018f, 0.08f, 0.09f, 0.10f)
        ellipsoid(shoulderX + 0.09f, shoulderY + 0.50f, 0.19f, 0.085f, 0.055f, 0.018f, 0.08f, 0.09f, 0.10f)
        segment(shoulderX - 0.015f, shoulderY + 0.50f, 0.205f, shoulderX + 0.015f, shoulderY + 0.50f, 0.205f, 0.012f, 0.012f, 0.035f, 0.035f, 0.04f)

        for (side in listOf(-1f, 1f)) {
            val sx = shoulderX + side * 0.30f
            val armOut = if (combat) 0.18f else 0f
            val elbowX = when {
                pull -> shoulderX + side * 0.42f
                row -> shoulderX + side * 0.24f
                combat -> shoulderX + side * 0.22f
                else -> shoulderX + side * (0.48f + armOut)
            }
            val elbowY = when {
                pull -> shoulderY + 0.35f
                row -> shoulderY - 0.12f
                combat -> shoulderY - 0.10f
                else -> shoulderY - 0.28f
            }
            val handX = when {
                pull -> shoulderX + side * 0.38f
                row -> shoulderX - side * 0.02f
                combat -> shoulderX - side * 0.04f
                carry -> shoulderX + side * 0.40f
                else -> shoulderX + side * 0.52f
            }
            val handY = when {
                pull -> shoulderY + 0.60f
                row -> shoulderY - 0.12f + moving * 0.10f
                combat -> shoulderY + 0.08f
                else -> shoulderY - 0.60f
            }
            // Deltoid cap and upper-arm/forearm muscle masses follow the joint chain.
            ellipsoid(sx, shoulderY - 0.03f, side * 0.02f, 0.145f, 0.16f, 0.14f, 0.18f, 0.19f, 0.21f)
            segment(sx, shoulderY - 0.02f, 0f, elbowX, elbowY, side * 0.03f, 0.105f, 0.10f, 0.61f, 0.63f, 0.66f)
            val upperMidX = (sx + elbowX) * 0.5f
            val upperMidY = (shoulderY - 0.02f + elbowY) * 0.5f
            ellipsoid(upperMidX, upperMidY, side * 0.045f, 0.105f, 0.16f, 0.105f, 0.20f, 0.21f, 0.23f)
            ellipsoid(elbowX, elbowY, side * 0.03f, 0.10f, 0.11f, 0.10f, 0.65f, 0.67f, 0.69f)
            segment(elbowX, elbowY, side * 0.03f, handX, handY, side * 0.08f, 0.075f, 0.08f, 0.66f, 0.68f, 0.71f)
            val foreMidX = (elbowX + handX) * 0.5f
            val foreMidY = (elbowY + handY) * 0.5f
            ellipsoid(foreMidX, foreMidY, side * 0.055f, 0.078f, 0.14f, 0.078f, 0.20f, 0.21f, 0.23f)
            ellipsoid(handX, handY, side * 0.08f, 0.085f, 0.10f, 0.065f, 0.73f, 0.74f, 0.76f)

            val kneeX = when {
                lunge && side < 0f -> -0.42f
                lunge -> 0.30f
                squat -> side * 0.26f
                run -> side * (0.20f + moving * 0.14f)
                else -> side * 0.18f
            }
            val kneeY = when {
                squat -> 0.47f - drop * 0.35f
                lunge -> if (side < 0f) 0.42f else 0.55f
                run -> 0.50f + side * moving * 0.18f
                else -> 0.49f
            }
            val footX = when {
                lunge && side < 0f -> -0.58f
                lunge -> 0.48f
                run -> kneeX + side * moving * 0.10f
                else -> side * 0.20f
            }
            val footY = when {
                run -> 0.10f + side * moving * 0.22f
                landing -> 0.10f + bob
                calf -> 0.10f + moving * 0.10f
                else -> 0.10f
            }
            segment(hipX + side * 0.14f, hipY - 0.05f, 0f, kneeX, kneeY, side * 0.02f, 0.14f, 0.13f, 0.60f, 0.62f, 0.65f)
            val thighMidX = (hipX + side * 0.14f + kneeX) * 0.5f
            val thighMidY = (hipY - 0.05f + kneeY) * 0.5f
            ellipsoid(thighMidX, thighMidY, side * 0.045f, 0.15f, 0.22f, 0.13f, 0.20f, 0.21f, 0.23f)
            ellipsoid(kneeX, kneeY, side * 0.02f, 0.12f, 0.13f, 0.12f, 0.65f, 0.67f, 0.69f)
            segment(kneeX, kneeY, side * 0.02f, footX, footY + 0.10f, side * 0.06f, 0.105f, 0.10f, 0.57f, 0.59f, 0.62f)
            val calfMidX = (kneeX + footX) * 0.5f
            val calfMidY = (kneeY + footY + 0.10f) * 0.5f
            ellipsoid(calfMidX, calfMidY, side * 0.07f, 0.105f, 0.17f, 0.10f, 0.19f, 0.20f, 0.22f)
            ellipsoid(footX, footY, side * 0.14f, 0.12f, 0.07f, 0.20f, 0.42f, 0.44f, 0.47f)
        }
    }

    private fun ellipsoid(x: Float, y: Float, z: Float, rx: Float, ry: Float, rz: Float, r: Float, g: Float, b: Float) {
        Matrix.setIdentityM(model, 0)
        Matrix.translateM(model, 0, x, y, z)
        Matrix.scaleM(model, 0, rx, ry, rz)
        draw(r, g, b)
    }

    private fun segment(ax: Float, ay: Float, az: Float, bx: Float, by: Float, bz: Float,
                        radius: Float, depth: Float, red: Float, green: Float, blue: Float) {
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
        Matrix.scaleM(model, 0, radius, length * 0.58f, depth)
        draw(red, green, blue)
    }

    private fun draw(red: Float, green: Float, blue: Float) {
        Matrix.multiplyMM(scratch, 0, view, 0, model, 0)
        Matrix.multiplyMM(mvp, 0, projection, 0, scratch, 0)
        GLES20.glUniformMatrix4fv(mvpHandle, 1, false, mvp, 0)
        GLES20.glUniformMatrix4fv(modelHandle, 1, false, model, 0)
        // Palette: bright warm values are exposed skin, red values are headband/seams,
        // and the former grey mannequin surfaces become matte black technical fabric.
        val isSkin = red > 0.90f && green > 0.50f
        val isAccent = red > 0.50f && green < 0.30f
        val fabricR = if (red < 0.30f) red else if (isSkin) red else if (isAccent) red else 0.075f
        val fabricG = if (red < 0.30f) green else if (isSkin) green else if (isAccent) green else 0.085f
        val fabricB = if (red < 0.30f) blue else if (isSkin) blue else if (isAccent) blue else 0.095f
        GLES20.glUniform3f(GLES20.glGetUniformLocation(program, "uColor"), fabricR, fabricG, fabricB)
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
                float shade = 0.34 + diffuse * 0.66;
                vec3 halfVector = normalize(light + vec3(0.0, 0.0, 1.0));
                float highlight = pow(max(dot(normalize(vNormal), halfVector), 0.0), 18.0) * 0.10;
                gl_FragColor = vec4(uColor * shade + vec3(highlight), 1.0);
            }
        """
    }
}
