package com.example.util

import android.graphics.Bitmap
import android.graphics.Color

/**
 * Pure-Kotlin ISO/IEC 18004 QR Code encoder (Byte mode, ECC Level M, Versions 1..12)
 * with zero external dependencies so APK builds remain deterministic and offline-safe.
 */
object QrCodeGenerator {

    private data class VersionSpec(
        val version: Int,
        val ecCodewordsPerBlock: Int,
        val group1Blocks: Int,
        val group1DataCodewords: Int,
        val group2Blocks: Int = 0,
        val group2DataCodewords: Int = 0,
        val alignmentCenters: IntArray
    ) {
        val totalDataCodewords: Int
            get() = group1Blocks * group1DataCodewords + group2Blocks * group2DataCodewords

        val size: Int
            get() = 17 + 4 * version
    }

    // ISO/IEC 18004 ECC Level M parameters for Versions 1..12 (supports up to 287 UTF-8 bytes)
    private val VERSION_SPECS_M = listOf(
        VersionSpec(1, 10, 1, 16, alignmentCenters = intArrayOf()),
        VersionSpec(2, 16, 1, 28, alignmentCenters = intArrayOf(6, 18)),
        VersionSpec(3, 26, 1, 44, alignmentCenters = intArrayOf(6, 22)),
        VersionSpec(4, 18, 2, 32, alignmentCenters = intArrayOf(6, 26)),
        VersionSpec(5, 24, 2, 43, alignmentCenters = intArrayOf(6, 30)),
        VersionSpec(6, 16, 4, 27, alignmentCenters = intArrayOf(6, 34)),
        VersionSpec(7, 18, 4, 31, alignmentCenters = intArrayOf(6, 22, 38)),
        VersionSpec(8, 22, 2, 38, 2, 39, alignmentCenters = intArrayOf(6, 24, 42)),
        VersionSpec(9, 22, 3, 36, 2, 37, alignmentCenters = intArrayOf(6, 26, 46)),
        VersionSpec(10, 26, 4, 43, 1, 44, alignmentCenters = intArrayOf(6, 28, 50)),
        VersionSpec(11, 30, 1, 50, 4, 51, alignmentCenters = intArrayOf(6, 30, 54)),
        VersionSpec(12, 22, 6, 36, 2, 37, alignmentCenters = intArrayOf(6, 32, 58))
    )

    private val GF_EXP = IntArray(512)
    private val GF_LOG = IntArray(256)

    init {
        var x = 1
        for (i in 0 until 255) {
            GF_EXP[i] = x
            GF_LOG[x] = i
            x = x shl 1
            if (x and 0x100 != 0) {
                x = x xor 0x11D
            }
        }
        for (i in 255 until 512) {
            GF_EXP[i] = GF_EXP[i - 255]
        }
    }

    private fun gfMul(a: Int, b: Int): Int {
        if (a == 0 || b == 0) return 0
        return GF_EXP[GF_LOG[a] + GF_LOG[b]]
    }

    private fun rsGeneratorPoly(degree: Int): IntArray {
        var poly = intArrayOf(1)
        for (i in 0 until degree) {
            val next = IntArray(poly.size + 1)
            val root = GF_EXP[i]
            for (j in poly.indices) {
                next[j] = next[j] xor poly[j]
                next[j + 1] = next[j + 1] xor gfMul(poly[j], root)
            }
            poly = next
        }
        return poly
    }

    private fun rsComputeRemainder(data: IntArray, ecCount: Int): IntArray {
        val gen = rsGeneratorPoly(ecCount)
        val result = IntArray(data.size + ecCount)
        data.copyInto(result, 0)
        for (i in data.indices) {
            val factor = result[i]
            if (factor != 0) {
                for (j in gen.indices) {
                    result[i + j] = result[i + j] xor gfMul(gen[j], factor)
                }
            }
        }
        return result.copyOfRange(data.size, result.size)
    }

    private fun selectVersion(byteLength: Int): VersionSpec {
        for (spec in VERSION_SPECS_M) {
            val countBits = if (spec.version <= 9) 8 else 16
            val totalBitsCapacity = spec.totalDataCodewords * 8
            val neededBits = 4 + countBits + byteLength * 8
            if (neededBits <= totalBitsCapacity) {
                return spec
            }
        }
        return VERSION_SPECS_M.last()
    }

    fun encodeQrMatrix(content: String): Array<BooleanArray> {
        val rawBytes = content.encodeToByteArray()
        val spec = selectVersion(rawBytes.size)
        val countBits = if (spec.version <= 9) 8 else 16
        val maxDataBytes = (spec.totalDataCodewords * 8 - 4 - countBits) / 8
        val payload = if (rawBytes.size > maxDataBytes) rawBytes.copyOf(maxDataBytes) else rawBytes

        val bits = ArrayList<Int>(spec.totalDataCodewords * 8)
        fun appendBits(value: Int, length: Int) {
            for (i in (length - 1) downTo 0) {
                bits.add((value ushr i) and 1)
            }
        }

        // Byte mode indicator = 0100
        appendBits(0b0100, 4)
        appendBits(payload.size, countBits)
        for (b in payload) {
            appendBits(b.toInt() and 0xFF, 8)
        }
        val totalDataBits = spec.totalDataCodewords * 8
        val terminatorLen = minOf(4, totalDataBits - bits.size)
        appendBits(0, terminatorLen)
        while (bits.size % 8 != 0) {
            bits.add(0)
        }
        var padIndex = 0
        val padBytes = intArrayOf(0xEC, 0x11)
        while (bits.size < totalDataBits) {
            appendBits(padBytes[padIndex % 2], 8)
            padIndex++
        }

        val dataCodewords = IntArray(spec.totalDataCodewords) { idx ->
            var v = 0
            for (bit in 0 until 8) {
                v = (v shl 1) or bits[idx * 8 + bit]
            }
            v
        }

        // Split into RS blocks
        val dataBlocks = ArrayList<IntArray>()
        val ecBlocks = ArrayList<IntArray>()
        var offset = 0
        repeat(spec.group1Blocks) {
            val block = dataCodewords.copyOfRange(offset, offset + spec.group1DataCodewords)
            offset += spec.group1DataCodewords
            dataBlocks.add(block)
            ecBlocks.add(rsComputeRemainder(block, spec.ecCodewordsPerBlock))
        }
        repeat(spec.group2Blocks) {
            val block = dataCodewords.copyOfRange(offset, offset + spec.group2DataCodewords)
            offset += spec.group2DataCodewords
            dataBlocks.add(block)
            ecBlocks.add(rsComputeRemainder(block, spec.ecCodewordsPerBlock))
        }

        // Interleave data codewords + EC codewords
        val finalStream = ArrayList<Int>()
        val maxDataBlockLen = dataBlocks.maxOf { it.size }
        for (i in 0 until maxDataBlockLen) {
            for (block in dataBlocks) {
                if (i < block.size) finalStream.add(block[i])
            }
        }
        for (i in 0 until spec.ecCodewordsPerBlock) {
            for (ec in ecBlocks) {
                if (i < ec.size) finalStream.add(ec[i])
            }
        }

        val n = spec.size
        val baseModules = Array(n) { BooleanArray(n) }
        val isFunction = Array(n) { BooleanArray(n) }

        fun setFunctionModule(row: Int, col: Int, black: Boolean) {
            baseModules[row][col] = black
            isFunction[row][col] = true
        }

        fun drawFinder(top: Int, left: Int) {
            for (dy in -1..7) {
                for (dx in -1..7) {
                    val r = top + dy
                    val c = left + dx
                    if (r !in 0 until n || c !in 0 until n) continue
                    val dist = maxOf(kotlin.math.abs(dy - 3), kotlin.math.abs(dx - 3))
                    val black = dist != 2 && dist <= 3
                    setFunctionModule(r, c, black)
                }
            }
        }

        fun drawAlignment(centerR: Int, centerC: Int) {
            for (dy in -2..2) {
                for (dx in -2..2) {
                    val dist = maxOf(kotlin.math.abs(dy), kotlin.math.abs(dx))
                    setFunctionModule(centerR + dy, centerC + dx, dist != 1)
                }
            }
        }

        drawFinder(0, 0)
        drawFinder(0, n - 7)
        drawFinder(n - 7, 0)

        val centers = spec.alignmentCenters
        for (i in centers.indices) {
            for (j in centers.indices) {
                val skipTopLeft = i == 0 && j == 0
                val skipTopRight = i == 0 && j == centers.lastIndex
                val skipBottomLeft = i == centers.lastIndex && j == 0
                if (!skipTopLeft && !skipTopRight && !skipBottomLeft) {
                    drawAlignment(centers[i], centers[j])
                }
            }
        }

        // Timing patterns
        for (i in 8 until n - 8) {
            val bit = (i % 2 == 0)
            if (!isFunction[6][i]) setFunctionModule(6, i, bit)
            if (!isFunction[i][6]) setFunctionModule(i, 6, bit)
        }

        // Dark module + reserve format areas
        setFunctionModule(n - 8, 8, true)
        for (i in 0..8) {
            if (!isFunction[8][i]) isFunction[8][i] = true
            if (!isFunction[i][8]) isFunction[i][8] = true
        }
        for (i in 0 until 8) {
            if (!isFunction[8][n - 1 - i]) isFunction[8][n - 1 - i] = true
            if (!isFunction[n - 1 - i][8]) isFunction[n - 1 - i][8] = true
        }

        // Reserve & draw Version Information for Version >= 7
        if (spec.version >= 7) {
            var rem = spec.version
            repeat(12) {
                rem = (rem shl 1) xor (((rem ushr 11) and 1) * 0x1F25)
            }
            val versionBits = (spec.version shl 12) or rem
            for (i in 0 until 18) {
                val bit = ((versionBits ushr i) and 1) != 0
                val a = n - 11 + (i % 3)
                val b = i / 3
                setFunctionModule(a, b, bit)
                setFunctionModule(b, a, bit)
            }
        }

        // Place data + EC bits in zigzag columns
        var bitIdx = 0
        val totalStreamBits = finalStream.size * 8
        var rightCol = n - 1
        while (rightCol >= 1) {
            if (rightCol == 6) rightCol = 5
            for (vert in 0 until n) {
                for (j in 0..1) {
                    val col = rightCol - j
                    val upward = ((rightCol + 1) and 2) == 0
                    val row = if (upward) (n - 1 - vert) else vert
                    if (!isFunction[row][col] && bitIdx < totalStreamBits) {
                        val byteVal = finalStream[bitIdx ushr 3]
                        val bit = ((byteVal ushr (7 - (bitIdx and 7))) and 1) != 0
                        baseModules[row][col] = bit
                        bitIdx++
                    }
                }
            }
            rightCol -= 2
        }

        // Evaluate all 8 masks and pick lowest penalty
        var bestMask = 0
        var bestPenalty = Int.MAX_VALUE
        var bestGrid = baseModules

        for (mask in 0 until 8) {
            val candidate = Array(n) { r ->
                BooleanArray(n) { c ->
                    if (isFunction[r][c]) baseModules[r][c]
                    else baseModules[r][c] xor maskCondition(mask, r, c)
                }
            }
            applyFormatBits(candidate, eccIndicator = 0b00, mask = mask) // 0b00 = Level M
            val penalty = computePenalty(candidate)
            if (penalty < bestPenalty) {
                bestPenalty = penalty
                bestMask = mask
                bestGrid = candidate
            }
        }
        return bestGrid
    }

    fun generateQrBitmap(content: String, sizePx: Int = 640): Bitmap {
        val matrix = encodeQrMatrix(content)
        val n = matrix.size
        val quiet = 4
        val totalModules = n + quiet * 2
        val scale = maxOf(1, sizePx / totalModules)
        val imgSize = totalModules * scale
        val pixels = IntArray(imgSize * imgSize) { Color.WHITE }

        for (r in 0 until n) {
            for (c in 0 until n) {
                if (matrix[r][c]) {
                    val startY = (r + quiet) * scale
                    val startX = (c + quiet) * scale
                    for (dy in 0 until scale) {
                        val rowOffset = (startY + dy) * imgSize + startX
                        for (dx in 0 until scale) {
                            pixels[rowOffset + dx] = Color.BLACK
                        }
                    }
                }
            }
        }
        return Bitmap.createBitmap(pixels, imgSize, imgSize, Bitmap.Config.ARGB_8888)
    }

    private fun maskCondition(mask: Int, r: Int, c: Int): Boolean = when (mask) {
        0 -> (r + c) % 2 == 0
        1 -> r % 2 == 0
        2 -> c % 3 == 0
        3 -> (r + c) % 3 == 0
        4 -> ((r / 2) + (c / 3)) % 2 == 0
        5 -> (r * c) % 2 + (r * c) % 3 == 0
        6 -> (((r * c) % 2) + ((r * c) % 3)) % 2 == 0
        else -> (((r + c) % 2) + ((r * c) % 3)) % 2 == 0
    }

    private fun applyFormatBits(modules: Array<BooleanArray>, eccIndicator: Int, mask: Int) {
        val n = modules.size
        val data = (eccIndicator shl 3) or mask
        var rem = data
        repeat(10) {
            rem = (rem shl 1) xor (((rem ushr 9) and 1) * 0x537)
        }
        val bits = ((data shl 10) or rem) xor 0x5412

        for (i in 0..5) {
            modules[8][i] = ((bits ushr i) and 1) != 0
        }
        modules[8][7] = ((bits ushr 6) and 1) != 0
        modules[8][8] = ((bits ushr 7) and 1) != 0
        modules[7][8] = ((bits ushr 8) and 1) != 0
        for (i in 9 until 15) {
            modules[14 - i][8] = ((bits ushr i) and 1) != 0
        }

        for (i in 0..7) {
            modules[n - 1 - i][8] = ((bits ushr i) and 1) != 0
        }
        for (i in 8 until 15) {
            modules[8][n - 15 + i] = ((bits ushr i) and 1) != 0
        }
        modules[n - 8][8] = true
    }

    private fun computePenalty(m: Array<BooleanArray>): Int {
        val n = m.size
        var penalty = 0

        // Rule 1: 5+ consecutive same-color modules in row or col
        for (r in 0 until n) {
            var runColor = m[r][0]
            var runLen = 1
            for (c in 1 until n) {
                if (m[r][c] == runColor) {
                    runLen++
                } else {
                    if (runLen >= 5) penalty += 3 + (runLen - 5)
                    runColor = m[r][c]
                    runLen = 1
                }
            }
            if (runLen >= 5) penalty += 3 + (runLen - 5)
        }
        for (c in 0 until n) {
            var runColor = m[0][c]
            var runLen = 1
            for (r in 1 until n) {
                if (m[r][c] == runColor) {
                    runLen++
                } else {
                    if (runLen >= 5) penalty += 3 + (runLen - 5)
                    runColor = m[r][c]
                    runLen = 1
                }
            }
            if (runLen >= 5) penalty += 3 + (runLen - 5)
        }

        // Rule 2: 2x2 blocks
        for (r in 0 until n - 1) {
            for (c in 0 until n - 1) {
                val color = m[r][c]
                if (m[r][c + 1] == color && m[r + 1][c] == color && m[r + 1][c + 1] == color) {
                    penalty += 3
                }
            }
        }

        // Rule 3: 1:1:3:1:1 finder-like patterns
        for (r in 0 until n) {
            for (c in 0..n - 7) {
                if (m[r][c] && !m[r][c + 1] && m[r][c + 2] && m[r][c + 3] && m[r][c + 4] && !m[r][c + 5] && m[r][c + 6]) {
                    val leftClear = c >= 4 && !m[r][c - 1] && !m[r][c - 2] && !m[r][c - 3] && !m[r][c - 4]
                    val rightClear = c + 10 < n && !m[r][c + 7] && !m[r][c + 8] && !m[r][c + 9] && !m[r][c + 10]
                    if (leftClear || rightClear) penalty += 40
                }
            }
        }
        for (c in 0 until n) {
            for (r in 0..n - 7) {
                if (m[r][c] && !m[r + 1][c] && m[r + 2][c] && m[r + 3][c] && m[r + 4][c] && !m[r + 5][c] && m[r + 6][c]) {
                    val topClear = r >= 4 && !m[r - 1][c] && !m[r - 2][c] && !m[r - 3][c] && !m[r - 4][c]
                    val bottomClear = r + 10 < n && !m[r + 7][c] && !m[r + 8][c] && !m[r + 9][c] && !m[r + 10][c]
                    if (topClear || bottomClear) penalty += 40
                }
            }
        }

        // Rule 4: dark ratio
        var darkCount = 0
        for (r in 0 until n) {
            for (c in 0 until n) {
                if (m[r][c]) darkCount++
            }
        }
        val total = n * n
        val k = kotlin.math.abs((darkCount * 20 / total) - 10)
        penalty += k * 10
        return penalty
    }
}
