package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CarBrand
import com.example.ui.theme.JetBrainsMonoFamily

@DrawableRes
private fun CarBrand.logoDrawableRes(): Int = when (this) {
    CarBrand.PEUGEOT -> R.drawable.ic_brand_peugeot
    CarBrand.IKCO -> R.drawable.ic_brand_ikco
    CarBrand.SAIPA -> R.drawable.ic_brand_saipa
    CarBrand.RENAULT -> R.drawable.ic_brand_renault
    CarBrand.CITROEN -> R.drawable.ic_brand_citroen
}

/**
 * Sleek translucent glass emblem badge displaying the real official automaker
 * vector logo in the physical top-left corner of the dashboard speedometer widget.
 */
@Composable
fun CarBrandLogoBadge(
    brand: CarBrand,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF070E1A).copy(alpha = 0.74f),
        border = BorderStroke(1.dp, Color(0xFFCFD9E6).copy(alpha = 0.28f)),
        modifier = modifier
            .semantics { contentDescription = "لوگوی رسمی شرکت سازنده ${brand.labelFa}" }
            .testTag("car_brand_logo_${brand.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Image(
                painter = painterResource(id = brand.logoDrawableRes()),
                contentDescription = brand.labelFa,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = brand.shortCode,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                color = Color(0xFFDCE6F2),
                maxLines = 1
            )
        }
    }
}
