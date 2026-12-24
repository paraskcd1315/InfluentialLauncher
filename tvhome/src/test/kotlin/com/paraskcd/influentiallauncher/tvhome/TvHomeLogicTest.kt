// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome

import com.paraskcd.influentiallauncher.tvhome.application.PcSections
import com.paraskcd.influentiallauncher.tvhome.application.Pins
import com.paraskcd.influentiallauncher.tvhome.domain.model.LibraryRead
import com.paraskcd.influentiallauncher.tvhome.domain.model.PcRowKind
import com.paraskcd.influentiallauncher.tvhome.domain.model.PcSection
import com.paraskcd.influentiallauncher.tvhome.domain.model.PcTile
import com.paraskcd.influentiallauncher.tvhome.domain.model.HdmiInput
import com.paraskcd.influentiallauncher.tvhome.domain.model.PinnedItem
import com.paraskcd.influentiallauncher.tvhome.application.InputLabels
import com.paraskcd.influentiallauncher.tvhome.application.CecTable
import com.paraskcd.influentiallauncher.tvhome.application.WeatherRelay
import com.paraskcd.influentiallauncher.tvhome.application.ArtTwins
import com.paraskcd.influentiallauncher.weather.domain.model.WeatherCondition
import com.paraskcd.influentiallauncher.tvhome.domain.model.CecDevice
import com.paraskcd.influentiallauncher.tvhome.domain.model.TvApp
import com.paraskcd.influentiallauncher.tvhome.infrastructure.LibraryJson
import com.paraskcd.influentiallauncher.tvhome.presentation.utils.TilePlates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TvHomeLogicTest {
    private val json = """
        {"accent":"#2A7A70","accentDeep":"#22655D","rows":[
          {"kind":"games","tiles":[
            {"id":"steam:730","title":"CS2","subtitle":null,"installed":true,"background":"#1B2838","art":["backdrop","logo"]},
            {"id":"steam:440","title":"TF2","subtitle":"Valve","installed":false,"background":null,"art":[]}
          ]},
          {"kind":"something-new","tiles":[]}
        ]}
    """

    @Test
    fun readsTheFeedAndSkipsARowKindItDoesNotKnow() {
        val library = LibraryJson.parse(json)
        val rows = library.rows

        assertEquals("#2A7A70", library.accent)
        assertEquals(1, rows.size)
        assertEquals(PcRowKind.Games, rows[0].kind)
        assertEquals(setOf("backdrop", "logo"), rows[0].tiles[0].art)
        assertNull(rows[0].tiles[0].subtitle)
        assertEquals("Valve", rows[0].tiles[1].subtitle)
        assertFalse(rows[0].tiles[1].installed)
        assertNull(rows[0].tiles[1].background)
    }

    @Test
    fun aPs5RowIsReadAndItsTilesBelongToThePs5() {
        val rows = LibraryJson.parse("""{"rows":[{"kind":"ps5","tiles":[{"id":"ps5:PPSA00001","title":"Game","subtitle":null,"installed":true,"background":null,"art":[]}]}],"accent":null,"accentDeep":null}""").rows

        assertEquals(PcRowKind.Ps5, rows.single().kind)
        assertTrue(rows.single().tiles.single().onPs5)
        assertFalse(LibraryJson.parse(json).rows[0].tiles[0].onPs5)
    }

    @Test
    fun aPairedPcWithAnAnswerIsReady() {
        val library = LibraryJson.parse(json)

        assertEquals(PcSection.Ready(library.rows), PcSections.of(true, true, LibraryRead.Answered(library)))
    }

    @Test
    fun stillWaitingIsNotAnEmptyAnswer() {
        assertEquals(PcSection.Loading, PcSections.of(true, true, LibraryRead.Pending))
        assertEquals(PcSection.Unreachable, PcSections.of(true, true, LibraryRead.Failed))
    }

    @Test
    fun anUnpairedTvNeverWaitsForThePc() {
        assertEquals(PcSection.NotPaired, PcSections.of(false, true, LibraryRead.Pending))
        assertEquals(PcSection.NoInput, PcSections.of(true, false, LibraryRead.Pending))
    }

    @Test
    fun aDarkPlateTakesTheLightLogo() {
        val tile = PcTile("id", "t", null, true, "#121316", setOf("logo", "lightlogo"))

        assertEquals("lightlogo", TilePlates.logoSlot(tile))
    }

    @Test
    fun aLightPlateKeepsTheOriginalLogo() {
        val tile = PcTile("id", "t", null, true, "#F2F3F5", setOf("logo", "lightlogo"))

        assertEquals("logo", TilePlates.logoSlot(tile))
        assertTrue(TilePlates.isLight(TilePlates.rgb("#F2F3F5")))
    }

    @Test
    fun artTakesTheLightLogoEvenOnALightPlate() {
        val tile = PcTile("id", "t", null, true, "#F2F3F5", setOf("backdrop", "logo", "lightlogo"))

        assertEquals("lightlogo", TilePlates.logoSlot(tile))
    }

    @Test
    fun theDefaultsPinYouTubeYouTubeMusicAndThePc() {
        val apps = listOf(
            TvApp("com.google.android.youtube.tv", "Main", "YouTube"),
            TvApp("com.google.android.youtube.tvmusic", "Main", "YouTube Music"),
        )

        val pc = HdmiInput("HDMI 2", "com.tcl.tvinput/.TvPassThroughService/HW16", "pc", connected = true)

        val pinned = Pins.resolve(Pins.defaults(pc.port), apps, listOf(pc))

        assertEquals(apps[0], (pinned[0] as PinnedItem.App).app)
        assertEquals(apps[1], (pinned[1] as PinnedItem.App).app)
        assertEquals(pc, (pinned[2] as PinnedItem.Input).input)
    }

    @Test
    fun anUninstalledAppOrUnknownPinDropsOut() {
        assertTrue(Pins.resolve(listOf(Pins.app("gone"), Pins.input("HDMI 9"), "other"), emptyList(), emptyList()).isEmpty())
    }

    @Test
    fun thePcInputLeavesThePinsWhileThePcIsDark() {
        val pc = HdmiInput("HDMI 2", "com.tcl.tvinput/.TvPassThroughService/HW16", "PC", connected = true)

        assertTrue(Pins.resolve(listOf(Pins.input(pc.port)), emptyList(), listOf(pc), darkPcPort = pc.port).isEmpty())
        assertEquals(1, Pins.resolve(listOf(Pins.input(pc.port)), emptyList(), listOf(pc), darkPcPort = null).size)
    }

    @Test
    fun liveTvIsAPin() {
        assertEquals(listOf(PinnedItem.LiveTv(Pins.LIVE_TV)), Pins.resolve(listOf(Pins.LIVE_TV), emptyList(), emptyList()))
    }

    @Test
    fun togglingAddsAtTheEndAndRemovesWhereItStands() {
        val pins = listOf("a", "b")

        assertEquals(listOf("a", "b", "c"), Pins.toggled(pins, "c"))
        assertEquals(listOf("b"), Pins.toggled(pins, "a"))
    }

    @Test
    fun aRotatingTileListsItsBackdropThenItsFaces() {
        val tile = PcTile("id", "t", null, true, null, setOf("backdrop"), faces = 2)

        assertEquals(listOf("backdrop", "face0", "face1"), TilePlates.faceSlots(tile))
    }

    @Test
    fun aTileWithNoLogoHasNoLogoSlot() {
        assertNull(TilePlates.logoSlot(PcTile("id", "t", null, true, null, setOf("backdrop"))))
    }

    @Test
    fun aHiddenInputPinDropsOut() {
        val standby = HdmiInput("HDMI 3", "com.tcl.tvinput/.TvPassThroughService/HW17", null, connected = false)

        assertTrue(Pins.resolve(listOf(Pins.input("HDMI 3")), emptyList(), listOf(standby)).isEmpty())
    }

    @Test
    fun anInputShowsWithANameOrAConnectedDevice() {
        assertTrue(HdmiInput("HDMI 2", "id", "pc", connected = false).shown)
        assertTrue(HdmiInput("HDMI 1", "id", null, connected = true).shown)
        assertEquals(false, HdmiInput("HDMI 3", "id", null, connected = false).shown)
        assertEquals("pc", HdmiInput("HDMI 2", "id", "pc", connected = true).label)
        assertEquals("HDMI 1", HdmiInput("HDMI 1", "id", null, connected = true).label)
    }


    @Test
    fun aGenericHdmiLabelIsNotAName() {
        assertEquals(false, InputLabels.isDeviceName("HDMI 1"))
        assertEquals(false, InputLabels.isDeviceName("hdmi2"))
        assertTrue(InputLabels.isDeviceName("PlayStation 5"))
    }

    @Test
    fun theCecTableNamesThePs5OnPortOne() {
        val dump = """
            mDeviceInfo: CEC: logical_address: 0x00 device_type: 0 cec_version: 5 vendor_id: 7173227 display_name: Smart TV power_status: 0 physical_address: 0x0000 port_id: 0
          mDeviceInfos:
            CEC: logical_address: 0x00 device_type: 0 cec_version: 5 vendor_id: 7173227 display_name: Smart TV power_status: 0 physical_address: 0x0000 port_id: 0
            CEC: logical_address: 0x04 device_type: 4 cec_version: 5 vendor_id: 524358 display_name: PlayStation 5 power_status: 1 physical_address: 0x1000 port_id: 1
        """.trimIndent()

        assertEquals(listOf(CecDevice(1, "PlayStation 5", on = false, type = 4)), CecTable.parse(dump))
    }

    @Test
    fun aPortLabelGivesItsNumber() {
        assertEquals(2, InputLabels.portNumber("HDMI 2"))
        assertEquals(null, InputLabels.portNumber("Live TV"))
    }

    @Test
    fun everyWeatherConditionHasTheSkyOfTheSameName() {
        WeatherCondition.entries.forEach { assertEquals(it.name, WeatherRelay.skyOf(it).name) }
    }

    @Test
    fun aTvAppBorrowsThePicturesOfThePcTileWithItsName() {
        val app = TvApp("tv.example.video", "Main", "YouTube")
        val bare = PcTile("site:other", "YouTube", null, true, null, emptySet())
        val pictured = PcTile("site:youtube", "youtube ", null, true, null, setOf("logo"), faces = 3)
        assertEquals(pictured, ArtTwins.of(app, listOf(bare, pictured)))
        assertNull(ArtTwins.of(app, listOf(bare)))
    }

    @Test
    fun aPs5GameWithSeveralAccountsAsksAndNamesTheChosenOne() {
        val tile = LibraryJson.parse("""{"rows":[{"kind":"ps5","tiles":[{"id":"ps5:PPSA00001","title":"Game","subtitle":null,"installed":true,"background":null,"art":[],"accounts":[{"id":"a","name":"Main","detail":"61 h played"},{"id":"b","name":"Other","detail":null}]}]}],"accent":null,"accentDeep":null}""").rows.single().tiles.single()

        assertTrue(tile.asksAccount)
        assertEquals("ps5:PPSA00001@b", tile.openedWith(tile.accounts[1]).id)
        assertTrue(tile.openedWith(tile.accounts[1]).onPs5)
    }
}
