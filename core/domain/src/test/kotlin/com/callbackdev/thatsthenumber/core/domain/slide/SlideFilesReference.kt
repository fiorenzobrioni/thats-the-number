package com.callbackdev.thatsthenumber.core.domain.slide

import com.callbackdev.thatsthenumber.core.domain.slide.SlideReference.File
import com.callbackdev.thatsthenumber.core.domain.slide.SlideReference.Order
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.SlideMode

/**
 * What `tools/reference/slide.py` prints of the six frozen files (PLANNING.md §6.5) and their twelve
 * orders (§6.1), read from the files `tools/make_slide.py` wrote on 21 Dec 2026. From 1.0.0 the files and
 * their orders are fixed for good (§6.3): see `ContractTest`.
 */
object SlideFilesReference {
    val FILES: Map<String, File> = mapOf(
        "problems-1" to File(1000, 3_337_136_203L, "8 2 0 0 2 0 0 8 2 0 0 0 0 0 16 2 | 2 4 4 2 4 2 | 32 | 5 | udrul"),
        "problems-2" to
            File(1000, 2_218_352_441L, "32 4 16 16 0 8 0 4 0 0 16 2 0 0 32 0 | 4 2 2 2 2 2 2 4 | 128 | 7 | ldruldl"),
        "problems-3" to
            File(
                1000,
                565_078_790L,
                "0 0 4 16 0 0 16 16 32 4 2 4 4 16 8 0 | 2 2 2 4 2 2 4 2 2 4 | 128 | 9 | uldrululu",
            ),
        "quotients-1" to File(1000, 2_265_262_310L, "0 16 0 0 0 0 4 2 9 0 0 0 9 0 0 8 | 3 | lul"),
        "quotients-2" to File(1000, 1_536_334_479L, "3 5 3 0 0 0 4 0 6 30 0 0 0 0 5 20 | 4 | drul"),
        "quotients-3" to File(1000, 1_319_081_838L, "16 24 0 6 0 0 8 18 0 2 9 3 0 3 0 8 | 7 | luuluul"),
    )

    val ORDERS: Map<Triple<SlideMode, Boolean, Level>, Order> = mapOf(
        Triple(SlideMode.PROBLEM, true, Level.BASE) to
            Order(611, listOf(394, 903, 77, 484, 593), 252_436_033),
        Triple(SlideMode.PROBLEM, false, Level.BASE) to
            Order(621, listOf(92, 935, 16, 637, 987), 251_546_631),
        Triple(SlideMode.PROBLEM, true, Level.INTERMEDIATE) to
            Order(612, listOf(63, 291, 101, 216, 327), 249_864_195),
        Triple(SlideMode.PROBLEM, false, Level.INTERMEDIATE) to
            Order(622, listOf(179, 704, 93, 434, 668), 251_456_669),
        Triple(SlideMode.PROBLEM, true, Level.ADVANCED) to
            Order(613, listOf(768, 460, 569, 537, 841), 249_241_420),
        Triple(SlideMode.PROBLEM, false, Level.ADVANCED) to
            Order(623, listOf(237, 619, 555, 373, 243), 250_905_198),
        Triple(SlideMode.QUOTIENTS, true, Level.BASE) to
            Order(631, listOf(720, 271, 280, 819, 691), 248_156_385),
        Triple(SlideMode.QUOTIENTS, false, Level.BASE) to
            Order(641, listOf(842, 50, 446, 739, 779), 253_195_862),
        Triple(SlideMode.QUOTIENTS, true, Level.INTERMEDIATE) to
            Order(632, listOf(173, 175, 358, 266, 370), 250_237_583),
        Triple(SlideMode.QUOTIENTS, false, Level.INTERMEDIATE) to
            Order(642, listOf(226, 503, 594, 152, 683), 250_768_284),
        Triple(SlideMode.QUOTIENTS, true, Level.ADVANCED) to
            Order(633, listOf(615, 142, 654, 989, 540), 250_282_458),
        Triple(SlideMode.QUOTIENTS, false, Level.ADVANCED) to
            Order(643, listOf(196, 722, 697, 127, 538), 250_162_317),
    )
}
