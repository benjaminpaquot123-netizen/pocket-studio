package com.pocketstudio.app.export

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.ltrNumber

/*
 * T17-144: a right-to-left sentence (Arabic) holding a file's name or a figure with its unit. Left to the bidi algorithm,
 * « −12 LUFS » read « LUFS 12− » and a Latin name's pieces were scattered: each one is made a block of its own (a bidi
 * isolate). Nothing changes in a left-to-right interface.
 */

/** [name] (a file's, a song's, a format's) in one block, in its own direction whatever the sentence's. */
internal fun wholeName(name: String): String = if (I18n.lang.rtl) "\u2068$name\u2069" else name

/**
 * [text] with each figure in one left-to-right block: its sign, its digits, its unit. What is a block already (a name,
 * a figure marked before) is left as it is, so marking twice marks once.
 */
internal fun wholeFigures(text: String): String =
    if (!I18n.lang.rtl) text
    else FIGURE.replace(text) { if (it.value[0] in ISOLATES) it.value else ltrNumber(it.value) }

private val ISOLATES = '\u2066'..'\u2068'

private const val DIGIT = "0-9٠-٩۰-۹"
private const val DIGITS = "[$DIGIT](?:[$DIGIT.,٫٬]*[$DIGIT])?"
private const val UNIT = "(?:LUFS|dBTP|dB|LU|BPM|kHz|Hz|kb/s|MB|KB|GB)(?![A-Za-z])"

private val FIGURE = Regex("[\u2066-\u2068][^\u2069]*\u2069|[−\\-+]?$DIGITS[ \u00A0\u202F]?$UNIT|[−\\-+]$DIGITS")
