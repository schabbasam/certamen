package com.example.certamen.ui.components

import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.certamen.ui.theme.rank

@Composable
fun RankBadge(
    rank: Int,
    modifier: Modifier = Modifier,
) {
    Text(
        "${rank}.",
        style = MaterialTheme.typography.rank,
        textAlign = TextAlign.Center,
        maxLines = 1,
        modifier = modifier.width(60.dp),
        color =
            if (rank in 1..3) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
