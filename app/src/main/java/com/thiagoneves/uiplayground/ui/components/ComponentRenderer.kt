package com.thiagoneves.uiplayground.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.thiagoneves.uiplayground.model.*

/**
 * Utility functions to convert Map<String, Any> properties to typed property classes
 * and render components based on UIComponentState
 */

/**
 * Converts a Map<String, Any> to ProfileCardProperties
 */
fun Map<String, Any>.toProfileCardProperties(): ProfileCardProperties {
    return ProfileCardProperties(
        name = this["name"] as? String ?: "John Doe",
        title = this["title"] as? String ?: "Software Developer",
        avatarColor = this["avatarColor"] as? Color ?: Color.Gray,
        cardColor = this["cardColor"] as? Color ?: Color.White,
        size = this["size"] as? ComponentSize ?: ComponentSize.MEDIUM
    )
}

/**
 * Converts a Map<String, Any> to ButtonProperties
 */
fun Map<String, Any>.toButtonProperties(): ButtonProperties {
    return ButtonProperties(
        text = this["text"] as? String ?: "Click Me",
        color = this["color"] as? Color ?: Color.Blue,
        size = this["size"] as? ComponentSize ?: ComponentSize.MEDIUM,
        enabled = this["enabled"] as? Boolean ?: true
    )
}

/**
 * Converts a Map<String, Any> to DashboardCardProperties
 */
fun Map<String, Any>.toDashboardCardProperties(): DashboardCardProperties {
    return DashboardCardProperties(
        title = this["title"] as? String ?: "Dashboard",
        value = this["value"] as? String ?: "42",
        icon = this["icon"] as? String ?: "chart",
        color = this["color"] as? Color ?: Color.Green
    )
}

/**
 * Renders a UI component based on its state
 */
@Composable
fun RenderComponent(
    componentState: UIComponentState,
    modifier: Modifier = Modifier,
    onButtonClick: (String) -> Unit = {}
) {
    if (!componentState.isVisible) return
    
    when (componentState.type) {
        ComponentType.PROFILE_CARD -> {
            val properties = componentState.properties.toProfileCardProperties()
            ProfileCard(
                name = properties.name,
                title = properties.title,
                avatarColor = properties.avatarColor,
                cardColor = properties.cardColor,
                size = properties.size,
                modifier = modifier
            )
        }
        
        ComponentType.BUTTON -> {
            val properties = componentState.properties.toButtonProperties()
            CustomButton(
                text = properties.text,
                color = properties.color,
                size = properties.size,
                enabled = properties.enabled,
                onClick = { onButtonClick(componentState.id) },
                modifier = modifier
            )
        }
        
        ComponentType.DASHBOARD_CARD -> {
            val properties = componentState.properties.toDashboardCardProperties()
            DashboardCard(
                title = properties.title,
                value = properties.value,
                icon = properties.icon,
                color = properties.color,
                modifier = modifier
            )
        }
        
        // Placeholder for other component types
        ComponentType.TEXT_FIELD -> {
            // TODO: Implement in future tasks
        }
        
        ComponentType.FORM_SECTION -> {
            // TODO: Implement in future tasks
        }
    }
}