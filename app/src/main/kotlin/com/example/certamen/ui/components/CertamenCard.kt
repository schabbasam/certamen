package com.example.certamen.ui.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import com.example.certamen.ui.theme.CertamenShapes

@Composable
fun CertamenCard(
    modifier: Modifier = Modifier,
    shape: Shape = CertamenShapes.medium,
    content: @Composable ColumnScope.() -> Unit,
) {}
