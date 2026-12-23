package com.example.certamen.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.certamen.ui.theme.CertamenTypography
import com.example.certamen.ui.theme.Dimens
import com.example.certamen.ui.theme.label
import com.example.certamen.ui.theme.metric

@Composable
fun MetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    supportingColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    CertamenCard(modifier) {
        Text(
            label,
            style = MaterialTheme.typography.label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Dimens.xs))
        Text(
            value,
            style = CertamenTypography.metric,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (supporting != null) {
            Spacer(Modifier.height(Dimens.xs))
            Text(
                supporting,
                style = MaterialTheme.typography.label,
                color = supportingColor,
            )
        }
    }
}
