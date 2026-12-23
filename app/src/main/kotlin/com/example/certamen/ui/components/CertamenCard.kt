package com.example.certamen.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import com.example.certamen.ui.theme.CertamenShapes
import com.example.certamen.ui.theme.Dimens

@Composable
fun CertamenCard(
    modifier: Modifier = Modifier,
    shape: Shape = CertamenShapes.medium,
    // ColumnScope is the interface that holds Column specific modifiers
    // this right here is a composable lamda with no parameters
    content: @Composable ColumnScope.() -> Unit,
) {
    // surface paints the background and clips the content
    Surface(
        modifier = modifier,
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            Modifier.padding(Dimens.l),
            content = content,
        )
    }
}
