package com.thiagoneves.uiplayground.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thiagoneves.uiplayground.model.ComponentSize
import com.thiagoneves.uiplayground.ui.theme.UIPlaygroundTheme

/**
 * ProfileCard composable with customizable properties
 * Displays a user profile with avatar, name, and title
 */
@Composable
fun ProfileCard(
    name: String = "John Doe",
    title: String = "Software Developer",
    avatarColor: Color = Color.Gray,
    cardColor: Color = Color.White,
    size: ComponentSize = ComponentSize.MEDIUM,
    modifier: Modifier = Modifier
) {
    val cardPadding = when (size) {
        ComponentSize.SMALL -> 12.dp
        ComponentSize.MEDIUM -> 16.dp
        ComponentSize.LARGE -> 24.dp
    }
    
    val avatarSize = when (size) {
        ComponentSize.SMALL -> 40.dp
        ComponentSize.MEDIUM -> 60.dp
        ComponentSize.LARGE -> 80.dp
    }
    
    val nameTextSize = when (size) {
        ComponentSize.SMALL -> 14.sp
        ComponentSize.MEDIUM -> 18.sp
        ComponentSize.LARGE -> 22.sp
    }
    
    val titleTextSize = when (size) {
        ComponentSize.SMALL -> 12.sp
        ComponentSize.MEDIUM -> 14.sp
        ComponentSize.LARGE -> 16.sp
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(cardPadding)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(avatarSize)
                    .clip(CircleShape)
                    .background(avatarColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = name.take(2).uppercase(),
                    color = Color.White,
                    fontSize = (avatarSize.value / 3).sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Name and Title
            Column {
                Text(
                    text = name,
                    fontSize = nameTextSize,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = title,
                    fontSize = titleTextSize,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * CustomButton composable with adjustable text, color, and size
 */
@Composable
fun CustomButton(
    text: String = "Click Me",
    color: Color = Color.Blue,
    size: ComponentSize = ComponentSize.MEDIUM,
    enabled: Boolean = true,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val buttonHeight = when (size) {
        ComponentSize.SMALL -> 36.dp
        ComponentSize.MEDIUM -> 48.dp
        ComponentSize.LARGE -> 56.dp
    }
    
    val textSize = when (size) {
        ComponentSize.SMALL -> 12.sp
        ComponentSize.MEDIUM -> 14.sp
        ComponentSize.LARGE -> 16.sp
    }
    
    val horizontalPadding = when (size) {
        ComponentSize.SMALL -> 16.dp
        ComponentSize.MEDIUM -> 24.dp
        ComponentSize.LARGE -> 32.dp
    }

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(buttonHeight)
            .padding(horizontal = 8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = Color.White,
            disabledContainerColor = color.copy(alpha = 0.5f)
        ),
        contentPadding = PaddingValues(horizontal = horizontalPadding, vertical = 0.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            fontSize = textSize,
            fontWeight = FontWeight.Medium
        )
    }
}

/**
 * DashboardCard composable with title, value, and color properties
 */
@Composable
fun DashboardCard(
    title: String = "Dashboard",
    value: String = "42",
    icon: String = "📊",
    color: Color = Color.Green,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            // Header with icon and title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                // Icon placeholder - using emoji for simplicity
                Text(
                    text = when (icon) {
                        "chart" -> "📊"
                        "users" -> "👥"
                        "revenue" -> "💰"
                        "growth" -> "📈"
                        else -> "📊"
                    },
                    fontSize = 20.sp
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Value with colored background
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = color.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = value,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = color,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// Preview composables for development
@Preview(showBackground = true)
@Composable
fun ProfileCardPreview() {
    UIPlaygroundTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ProfileCard(size = ComponentSize.SMALL)
            ProfileCard(size = ComponentSize.MEDIUM)
            ProfileCard(size = ComponentSize.LARGE, avatarColor = Color.Red)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CustomButtonPreview() {
    UIPlaygroundTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CustomButton(size = ComponentSize.SMALL)
            CustomButton(size = ComponentSize.MEDIUM, color = Color.Red)
            CustomButton(size = ComponentSize.LARGE, color = Color.Green, text = "Large Button")
            CustomButton(enabled = false, text = "Disabled")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardCardPreview() {
    UIPlaygroundTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DashboardCard()
            DashboardCard(
                title = "Users",
                value = "1,234",
                icon = "users",
                color = Color.Blue
            )
            DashboardCard(
                title = "Revenue",
                value = "$45,678",
                icon = "revenue",
                color = Color.Magenta
            )
        }
    }
}