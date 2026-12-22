package com.sysadmindoc.ruledeck.core.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.android.tools.screenshot.PreviewTest
import com.sysadmindoc.ruledeck.ui.theme.RuleDeckTheme

/**
 * A form built of the settings page's own rows — switch, slider, font and action pills — as the
 * task 「通知履歴の設定管理」 shows it: a project's settings set in a form that looks like the page
 * they used to stand on.
 */
private const val FIELDS = """[
 {"type":"action","label":"Open the notification history","description":"The notifications that arrived: newest first, with app, text, time and whether each sounded.","action":"open","main":true,"opens":true},
 {"type":"switch","var":"Rireki_Monitor","label":"Notifications monitor","description":"A permanent, silent notification with the latest arrivals, at the top of the panel.","on":"on","off":"off","value":"on"},
 {"type":"slider","var":"Rireki_Days","label":"Days kept","description":"Older entries are removed.","min":1,"max":365,"unit":"{n} days","value":"30"},
 {"type":"font","var":"Rireki_Font","label":"Font of the icon's number","description":"Only for the kanji number on the icon in the launcher.","empty":"Chosen by itself","value":""},
 {"type":"switch","var":"Rireki_SkipPermanent","label":"Leave out permanent notifications","description":"Ongoing ones and those of a foreground service.","on":"on","off":"off","value":"off"},
 {"type":"section","label":"Re-posts"},
 {"type":"choice","var":"Rireki_Repost","label":"A notification posted again","options":["Rule","New row","Update"],"values":["rule","new","update"],"value":"rule"},
 {"type":"action","label":"Delete the whole history","description":"Every recorded notification is removed.","action":"clear","destructive":true}
]"""

@PreviewTest
@Preview(name = "settings form", widthDp = 400, heightDp = 860)
@Composable
fun SettingsFormPreview() {
    RuleDeckTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            val fields = remember { FormField.listFromJson(FIELDS) }
            val values = remember { mutableStateMapOf<String, String>().apply { fields.forEach { if (it.key.isNotEmpty()) put(it.key, it.initial) } } }
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                FormFields(fields, values, onInfo = {}, onAction = { _, _ -> })
            }
        }
    }
}
