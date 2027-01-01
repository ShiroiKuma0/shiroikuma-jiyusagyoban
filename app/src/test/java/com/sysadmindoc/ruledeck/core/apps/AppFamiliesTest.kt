package com.sysadmindoc.ruledeck.core.apps

import org.junit.Assert.assertEquals
import org.junit.Test

class AppFamiliesTest {
    private val contacts = "shiroikuma.renrakusaki"
    private val phone = "shiroikuma.denwa"
    private val sip = "shiroikuma.rindenwa"
    private val files = "shiroikuma.shoruikanri"
    private val browser = "shiroikuma.kako"
    private val calls = listOf(setOf(contacts, phone, sip))

    @Test fun `the app before a family is the app outside it`() {
        // 書類管理, then 臨電話, then its tab 連絡先: “previous” must find 書類管理.
        assertEquals(listOf(contacts, files), AppFamilies.fold(listOf(contacts, sip, files), calls))
    }

    @Test fun `coming back, the family is its member last in front`() {
        assertEquals(
            listOf(files, contacts, browser),
            AppFamilies.fold(listOf(files, contacts, sip, browser, phone), calls),
        )
    }

    @Test fun `members apart in the list are one entry still`() {
        assertEquals(listOf(sip, files, browser), AppFamilies.fold(listOf(sip, files, phone, browser, contacts), calls))
    }

    @Test fun `two families are folded each by itself`() {
        val two = calls + listOf(setOf("a.one", "a.two"))
        assertEquals(
            listOf("a.two", phone, files),
            AppFamilies.fold(listOf("a.two", phone, "a.one", files, sip), two),
        )
    }

    @Test fun `without families the list stays as it is`() {
        val mru = listOf(contacts, sip, files)
        assertEquals(mru, AppFamilies.fold(mru, emptyList()))
    }

    @Test fun `the setting is read with commas, blanks, semicolons and line breaks`() {
        assertEquals(
            listOf(setOf(contacts, phone, sip), setOf("a.one", "a.two")),
            AppFamilies.parse(" $contacts, $phone  $sip ;\n a.one,a.two\n"),
        )
    }

    @Test fun `a setting never set, an empty one and a family of one give nothing`() {
        assertEquals(emptyList<Set<String>>(), AppFamilies.parse("%App_Families"))
        assertEquals(emptyList<Set<String>>(), AppFamilies.parse(""))
        assertEquals(emptyList<Set<String>>(), AppFamilies.parse(null))
        assertEquals(emptyList<Set<String>>(), AppFamilies.parse("$contacts; $phone"))
    }
}
