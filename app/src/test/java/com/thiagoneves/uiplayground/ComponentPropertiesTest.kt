package com.thiagoneves.uiplayground

import androidx.compose.ui.graphics.Color
import com.thiagoneves.uiplayground.model.ComponentSize
import com.thiagoneves.uiplayground.ui.components.toButtonProperties
import com.thiagoneves.uiplayground.ui.components.toDashboardCardProperties
import com.thiagoneves.uiplayground.ui.components.toProfileCardProperties
import org.junit.Test
import org.junit.Assert.*

/**
 * Unit tests for component property conversion functions
 */
class ComponentPropertiesTest {

    @Test
    fun `toProfileCardProperties converts map correctly`() {
        val properties = mapOf(
            "name" to "Jane Doe",
            "title" to "Designer",
            "avatarColor" to Color.Red,
            "cardColor" to Color.Blue,
            "size" to ComponentSize.LARGE
        )
        
        val profileCardProperties = properties.toProfileCardProperties()
        
        assertEquals("Jane Doe", profileCardProperties.name)
        assertEquals("Designer", profileCardProperties.title)
        assertEquals(Color.Red, profileCardProperties.avatarColor)
        assertEquals(Color.Blue, profileCardProperties.cardColor)
        assertEquals(ComponentSize.LARGE, profileCardProperties.size)
    }

    @Test
    fun `toProfileCardProperties uses defaults for missing values`() {
        val properties = mapOf<String, Any>()
        
        val profileCardProperties = properties.toProfileCardProperties()
        
        assertEquals("John Doe", profileCardProperties.name)
        assertEquals("Software Developer", profileCardProperties.title)
        assertEquals(Color.Gray, profileCardProperties.avatarColor)
        assertEquals(Color.White, profileCardProperties.cardColor)
        assertEquals(ComponentSize.MEDIUM, profileCardProperties.size)
    }

    @Test
    fun `toButtonProperties converts map correctly`() {
        val properties = mapOf(
            "text" to "Submit",
            "color" to Color.Green,
            "size" to ComponentSize.SMALL,
            "enabled" to false
        )
        
        val buttonProperties = properties.toButtonProperties()
        
        assertEquals("Submit", buttonProperties.text)
        assertEquals(Color.Green, buttonProperties.color)
        assertEquals(ComponentSize.SMALL, buttonProperties.size)
        assertEquals(false, buttonProperties.enabled)
    }

    @Test
    fun `toButtonProperties uses defaults for missing values`() {
        val properties = mapOf<String, Any>()
        
        val buttonProperties = properties.toButtonProperties()
        
        assertEquals("Click Me", buttonProperties.text)
        assertEquals(Color.Blue, buttonProperties.color)
        assertEquals(ComponentSize.MEDIUM, buttonProperties.size)
        assertEquals(true, buttonProperties.enabled)
    }

    @Test
    fun `toDashboardCardProperties converts map correctly`() {
        val properties = mapOf(
            "title" to "Sales",
            "value" to "1000",
            "icon" to "revenue",
            "color" to Color.Magenta
        )
        
        val dashboardProperties = properties.toDashboardCardProperties()
        
        assertEquals("Sales", dashboardProperties.title)
        assertEquals("1000", dashboardProperties.value)
        assertEquals("revenue", dashboardProperties.icon)
        assertEquals(Color.Magenta, dashboardProperties.color)
    }

    @Test
    fun `toDashboardCardProperties uses defaults for missing values`() {
        val properties = mapOf<String, Any>()
        
        val dashboardProperties = properties.toDashboardCardProperties()
        
        assertEquals("Dashboard", dashboardProperties.title)
        assertEquals("42", dashboardProperties.value)
        assertEquals("chart", dashboardProperties.icon)
        assertEquals(Color.Green, dashboardProperties.color)
    }
}