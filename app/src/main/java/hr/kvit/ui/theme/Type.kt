package hr.kvit.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

private val Base = Typography()

val KvitTypography = Typography(
    headlineLarge = Base.headlineLarge.copy(fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.03).em),
    headlineMedium = Base.headlineMedium.copy(fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.02).em),
    headlineSmall = Base.headlineSmall.copy(fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.02).em),
    titleLarge = Base.titleLarge.copy(fontWeight = FontWeight.Bold),
    titleMedium = Base.titleMedium.copy(fontWeight = FontWeight.Bold),
    bodyMedium = Base.bodyMedium.copy(fontSize = 15.sp),
    bodySmall = Base.bodySmall.copy(fontSize = 12.sp),
    labelLarge = Base.labelLarge.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
    labelMedium = Base.labelMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
    labelSmall = Base.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.05.em)
)

val AmountStyle = TextStyle(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum")
