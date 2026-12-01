package com.fahad.wijha.ui.locations

import org.junit.Assert.assertEquals
import org.junit.Test

class LocationsActionTest {

    @Test
    fun `route values are parsed`() {
        assertEquals(LocationsAction.IMPORT, LocationsAction.fromRoute("import"))
        assertEquals(LocationsAction.EXPORT, LocationsAction.fromRoute("export"))
        assertEquals(LocationsAction.NONE, LocationsAction.fromRoute("none"))
    }

    @Test
    fun `parsing ignores case`() {
        assertEquals(LocationsAction.IMPORT, LocationsAction.fromRoute("IMPORT"))
        assertEquals(LocationsAction.EXPORT, LocationsAction.fromRoute("Export"))
    }

    @Test
    fun `missing value means no action`() {
        assertEquals(LocationsAction.NONE, LocationsAction.fromRoute(null))
        assertEquals(LocationsAction.NONE, LocationsAction.fromRoute(""))
    }

    @Test
    fun `unknown value means no action`() {
        assertEquals(LocationsAction.NONE, LocationsAction.fromRoute("delete"))
        assertEquals(LocationsAction.NONE, LocationsAction.fromRoute("imports"))
    }
}
