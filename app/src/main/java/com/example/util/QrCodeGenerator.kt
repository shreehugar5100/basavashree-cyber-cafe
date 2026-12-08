package com.example.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint

/**
 * Pure-Kotlin ISO/IEC 18004 QR Code Generator (Byte mode, Version 3-M and Version 4-L).
 * Generates crisp, 100% offline-scannable QR Bitmaps with Reed-Solomon error correction
 * for URLs up to 78 bytes (such as https://qrseprint.in/print/SHOP_2B081C6F).
 */
object QrCodeGenerator {

    private val gfExp = IntArray(512)
    private val gfLog = IntArray(256)

    init {
        var x = 1
        for (i in 0 until 255) {
            gfExp[i] = x
            gfLog[x] = i
            x = x shl 1
            if (x and 0x100 != 0) {
                x = x xor 0x11D
            }
        }
        for (i in 255 until 512) {
            gfExp[i] = gfExp[i - 255]
        }
    }

    private fun gfMul(a: Int, b: Int): Int {
        if (a == 0 || b == 0) return 0
        return gfExp[gfLog[a] + gfLog[b]]
    }

    private fun rsGeneratorPoly(ecCount: Int): IntArray {
        var poly = intArrayOf(1)
        for (i in 0 until ecCount) {
            val next = IntArray(poly.size + 1)
            val root = gfExp[i]
            for (j in poly.indices) {
                next[j] = next[j] xor poly[j]
                next[j + 1] = next[j + 1] xor gfMul(poly[j], root)
            }
            poly = next
        }
        return poly
    }

    private fun computeReedSolomon(data: ByteArray, ecCount: Int): ByteArray {
        val gen = rsGeneratorPoly(ecCount)
        val remainder = IntArray(ecCount)
        for (b in data) {
            val factor = (b.toInt() and 0xFF) xor remainder[0]
            for (j in 0 until ecCount - 1) {
                remainder[j] = remainder[j + 1]
            }
            remainder[ecCount - 1] = 0
            if (factor != 0) {
                for (j in 0 until ecCount) {
                    remainder[j] = remainder[j] xor gfMul(gen[j + 1], factor)
                }
            }
        }
        return ByteArray(ecCount) { remainder[it].toByte() }
    }

    private data class QrSpec(
        val version: Int,
        val size: Int,
        val dataCodewords: Int,
        val ecCodewords: Int,
        val alignmentCenter: Int,
        val formatBitsMask0: Int // 15-bit format string for Mask 0
    )

    // Version 3-M: capacity 42 bytes, 29x29, format(M=00, mask=000) = 0x5412
    private val V3_M = QrSpec(
        version = 3,
        size = 29,
        dataCodewords = 44,
        ecCodewords = 26,
        alignmentCenter = 22,
        formatBitsMask0 = 0x5412
    )

    // Version 4-L: capacity 78 bytes, 33x33, format(L=01, mask=000) = 0x77C4
    private val V4_L = QrSpec(
        version = 4,
        size = 33,
        dataCodewords = 80,
        ecCodewords = 20,
        alignmentCenter = 26,
        formatBitsMask0 = 0x77C4
    )

    fun generateMatrix(text: String): Array<BooleanArray> {
        val payload = text.toByteArray(Charsets.UTF_8)
        val spec = if (payload.size <= 42) V3_M else V4_L
        val safePayload = if (payload.size > 78) payload.copyOf(78) else payload

        // 1. Encode Byte-mode bitstream
        val bits = ArrayList<Boolean>(spec.dataCodewords * 8)
        fun appendBits(value: Int, count: Int) {
            for (i in count - 1 downTo 0) {
                bits.add(((value ushr i) and 1) != 0)
            }
        }

        appendBits(0b0100, 4) // Byte mode indicator
        appendBits(safePayload.size, 8) // Character count (8 bits for V1-V9)
        for (b in safePayload) {
            appendBits(b.toInt() and 0xFF, 8)
        }
        // Terminator (up to 4 zero bits)
        val maxDataBits = spec.dataCodewords * 8
        val terminatorCount = minOf(4, maxDataBits - bits.size)
        repeat(terminatorCount) { bits.add(false) }
        // Pad to byte boundary
        while (bits.size % 8 != 0) {
            bits.add(false)
        }

        val dataBytes = ByteArray(spec.dataCodewords)
        val filledBytes = bits.size / 8
        for (i in 0 until filledBytes) {
            var v = 0
            for (b in 0 until 8) {
                v = (v shl 1) or if (bits[i * 8 + b]) 1 else 0
            }
            dataBytes[i] = v.toByte()
        }
        // Pad codewords 0xEC, 0x11 alternating
        val padSeq = intArrayOf(0xEC, 0x11)
        var padIdx = 0
        for (i in filledBytes until spec.dataCodewords) {
            dataBytes[i] = padSeq[padIdx % 2].toByte()
            padIdx++
        }

        // 2. Append Reed-Solomon Error Correction codewords (single block)
        val ecBytes = computeReedSolomon(dataBytes, spec.ecCodewords)
        val fullCodewords = ByteArray(dataBytes.size + ecBytes.size)
        dataBytes.copyInto(fullCodewords, 0)
        ecBytes.copyInto(fullCodewords, dataBytes.size)

        // 3. Build function modules matrix
        val n = spec.size
        val modules = Array(n) { BooleanArray(n) }
        val isFunction = Array(n) { BooleanArray(n) }

        fun setFunc(r: Int, c: Int, dark: Boolean) {
            if (r in 0 until n && c in 0 until n) {
                modules[r][c] = dark
                isFunction[r][c] = true
            }
        }

        // Finder patterns + separators
        fun drawFinder(top: Int, left: Int) {
            for (dr in -1..7) {
                for (dc in -1..7) {
                    val r = top + dr
                    val c = left + dc
                    if (r !in 0 until n || c !in 0 until n) continue
                    val inBox = dr in 0..6 && dc in 0..6
                    val dark = inBox && (
                        dr == 0 || dr == 6 || dc == 0 || dc == 6 ||
                            (dr in 2..4 && dc in 2..4)
                        )
                    setFunc(r, c, dark)
                }
            }
        }
        drawFinder(0, 0)
        drawFinder(0, n - 7)
        drawFinder(n - 7, 0)

        // Alignment pattern (5x5 centered at alignmentCenter)
        val ac = spec.alignmentCenter
        for (dr in -2..2) {
            for (dc in -2..2) {
                val dist = maxOf(kotlin.math.abs(dr), kotlin.math.abs(dc))
                setFunc(ac + dr, ac + dc, dist != 1)
            }
        }

        // Timing patterns
        for (i in 8 until n - 8) {
            setFunc(6, i, i % 2 == 0)
            setFunc(i, 6, i % 2 == 0)
        }

        // Dark module
        setFunc(4 * spec.version + 9, 8, true)

        // Reserve & write format info (Mask 0)
        val fmt = spec.formatBitsMask0
        fun fmtBit(idx: Int): Boolean = ((fmt ushr (14 - idx)) and 1) != 0

        // First copy around top-left finder
        for (i in 0..5) setFunc(8, i, fmtBit(i))
        setFunc(8, 7, fmtBit(6))
        setFunc(8, 8, fmtBit(7))
        setFunc(7, 8, fmtBit(8))
        for (i in 9..14) setFunc(14 - i, 8, fmtBit(i))

        // Second copy along bottom-left and top-right
        for (i in 0..6) setFunc(n - 1 - i, 8, fmtBit(i))
        for (i in 7..14) setFunc(8, n - 15 + i, fmtBit(i))

        // 4. Zigzag data placement with Mask 0: (r + c) % 2 == 0
        var bitIndex = 0
        val totalBits = fullCodewords.size * 8
        var col = n - 1
        var upward = true
        while (col > 0) {
            if (col == 6) col-- // Skip vertical timing column
            for (step in 0 until n) {
                val r = if (upward) n - 1 - step else step
                for (dx in 0..1) {
                    val c = col - dx
                    if (!isFunction[r][c]) {
                        val rawBit = if (bitIndex < totalBits) {
                            val byteVal = fullCodewords[bitIndex / 8].toInt() and 0xFF
                            ((byteVal ushr (7 - (bitIndex % 8))) and 1) != 0
                        } else {
                            false
                        }
                        bitIndex++
                        val mask = ((r + c) % 2 == 0)
                        modules[r][c] = rawBit xor mask
                    }
                }
            }
            col -= 2
            upward = !upward
        }

        return modules
    }

    fun generateBitmap(
        text: String,
        sizePx: Int = 640,
        foregroundColor: Int = Color.BLACK,
        backgroundColor: Int = Color.WHITE
    ): Bitmap {
        val matrix = generateMatrix(text)
        val n = matrix.size
        val quietZone = 4
        val totalModules = n + quietZone * 2
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(backgroundColor)

        val paint = Paint().apply {
            color = foregroundColor
            style = Paint.Style.FILL
            isAntiAlias = false
        }
        val moduleSize = sizePx.toFloat() / totalModules.toFloat()
        for (r in 0 until n) {
            for (c in 0 until n) {
                if (matrix[r][c]) {
                    val left = (c + quietZone) * moduleSize
                    val top = (r + quietZone) * moduleSize
                    canvas.drawRect(left, top, left + moduleSize + 0.5f, top + moduleSize + 0.5f, paint)
                }
            }
        }
        return bitmap
    }
}
