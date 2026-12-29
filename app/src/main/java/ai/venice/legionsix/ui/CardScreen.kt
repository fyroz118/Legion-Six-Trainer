package ai.venice.legionsix.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.venice.legionsix.data.AppState
import ai.venice.legionsix.data.Content

@Composable
fun CardScreen(state: AppState) {
    ScreenColumn {
        Spacer(Modifier.height(4.dp))
        Title("Medical")
        Sub("You know more of this than anyone else who'll be there.")
        Spacer(Modifier.height(16.dp))

        Content.med.forEach { (title, body) ->
            var open by remember { mutableStateOf(false) }
            Sheet {
                Row(
                    Modifier.fillMaxWidth().clickable { open = !open },
                    Arrangement.SpaceBetween, Alignment.CenterVertically
                ) {
                    Text(title, fontWeight = FontWeight.Medium, fontSize = 15.sp,
                        modifier = Modifier.weight(1f))
                    Box(
                        Modifier
                            .size(26.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (open) Ink.amber else Ink.surfaceHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (open) "–" else "+", fontSize = 14.sp,
                            color = if (open) Ink.onAccent else Ink.muted)
                    }
                }
                AnimatedVisibility(open) {
                    Text(body, fontSize = 13.sp, lineHeight = 19.sp,
                        color = Ink.muted, modifier = Modifier.padding(top = 10.dp))
                }
            }
            Spacer(Modifier.height(9.dp))
        }

        SectionHead("Kit")
        Sheet {
            Text(
                "Training mat · heavy bag · hand wraps and gloves for bag work · resistance band · backpack · water cans · stopwatch · training log.",
                fontSize = 12.sp, lineHeight = 18.sp, color = Ink.muted
            )
        }

        SectionHead("Nutrition")
        Sheet {
            Text(
                when (state.block) {
                    1 -> "2,300–2,500 kcal · 140–160 g protein · carbs before interval, ruck and pressure days · 3 L water, salt on rucks."
                    2 -> "2,400–2,600 kcal · 150–170 g protein · extra 300 kcal carb before sparring and rucks."
                    else -> "2,500–2,700 kcal · 160–180 g protein · stop cutting at 17%."
                },
                fontSize = 12.sp, lineHeight = 18.sp, color = Ink.muted
            )
            Spacer(Modifier.height(8.dp))
            Text("Ferritin and B12 at week 1 and week 12.", fontSize = 12.sp, color = Ink.amber)
        }

        SectionHead("Solo variant")
        Sheet {
            Content.solo.forEach {
                Text("· $it", fontSize = 12.sp, lineHeight = 18.sp, color = Ink.muted,
                    modifier = Modifier.padding(bottom = 5.dp))
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
