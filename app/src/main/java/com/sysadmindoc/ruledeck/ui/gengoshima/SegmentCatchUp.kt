package com.sysadmindoc.ruledeck.ui.gengoshima

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.sysadmindoc.ruledeck.RuleDeckApp_NoHilt
import com.sysadmindoc.ruledeck.core.gengoshima.VocabSegment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Brings the word split up to date ([VocabSegment.catchUp]) while a 言語島 window is open: on the
 * first opening after an update, after 辞書 learnt to cut, and whenever 白い熊's terms change. It does
 * nothing when neither changed since the last pass.
 */
@Composable
fun SegmentCatchUp() {
    val context = LocalContext.current.applicationContext
    val dao = remember { RuleDeckApp_NoHilt.db.gengoshimaDao() }
    val terms by remember { dao.observeVocab().map { list -> list.map { it.term }.toSet() }.distinctUntilChanged() }
        .collectAsState(initial = null)
    LaunchedEffect(terms) {
        if (terms == null) return@LaunchedEffect
        withContext(Dispatchers.IO) { runCatching { VocabSegment.catchUp(context, dao) } }
    }
}
