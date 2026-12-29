package ai.venice.legionsix.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class Slide(val kicker: String, val title: String, val body: String)

private val slides = listOf(
    Slide("Block one · week one", "Thirty-eight weeks.\nOne ladder.",
        "Foundations, then the weapon, then the defence. Nothing here is a gym test — every gate maps to something that keeps you alive."),
    Slide("Daily twelve", "Feet first,\nevery day.",
        "Six minutes barefoot, six in shoes, on concrete. The cheapest thing in the program and the most load-bearing."),
    Slide("Follow along", "It speaks.\nYou move.",
        "Every session runs itself — sets, rests, timers, callouts. Lock the screen, put the phone down, work.")
)

@Composable
fun OnboardingScreen(onDone: () -> Unit) {
    val pager = rememberPagerState { slides.size }
    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Spacer(Modifier.height(48.dp))
        Text("LEGION SIX", fontFamily = FontFamily.Monospace, fontSize = 12.sp,
            letterSpacing = 6.sp, color = Ink.amber)
        Spacer(Modifier.weight(1f))
        HorizontalPager(pager, Modifier.weight(8f)) { page ->
            val s = slides[page]
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
                Kicker(s.kicker, Ink.amber)
                Spacer(Modifier.height(14.dp))
                Text(s.title, fontSize = 40.sp, lineHeight = 42.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(16.dp))
                Sub(s.body)
            }
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 20.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            slides.indices.forEach { i ->
                Box(
                    Modifier
                        .height(3.dp)
                        .width(if (i == pager.currentPage) 28.dp else 12.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (i == pager.currentPage) Ink.amber else Ink.stroke)
                )
            }
        }
        Spacer(Modifier.weight(1f))
        Cta(if (pager.currentPage == slides.lastIndex) "Start week one" else "Next") {
            if (pager.currentPage == slides.lastIndex) onDone()
        }
        Spacer(Modifier.height(20.dp))
    }
}
