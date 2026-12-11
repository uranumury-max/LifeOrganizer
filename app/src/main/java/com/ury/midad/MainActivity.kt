package com.ury.midad

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF100B1C)
private val Panel = Color(0xFF211633)
private val Violet = Color(0xFF9B65F5)
private val Gold = Color(0xFFE9C77A)
private val Paper = Color(0xFFF4ECFF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Violet,
                secondary = Gold,
                background = Ink,
                surface = Panel,
                onPrimary = Color.White,
                onBackground = Paper,
                onSurface = Paper
            )) {
                MidadStartScreen()
            }
        }
    }
}

@Composable
private fun MidadStartScreen() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Ink
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("مِداد", fontSize = 46.sp, fontWeight = FontWeight.Bold, color = Paper)
            Text("M I D A D", fontSize = 13.sp, color = Gold, letterSpacing = 5.sp)
            Spacer(Modifier.size(28.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Panel, RoundedCornerShape(24.dp))
                    .padding(22.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("حيث تلتقي الكلمة بالقلوب", color = Gold, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        "مساحة تجمع الكتّاب والقرّاء، وتمنح كل حكاية مكاناً تستحقه.",
                        color = Paper,
                        fontSize = 15.sp,
                        lineHeight = 25.sp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("قريباً: اقرأ • اكتب • اكتشف", color = Violet, fontSize = 13.sp)
                    }
                }
            }
            Spacer(Modifier.size(34.dp))
            Text("برمجة وتطوير: كرم محمد الشيخ", color = Color(0xFF9D91AC), fontSize = 12.sp)
        }
    }
}
