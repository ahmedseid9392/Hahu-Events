package com.org.debrebirhan.eventpulse.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.org.debrebirhan.eventpulse.R
import com.org.debrebirhan.eventpulse.navigation.BottomNavItem
import com.org.debrebirhan.eventpulse.viewmodel.AuthViewModel
import com.org.debrebirhan.eventpulse.viewmodel.EventViewModel

data class BottomBarTab(
    val route: String,
    val titleResId: Int,
    val icon: ImageVector
)

/**
 * Custom Liquid Notch Shape for the Bottom Navigation Bar background.
 * Creates a smooth fluid Bezier curve dip centered at [notchCenterX].
 */
class LiquidNotchShape(
    private val notchCenterX: Float,
    private val notchRadius: Float,
    private val notchDepth: Float,
    private val cornerRadius: Float
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = Path().apply {
            val width = size.width
            val height = size.height

            // Start top left with rounded corner
            moveTo(cornerRadius, 0f)

            // Liquid Notch Bezier curve bounds
            val leftStart = (notchCenterX - (notchRadius * 1.8f)).coerceAtLeast(cornerRadius)
            val leftControl1 = notchCenterX - (notchRadius * 1.1f)
            val leftControl2 = notchCenterX - (notchRadius * 0.65f)
            val rightControl1 = notchCenterX + (notchRadius * 0.65f)
            val rightControl2 = notchCenterX + (notchRadius * 1.1f)
            val rightEnd = (notchCenterX + (notchRadius * 1.8f)).coerceAtMost(width - cornerRadius)

            // Top edge to notch start
            lineTo(leftStart, 0f)

            // Smooth cubic curve down into the notch dip
            cubicTo(
                leftControl1, 0f,
                leftControl2, notchDepth,
                notchCenterX, notchDepth
            )

            // Smooth cubic curve back up to top edge
            cubicTo(
                rightControl1, notchDepth,
                rightControl2, 0f,
                rightEnd, 0f
            )

            // Top right corner
            lineTo(width - cornerRadius, 0f)
            quadraticTo(width, 0f, width, cornerRadius)

            // Right side to bottom right
            lineTo(width, height)
            lineTo(0f, height)

            // Left side to top left
            lineTo(0f, cornerRadius)
            quadraticTo(0f, 0f, cornerRadius, 0f)
            close()
        }
        return Outline.Generic(path)
    }
}

/**
 * Floating Liquid Notch Bottom Navigation Bar.
 * Features a fluid Bezier curve notch cutout and elevated active tab bubble that glides horizontally across tabs.
 */
@Composable
fun EventPulseBottomNavigation(
    navController: NavController,
    eventViewModel: EventViewModel,
    authViewModel: AuthViewModel
) {
    val userMap by authViewModel.userData.collectAsState()
    val userRole = userMap?.get("role")?.toString() ?: "Attendee"

    // Hide Bottom Navigation for Admin
    if (userRole == "admin") return

    val items = remember(userRole) {
        if (userRole == "Organizer") {
            listOf(
                BottomBarTab(
                    route = "organizer_dashboard",
                    titleResId = R.string.dashboard,
                    icon = Icons.Default.Dashboard
                ),
                BottomBarTab(
                    route = BottomNavItem.Search.route,
                    titleResId = BottomNavItem.Search.titleResId,
                    icon = BottomNavItem.Search.icon
                ),
                BottomBarTab(
                    route = BottomNavItem.Profile.route,
                    titleResId = BottomNavItem.Profile.titleResId,
                    icon = BottomNavItem.Profile.icon
                )
            )
        } else {
            listOf(
                BottomBarTab(
                    route = BottomNavItem.Home.route,
                    titleResId = BottomNavItem.Home.titleResId,
                    icon = BottomNavItem.Home.icon
                ),
                BottomBarTab(
                    route = BottomNavItem.Search.route,
                    titleResId = BottomNavItem.Search.titleResId,
                    icon = BottomNavItem.Search.icon
                ),
                BottomBarTab(
                    route = BottomNavItem.Tickets.route,
                    titleResId = BottomNavItem.Tickets.titleResId,
                    icon = BottomNavItem.Tickets.icon
                ),
                BottomBarTab(
                    route = BottomNavItem.Profile.route,
                    titleResId = BottomNavItem.Profile.titleResId,
                    icon = BottomNavItem.Profile.icon
                )
            )
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ""

    val selectedIndex = remember(currentRoute, items) {
        val foundIndex = items.indexOfFirst { it.route == currentRoute }
        if (foundIndex >= 0) foundIndex else 0
    }

    val density = LocalDensity.current
    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.96f)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        val barWidthPx = with(density) { this@BoxWithConstraints.maxWidth.toPx() }
        val tabCount = items.size
        val tabWidthPx = if (tabCount > 0) barWidthPx / tabCount else barWidthPx

        // Target center X coordinate of the selected tab
        val targetNotchXPx = (selectedIndex * tabWidthPx) + (tabWidthPx / 2f)

        // Low-speed smooth spring transition for liquid notch movement
        val animatedNotchXPx by animateFloatAsState(
            targetValue = targetNotchXPx,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessVeryLow
            ),
            label = "LiquidNotchPosition"
        )

        val notchRadiusPx = with(density) { 24.dp.toPx() }
        val notchDepthPx = with(density) { 14.dp.toPx() }
        val cornerRadiusPx = with(density) { 20.dp.toPx() }

        val liquidNotchShape = remember(animatedNotchXPx, barWidthPx) {
            LiquidNotchShape(
                notchCenterX = animatedNotchXPx,
                notchRadius = notchRadiusPx,
                notchDepth = notchDepthPx,
                cornerRadius = cornerRadiusPx
            )
        }

        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Liquid Notch Navigation Bar Background Surface
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .align(Alignment.BottomCenter)
                    .shadow(
                        elevation = 4.dp,
                        shape = liquidNotchShape,
                        spotColor = activeColor.copy(alpha = 0.2f)
                    )
                    .background(
                        color = surfaceColor,
                        shape = liquidNotchShape
                    )
            )

            // Lower-profile Active Tab Bubble inside Liquid Notch Cutout
            val bubbleSizeDp = 46.dp
            val bubbleRadiusPx = with(density) { bubbleSizeDp.toPx() / 2f }
            val bubbleXPx = animatedNotchXPx - bubbleRadiusPx

            // Derive active index based on animated bubble position to prevent icon jump
            val activeIndex = if (tabWidthPx > 0) {
                (animatedNotchXPx / tabWidthPx).toInt().coerceIn(0, items.lastIndex)
            } else selectedIndex

            Box(
                modifier = Modifier
                    .offset(
                        x = with(density) { bubbleXPx.toDp() },
                        y = (-2).dp
                    )
                    .size(bubbleSizeDp)
                    .shadow(
                        elevation = 4.dp,
                        shape = CircleShape,
                        spotColor = activeColor.copy(alpha = 0.3f)
                    )
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                activeColor,
                                activeColor.copy(alpha = 0.85f)
                            )
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                val activeItem = items.getOrNull(activeIndex) ?: items[0]

                AnimatedContent(
                    targetState = activeItem,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(150)) togetherWith
                                fadeOut(animationSpec = tween(150))
                    },
                    label = "BubbleIconTransition"
                ) { item ->
                    Icon(
                        imageVector = item.icon,
                        contentDescription = stringResource(item.titleResId),
                        modifier = Modifier.size(24.dp),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

            // Tab Items Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .align(Alignment.BottomCenter),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { index, item ->
                    val isSelected = index == activeIndex

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                onTabClick(
                                    item = item,
                                    currentRoute = currentRoute,
                                    navController = navController,
                                    eventViewModel = eventViewModel,
                                    authViewModel = authViewModel
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (!isSelected) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = stringResource(item.titleResId),
                                    modifier = Modifier.size(22.dp),
                                    tint = inactiveColor
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = stringResource(item.titleResId),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = inactiveColor
                                )
                            }
                        } else {
                            // Active tab label positioned below the liquid notch
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 4.dp)
                            ) {
                                Text(
                                    text = stringResource(item.titleResId),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = activeColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Handles navigation click actions while retaining event fetching and backstack state logic.
 */
private fun onTabClick(
    item: BottomBarTab,
    currentRoute: String,
    navController: NavController,
    eventViewModel: EventViewModel,
    authViewModel: AuthViewModel
) {
    if (item.route == BottomNavItem.Home.route) {
        eventViewModel.fetchEvents()
        if (currentRoute != BottomNavItem.Home.route) {
            navController.navigate(BottomNavItem.Home.route) {
                popUpTo(BottomNavItem.Home.route) {
                    inclusive = false
                }
                launchSingleTop = true
            }
        }
    } else if (item.route == "organizer_dashboard") {
        val currentUserId = authViewModel.currentUserId ?: ""
        if (currentUserId.isNotEmpty()) {
            eventViewModel.fetchOrganizerEvents(currentUserId)
        }
        if (currentRoute != item.route) {
            navController.navigate(item.route) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    } else {
        if (currentRoute != item.route) {
            navController.navigate(item.route) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }
}
