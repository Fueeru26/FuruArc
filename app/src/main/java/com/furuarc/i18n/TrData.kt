package com.furuarc.i18n

import com.furuarc.i18n.data.TrDataPart1
import com.furuarc.i18n.data.TrDataPart2
import com.furuarc.i18n.data.TrDataPart3
import com.furuarc.i18n.data.TrDataPart4

/** All JA/ZH/KO translation tables (English | Japanese | Chinese | Korean); the data lives in `i18n/data/TrDataPart*.kt`. */
internal object TrData {
    val ALL: List<String> = TrDataPart1.ALL + TrDataPart2.ALL + TrDataPart3.ALL + TrDataPart4.ALL
}
