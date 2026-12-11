package com.example.dnd_quedamos.core.ui.componentes

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.dnd_quedamos.resources.Res
import com.example.dnd_quedamos.resources.app_logo
import org.jetbrains.compose.resources.painterResource

/** Barra superior común. Por defecto muestra el logo. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DndTopBar(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    size: Dp = 80.dp,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    scroll: TopAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(),
    title: @Composable () -> Unit = {
        Image(
            painter = painterResource(Res.drawable.app_logo),
            contentDescription = "DnD Quedamos",
            modifier = Modifier.height(80.dp),
            contentScale = ContentScale.Fit,
        )
    },
) {
    CenterAlignedTopAppBar(
        modifier = modifier,
        title = title,
        navigationIcon = navigationIcon,
        actions = actions,
        expandedHeight = size,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = containerColor),
        scrollBehavior = scroll,
    )
}