package com.ury.midad

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF100B1C)
private val Panel = Color(0xFF211633)
private val Soft = Color(0xFF2B1D40)
private val Violet = Color(0xFF9B65F5)
private val Gold = Color(0xFFE9C77A)
private val Paper = Color(0xFFF4ECFF)
private val Muted = Color(0xFFB9ADC9)

private enum class Tab(val title: String, val icon: String) {
    Read("اقرأ", "▤"), Write("اكتب", "✎"), Explore("تصفّح", "⌕"),
    Communities("مجتمعات", "◎"), Leaders("الصدارة", "♛")
}
private data class Book(val title: String, val author: String, val type: String, val rating: String, val about: String)
private val books = listOf(
    Book("أطياف الروح", "ليلى الأحمد", "رواية • خيال", "4.9", "حكاية عن الذاكرة والأماكن التي تسكننا."),
    Book("على حافة الضوء", "آدم ناصر", "رواية • اجتماعي", "4.8", "رحلة بحث عن بداية جديدة وسط مدينة لا تنام."),
    Book("رسائل لم تصل", "سلمى ياسين", "خواطر", "4.7", "نصوص قصيرة عن المسافات والكلمات المؤجلة.")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Violet, secondary = Gold, background = Ink, surface = Panel,
                onPrimary = Color.White, onBackground = Paper, onSurface = Paper
            )) { MidadApp() }
        }
    }
}

@Composable
private fun MidadApp() {
    var tab by remember { mutableStateOf(Tab.Read) }
    var query by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var chapter by remember { mutableStateOf("") }
    val chapters = remember { mutableStateListOf<String>() }

    Scaffold(
        containerColor = Ink,
        bottomBar = {
            Row(
                Modifier.fillMaxWidth().background(Panel).padding(vertical = 8.dp, horizontal = 3.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Tab.entries.forEach { item ->
                    Column(
                        Modifier.weight(1f).clickable { tab = item }.padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(item.icon, color = if (tab == item) Gold else Muted, fontSize = 21.sp)
                        Text(item.title, color = if (tab == item) Paper else Muted, fontSize = 10.sp,
                            fontWeight = if (tab == item) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
        }
    ) { inset ->
        Column(Modifier.fillMaxSize().padding(inset)) {
            Header()
            when (tab) {
                Tab.Read -> ReadScreen(query, { query = it })
                Tab.Write -> WriteScreen(title, { title = it }, summary, { summary = it },
                    chapter, { chapter = it }, chapters)
                Tab.Explore -> ExploreScreen()
                Tab.Communities -> CommunitiesScreen()
                Tab.Leaders -> LeadersScreen()
            }
        }
    }
}

@Composable
private fun Header() {
    Row(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("مِداد", color = Paper, fontSize = 29.sp, fontWeight = FontWeight.Bold)
            Text("مساحة الحكايات والكلمات", color = Muted, fontSize = 11.sp)
        }
        Text("◉", color = Gold, fontSize = 24.sp)
    }
}

@Composable
private fun ReadScreen(query: String, onQuery: (String) -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Soft),
                shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("✦ اقتباس اليوم", color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("«بعض الحكايات لا تنتهي حين نغلق الكتاب، بل تبدأ عندها.»",
                        color = Paper, fontSize = 18.sp, lineHeight = 29.sp, fontWeight = FontWeight.Medium)
                    Text("— من دفتر الحكايات", color = Muted, fontSize = 11.sp)
                }
            }
        }
        item {
            OutlinedTextField(query, onQuery, Modifier.fillMaxWidth(), singleLine = true,
                placeholder = { Text("ابحث عن رواية أو كاتب...") }, shape = RoundedCornerShape(16.dp))
        }
        item { Heading("أعمال تستحق القراءة", "مختارات مِداد") }
        items(books.filter { it.title.contains(query, true) || it.author.contains(query, true) || query.isBlank() }) {
            BookCard(it)
        }
        item {
            Text("برمجة وتطوير: كرم محمد الشيخ", color = Muted, fontSize = 11.sp,
                modifier = Modifier.fillMaxWidth().padding(12.dp), textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun BookCard(book: Book) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)) {
        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(13.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.size(66.dp, 88.dp).background(Soft, RoundedCornerShape(11.dp)),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text("✧", color = Gold, fontSize = 25.sp)
                Text("مِداد", color = Paper, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(book.title, color = Paper, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("بقلم ${book.author}", color = Muted, fontSize = 12.sp)
                Text(book.about, color = Muted, fontSize = 12.sp, lineHeight = 19.sp)
                Text("${book.type}   ★ ${book.rating}", color = Gold, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun WriteScreen(
    title: String, onTitle: (String) -> Unit,
    summary: String, onSummary: (String) -> Unit,
    chapter: String, onChapter: (String) -> Unit,
    chapters: MutableList<String>
) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Heading("استوديو الكتابة", "مسودتك تبدأ من هنا") }
        item { OutlinedTextField(title, onTitle, Modifier.fillMaxWidth(),
            label = { Text("عنوان العمل") }, singleLine = true) }
        item { OutlinedTextField(summary, onSummary, Modifier.fillMaxWidth(),
            label = { Text("نبذة قصيرة") }, minLines = 2) }
        item { Heading("الفصول", "${chapters.size} فصل") }
        item { OutlinedTextField(chapter, onChapter, Modifier.fillMaxWidth(),
            label = { Text("عنوان الفصل ومحتواه") }, minLines = 5) }
        item {
            Button(onClick = { if (chapter.isNotBlank()) { chapters.add(chapter.trim()); onChapter("") } },
                Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Violet)) {
                Text("إضافة الفصل")
            }
        }
        items(chapters) { saved ->
            Card(colors = CardDefaults.cardColors(containerColor = Panel), modifier = Modifier.fillMaxWidth()) {
                Text(saved, color = Paper, modifier = Modifier.padding(14.dp), maxLines = 3)
            }
        }
        item { Text("المسودة محفوظة مؤقتاً داخل الواجهة. الحفظ الدائم والنشر السحابي سيُضافان بعد ربط قاعدة البيانات.",
            color = Muted, fontSize = 11.sp, lineHeight = 18.sp) }
    }
}

@Composable
private fun ExploreScreen() {
    val categories = listOf("الروايات", "القصص القصيرة", "الخواطر", "الاقتباسات", "الأعمال المكتملة", "الأعمال الجديدة")
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Heading("اكتشف عوالم جديدة", "مسارات مقترحة") }
        items(categories) { label ->
            Card(Modifier.fillMaxWidth().clickable { }, colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(16.dp)) {
                Row(Modifier.padding(18.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(label, color = Paper, fontSize = 16.sp)
                    Text("‹", color = Gold, fontSize = 22.sp)
                }
            }
        }
    }
}

@Composable
private fun CommunitiesScreen() {
    val groups = listOf("نادي أطياف الروح", "قرّاء الأدب العربي", "ورشة كتابة الرواية")
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Heading("مجتمعات القرّاء", "كل حكاية تجمع حولها أشخاصاً") }
        items(groups) { name ->
            Card(colors = CardDefaults.cardColors(containerColor = Panel), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(name, color = Paper, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("مساحة للنقاش وتبادل الانطباعات والأفكار.", color = Muted, fontSize = 12.sp)
                    Text("استكشاف المجتمع  ←", color = Gold, fontSize = 12.sp)
                }
            }
        }
        item { Text("الدردشة والغرف الصوتية ستُفعّل بعد بناء نظام الحسابات والمجتمعات.",
            color = Muted, fontSize = 11.sp) }
    }
}

@Composable
private fun LeadersScreen() {
    val readers = listOf("نور الهدى" to "2,450 XP", "آدم الكاتب" to "2,120 XP",
        "ليان" to "1,870 XP", "سليم" to "1,540 XP")
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)) {
        item { Heading("قائمة الصدارة", "القرّاء الأكثر نشاطاً") }
        items(readers.withIndex().toList()) { entry ->
            Card(colors = CardDefaults.cardColors(containerColor = Panel), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically) {
                    Text("#${entry.index + 1}   ${entry.value.first}", color = Paper, fontWeight = FontWeight.SemiBold)
                    Text(entry.value.second, color = Gold, fontSize = 13.sp)
                }
            }
        }
        item { Text("الأرقام تجريبية؛ سيُحتسب XP من الخادم بعد ربط قاعدة البيانات.",
            color = Muted, fontSize = 11.sp) }
    }
}

@Composable
private fun Heading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, color = Paper, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 11.sp)
    }
}
