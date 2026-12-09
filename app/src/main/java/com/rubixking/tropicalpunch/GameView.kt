package com.rubixking.tropicalpunch

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.media.MediaPlayer
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import com.caverock.androidsvg.SVG
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

class Img(val bmp: Bitmap, val cx: Float, val cy: Float, val ppu: Float)

class GameView(context: Context) : SurfaceView(context), SurfaceHolder.Callback, Runnable {
    enum class Mode { STORY, MENU, GAME }

    companion object {
        const val MENU_MUSIC = "f053e6b11a5fda9ee70aac416caa3101.mp3"
        const val GAME_MUSIC = "e92bb9468319eb84e750438fd46c7f5c.mp3"
        const val MENU_BG = "9ef0c8af7ecc2f96e2f84c78060bdcc3.png"
        const val PLAY_BTN = "2406332149bbcbfcbe14d45d4d339c9b.png"
        const val SKIP_BTN = "2ae82bc37fd23801796e3a3b47d54083.svg"
        val ROW5 = listOf(
            "ce827129c5dab3de2d6b7865b3cca32d.png", "0b4e8027cccf0ba72218b774ff744521.png",
            "0214826eba50fca65229dfdd2af19d3a.png", "fb8571fe01e2fb9e10fc974312e0ad1a.png")
        val ROW4 = listOf(
            "480c7315ddb7aaf1ab128e9ef3d45916.png", "ee0abc505d9ce09ef2c19aab8b51b5e3.png",
            "d87ca2751d627c62d14c6102d1e493ec.png", "4dddf062f27e1176e6aa612d49611039.png")
        val STORY_BG = listOf(
            Triple("9cc44cf5f69f266ad491acfa3fb41b5a.svg", 240.991f, 180.180f),
            Triple("25b2c214a2a058bb36b45124f256dbcc.svg", 240.991f, 180.180f),
            Triple("bd65eed6265f6d278860879658670f5e.svg", 312.462f, 180.180f),
            Triple("051a28d8cb6d173066bad541d109f7c6.svg", 240.991f, 180.180f),
            Triple("c934ba4ed88e1294964f785e7924d716.svg", 240.991f, 180.180f),
            Triple("e30c075149e7abfec041a2e79ed5c366.svg", 240.991f, 180.180f),
            Triple("aa98c94eb0712ab44783f96f372248ce.svg", 240.991f, 180.180f),
            Triple("6b3356bde2cb4058a20d09fc1c5cc162.svg", 240.991f, 180.180f),
            Triple("c6f52d958a5c02fc09e147cc4b0ab0f8.svg", 240.991f, 180.180f),
            Triple("4671d4f969b1e72ad9034ecf40388717.svg", 240.991f, 180.180f))
        val STORY = listOf(
            Triple("78418fbf9fcc2397e8762b6ccf7b23ba.svg", 273.273f, 201.952f),
            Triple("50c816bbc57197d9fb4089faf43f537a.svg", 262.012f, 195.946f),
            Triple("2d44dc0b59c51fabc906b1bbfb67906c.svg", 273.273f, -121.173f),
            Triple("7f5bf3db4d74e5d3d97a792d5a1f0b72.svg", 273.273f, -121.173f),
            Triple("d005052045601e4cd4508cae046d333b.svg", 273.273f, -121.173f),
            Triple("e99b87890b7832b5cfc6eaab72dfb8e0.svg", 273.273f, 194.928f),
            Triple("42a8242274b8f9adc77b89f6546e590f.svg", 273.273f, -118.750f),
            Triple("356323cc376d4019ea261bc2be7c9031.svg", 273.273f, -118.750f),
            Triple("a5eeac082ad362348b07a3dadb03f3cb.svg", 273.273f, -117.750f),
            Triple("e4246720a06c45dbc4e22680ed26aa4e.svg", 273.273f, -117.750f),
            Triple("7651293569ced4fc3bf6f1516adca49e.svg", 273.273f, -119.750f),
            Triple("bf7d958048f8e4ef72b3b478f17600c2.svg", 273.273f, -123.072f),
            Triple("d2f01eb9c1c66df03ed71a6249848941.svg", 273.273f, -123.072f),
            Triple("801aebe7ba41434a56e24c4467859eab.svg", 273.273f, -121.750f),
            Triple("df4609a69db10a8967a5bab6b6282fef.svg", 273.273f, -119.750f),
            Triple("49181dc8053381899f45c2988528c1ca.svg", 262.012f, 197.658f),
            Triple("488abc824c4af48103a39f3df907f1b0.svg", 262.012f, 197.658f),
            Triple("9d69d1506f723fa658078b5c1f6a17ce.svg", 262.012f, 197.658f),
            Triple("c34e0153e8d43d9fa63bc232031dec70.svg", 262.012f, 197.658f),
            Triple("0b61117f91896578969201bb4234bd50.svg", 262.012f, 197.658f))
        val PLAYER = mapOf(
            "left" to Triple("77933bc6cabe2be970d7c30d6ada5ff3.png", 150f, 300f),
            "up" to Triple("4a26533a730767fe3d4a5ca8979c2215.png", 300f, 90f),
            "down" to Triple("fa29a1913cfda688822b070000585f45.png", 300f, 90f),
            "right" to Triple("792c6cda033535b5d514cc866089f4e4.png", 150f, 300f))
        val BARRIERS = intArrayOf(0x60a5d7, 0x5c6d6a, 0x8a6a31, 0xffba24)
    }

    private var thread: Thread? = null
    @Volatile private var running = false
    private val cache = HashMap<String, Img>()
    private val masks = HashMap<String, BooleanArray>()
    private val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
    private val hud = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 36f }
    private val padOff = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(80, 255, 255, 255) }
    private val padOn = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(170, 255, 255, 255) }
    private var music: MediaPlayer? = null

    private var sc = 1f
    private var ox = 0f
    private var oy = 0f

    @Volatile private var mode = Mode.STORY
    private var storyIdx = 0
    private var storyPhase = 0
    private var storyT = 0f
    private var ghost = 0f
    private var bright = 1f

    private var col = 1
    private var row = 5
    private var px = -39f
    private var py = -114f
    private var facing = "up"
    private var helf = 8
    private var stamina = 12

    private val tx = FloatArray(10)
    private val ty = FloatArray(10)
    @Volatile private var tn = 0
    @Volatile private var tapX = Float.NaN
    @Volatile private var tapY = Float.NaN

    init { holder.addCallback(this) }

    override fun surfaceCreated(h: SurfaceHolder) {
        running = true
        playForMode()
        thread = Thread(this).also { it.start() }
    }

    override fun surfaceChanged(h: SurfaceHolder, f: Int, w: Int, hh: Int) {}

    override fun surfaceDestroyed(h: SurfaceHolder) {
        running = false
        thread?.join()
        music?.release()
        music = null
    }

    private fun playMusic(file: String) {
        music?.release()
        val afd = context.assets.openFd(file)
        music = MediaPlayer().apply {
            setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            isLooping = true
            prepare()
            start()
        }
        afd.close()
    }

    private fun playForMode() {
        try { playMusic(if (mode == Mode.GAME) GAME_MUSIC else MENU_MUSIC) } catch (e: Exception) { }
    }

    private fun png(file: String, cx: Float, cy: Float, res: Float): Img =
        cache.getOrPut(file) {
            val b = context.assets.open(file).use { BitmapFactory.decodeStream(it) }
            Img(b, cx, cy, res)
        }

    private fun svg(file: String, cx: Float, cy: Float): Img =
        cache.getOrPut(file) {
            val s = SVG.getFromAsset(context.assets, file)
            val k = 2f
            val b = Bitmap.createBitmap(max(1, (s.documentWidth * k).toInt()), max(1, (s.documentHeight * k).toInt()), Bitmap.Config.ARGB_8888)
            val c = Canvas(b)
            c.scale(k, k)
            s.renderToCanvas(c)
            Img(b, cx * k, cy * k, k)
        }

    private fun bgFile(): String = if (row == 5) ROW5[col - 1] else ROW4[col - 1]
    private fun bg(file: String): Img = png(file, 480f, 360f, 2f)

    private fun playerImg(): Img {
        val t = PLAYER.getValue(facing)
        return png(t.first, t.second, t.third, 2f)
    }

    private fun storyBackdrop(num: Int): Int = when {
        num <= 5 -> 0
        num <= 7 -> 1
        num == 8 -> 2
        num == 9 -> 3
        num == 10 -> 4
        num == 11 -> 5
        num == 12 -> 6
        num == 13 -> 7
        num == 14 -> 8
        else -> 9
    }

    private fun barrier(p: Int): Boolean {
        if ((p ushr 24) < 200) return false
        val r = (p shr 16) and 0xF8
        val g = (p shr 8) and 0xF8
        val b = p and 0xF8
        for (t in BARRIERS) {
            if (r == ((t shr 16) and 0xF8) && g == ((t shr 8) and 0xF8) && b == (t and 0xF8)) return true
        }
        return false
    }

    private fun mask(file: String): BooleanArray = masks.getOrPut(file) {
        val b = bg(file).bmp
        val w = b.width
        val h = b.height
        val px = IntArray(w * h)
        b.getPixels(px, 0, w, 0, 0, w, h)
        val m = BooleanArray(480 * 360)
        for (j in 0 until 360) {
            for (i in 0 until 480) {
                m[j * 480 + i] = barrier(px[(j * h / 360) * w + (i * w / 480)])
            }
        }
        m
    }

    private fun solid(m: BooleanArray, x: Float, y: Float): Boolean {
        val i = floor(x + 240f).toInt()
        val j = floor(180f - y).toInt()
        if (i < 0 || j < 0 || i >= 480 || j >= 360) return false
        return m[j * 480 + i]
    }

    private fun blocked(m: BooleanArray, x: Float, y: Float): Boolean =
        solid(m, x - 8f, y - 6f) || solid(m, x + 8f, y - 6f) ||
            solid(m, x - 8f, y + 6f) || solid(m, x + 8f, y + 6f) || solid(m, x, y)

    private fun padR(): Float = height * 0.11f
    private fun padCx(): Float = padR() * 2.4f
    private fun padCy(): Float = height - padR() * 2.6f

    private fun dirCenter(d: Int): FloatArray {
        val r = padR() * 1.7f
        return when (d) {
            1 -> floatArrayOf(padCx(), padCy() - r)
            2 -> floatArrayOf(padCx(), padCy() + r)
            3 -> floatArrayOf(padCx() - r, padCy())
            else -> floatArrayOf(padCx() + r, padCy())
        }
    }

    private fun held(d: Int): Boolean {
        val c = dirCenter(d)
        val r = padR() * 1.05f
        for (i in 0 until tn) {
            val dx = tx[i] - c[0]
            val dy = ty[i] - c[1]
            if (dx * dx + dy * dy <= r * r) return true
        }
        return false
    }

    private fun hitImg(im: Img, x: Float, y: Float, size: Float, tapx: Float, tapy: Float): Boolean {
        val k = size / 100f / im.ppu
        val left = x - im.cx * k
        val top = y + im.cy * k
        return tapx >= left && tapx <= left + im.bmp.width * k && tapy <= top && tapy >= top - im.bmp.height * k
    }

    private fun onTap(x: Float, y: Float) {
        if (mode == Mode.STORY) {
            if (hitImg(svg(SKIP_BTN, 46.688f, 29.402f), 200f, 150f, 100f, x, y)) {
                goMenu()
            } else if (storyPhase == 0) {
                if (storyIdx == 18) { storyPhase = 3; storyT = 0f }
                else if (storyIdx < 18) { storyPhase = 1; storyT = 0f }
            }
        } else if (mode == Mode.MENU) {
            if (hitImg(png(PLAY_BTN, 480f, 240f, 2f), 100f, -130f, 40f, x, y)) startGame()
        }
    }

    private fun goMenu() {
        mode = Mode.MENU
        bright = 1f
        ghost = 0f
        playForMode()
    }

    private fun startGame() {
        mode = Mode.GAME
        col = 1; row = 5
        px = -39f; py = -114f
        facing = "up"
        helf = 8; stamina = 12
        playForMode()
    }

    private fun update(dt: Float) {
        val X = tapX
        val Y = tapY
        if (!X.isNaN()) {
            tapX = Float.NaN
            onTap((X - ox) / sc - 240f, 180f - (Y - oy) / sc)
        }
        when (mode) {
            Mode.STORY -> {
                storyT += dt
                when (storyPhase) {
                    1 -> { ghost = min(1f, storyT); if (storyT >= 1f) { storyIdx++; storyPhase = 2; storyT = 0f } }
                    2 -> { ghost = 1f - min(1f, storyT); if (storyT >= 1f) { storyPhase = 0; ghost = 0f } }
                    3 -> { bright = 1f - min(1f, storyT / 0.8f); if (storyT >= 0.8f) { storyIdx++; storyPhase = 4; storyT = 0f } }
                    4 -> { if (storyT >= 1f) goMenu() }
                }
            }
            Mode.GAME -> updateGame(dt)
            else -> {}
        }
    }

    private fun updateGame(dt: Float) {
        val step = 300f * dt
        var dx = 0f
        var dy = 0f
        when {
            held(1) -> { dy = step; facing = "up" }
            held(2) -> { dy = -step; facing = "down" }
            held(3) -> { dx = -step; facing = "left" }
            held(4) -> { dx = step; facing = "right" }
        }
        val m = mask(bgFile())
        val stuck = blocked(m, px, py)
        if (dx != 0f && (stuck || !blocked(m, px + dx, py))) px += dx
        if (dy != 0f && (stuck || !blocked(m, px, py + dy))) py += dy
        if (px > 230f && col < 4) { col++; px = -180f }
        else if (px < -230f && col > 1) { col--; px = 180f }
        if (py > 180f && row == 5) { row = 4; py = -170f }
        else if (py < -180f && row == 4) { row = 5; py = 170f }
        px = px.coerceIn(-235f, 235f)
        py = py.coerceIn(-185f, 185f)
    }

    private fun draw(c: Canvas, im: Img, x: Float, y: Float, size: Float = 100f, alpha: Float = 1f, br: Float = 1f) {
        val k = sc * size / 100f / im.ppu
        paint.alpha = (alpha * 255f).toInt().coerceIn(0, 255)
        paint.colorFilter = if (br < 1f) ColorMatrixColorFilter(ColorMatrix(floatArrayOf(
            br, 0f, 0f, 0f, 0f, 0f, br, 0f, 0f, 0f, 0f, 0f, br, 0f, 0f, 0f, 0f, 0f, 1f, 0f))) else null
        c.save()
        c.translate(ox + (240f + x) * sc, oy + (180f - y) * sc)
        c.scale(k, k)
        c.drawBitmap(im.bmp, -im.cx, -im.cy, paint)
        c.restore()
    }

    private fun render(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        sc = min(w / 480f, h / 360f)
        ox = (w - 480f * sc) / 2f
        oy = (h - 360f * sc) / 2f
        c.drawColor(Color.BLACK)
        c.save()
        c.clipRect(ox, oy, ox + 480f * sc, oy + 360f * sc)
        when (mode) {
            Mode.STORY -> {
                val b = STORY_BG[storyBackdrop(storyIdx + 1)]
                draw(c, svg(b.first, b.second, b.third), 0f, 0f, 100f, 1f, bright)
                val s = STORY[min(storyIdx, 19)]
                draw(c, svg(s.first, s.second, s.third), -1f, -3f, 100f, 1f - ghost, bright)
                draw(c, svg(SKIP_BTN, 46.688f, 29.402f), 200f, 150f)
            }
            Mode.MENU -> {
                draw(c, png(MENU_BG, 475f, 360f, 2f), 0f, 0f)
                draw(c, png(PLAY_BTN, 480f, 240f, 2f), 100f, -130f, 40f)
            }
            Mode.GAME -> {
                draw(c, bg(bgFile()), 0f, 0f)
                draw(c, playerImg(), px, py, 15f)
                c.drawText("Helf " + helf + "   Stamina " + stamina, ox + 16f, oy + 40f, hud)
            }
        }
        c.restore()
        if (mode == Mode.GAME) {
            val r = padR()
            for (d in 1..4) {
                val p = dirCenter(d)
                c.drawCircle(p[0], p[1], r, if (held(d)) padOn else padOff)
            }
            c.drawCircle(width - r * 2.4f, height - r * 2.6f, r * 1.1f, padOff)
        }
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        val a = e.actionMasked
        val lifted = a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_POINTER_UP
        var n = 0
        if (a != MotionEvent.ACTION_CANCEL) {
            for (i in 0 until min(e.pointerCount, 10)) {
                if (lifted && i == e.actionIndex) continue
                tx[n] = e.getX(i)
                ty[n] = e.getY(i)
                n++
            }
        }
        tn = n
        if (a == MotionEvent.ACTION_DOWN || a == MotionEvent.ACTION_POINTER_DOWN) {
            tapX = e.getX(e.actionIndex)
            tapY = e.getY(e.actionIndex)
        }
        return true
    }

    override fun run() {
        var last = System.nanoTime()
        while (running) {
            val now = System.nanoTime()
            val dt = min(0.05f, (now - last) / 1e9f)
            last = now
            try {
                update(dt)
                val c = holder.lockCanvas()
                if (c != null) {
                    try { render(c) } finally { holder.unlockCanvasAndPost(c) }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            try { Thread.sleep(10) } catch (e: InterruptedException) { }
        }
    }
}
