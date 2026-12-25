package com.example.memories.feature.feature_other.presentation.screens.analytics.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memories.LocalTheme
import com.example.memories.core.presentation.components.shimmerWhile
import com.example.memories.ui.theme.CardDark
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.Ink
import com.example.memories.ui.theme.MemoriesTheme
import com.example.memories.ui.theme.PaperText
import com.example.memories.ui.theme.PaperTextSoft
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** The dark card at the top: total memories, the oldest memory's date and the words written. */
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun TotalMemoriesCard(
    total: Int,
    since: LocalDate?,
    totalWords: Int,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
) {
    val sinceText = since?.let {
        "Since ${it.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.getDefault()))}"
    }
    val wordsText = "${totalWords.grouped()} ${if (totalWords == 1) "word" else "words"} written"

    // Dark in both themes, so it always uses the dark palette's text colors.
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = if (LocalTheme.current) CardDark else Ink,
        contentColor = PaperText
    ) {
        // The shimmer takes its colors from the theme, and the light ones don't fit this card.
        MemoriesTheme(darkTheme = true) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "TOTAL MEMORIES",
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.8.sp,
                    color = PaperTextSoft
                )
                Text(
                    text = total.grouped(),
                    fontFamily = Fraunces,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 54.sp,
                    lineHeight = 60.sp,
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .shimmerWhile(isLoading)
                )
                Text(
                    text = listOfNotNull(sinceText, wordsText).joinToString(" · "),
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = PaperTextSoft,
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .shimmerWhile(isLoading)
                )
            }
        }
    }
}
