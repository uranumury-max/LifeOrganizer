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
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay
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
    val context = LocalContext.current
    val draftStore = remember(context) { DraftStore(context) }
    var draftLoaded by remember { mutableStateOf(false) }
    var draftSaveStatus by remember { mutableStateOf("جارٍ تجهيز المسودة") }

    LaunchedEffect(draftStore) {
        val savedDraft = draftStore.read()
        title = savedDraft.title
        summary = savedDraft.summary
        chapters.clear()
        chapters.addAll(savedDraft.chapters)
        draftLoaded = true
    }

    LaunchedEffect(draftLoaded, title, summary, chapters.toList()) {
        if (draftLoaded) {
            draftSaveStatus = "توجد تغييرات غير محفوظة"
            try {
                delay(500)
                draftStore.save(LocalDraft(title, summary, chapters.toList()))
                draftSaveStatus = "محفوظ على هذا الجهاز"
            } catch (_: Exception) {
                draftSaveStatus = "تعذّر حفظ المسودة"
            }
        }
    }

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
                Tab.Write -> if (draftLoaded) {
                    WriteScreen(title, { title = it }, summary, { summary = it },
                        chapter, { chapter = it }, chapters, draftSaveStatus)
                } else {
                    DraftLoadingScreen()
                }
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
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Heading("اقرأ", "اكتشف الأعمال الأدبية المنشورة على مِداد") }
        item {
            OutlinedTextField(query, onQuery, Modifier.fillMaxWidth(), singleLine = true,
                placeholder = { Text("ابحث عن عمل أو كاتب") }, shape = RoundedCornerShape(16.dp))
        }
        item {
            EmptyState("✧", if (query.isBlank()) "لا توجد أعمال منشورة بعد" else "لا توجد نتائج",
                if (query.isBlank()) "ستظهر هنا الأعمال الأدبية فور نشرها من الكتّاب."
                else "لم نعثر على نتائج مطابقة. جرّب عبارة بحث أخرى.")
        }
        item {
            Text("برمجة وتطوير: كرم محمد الشيخ", color = Muted, fontSize = 11.sp,
                modifier = Modifier.fillMaxWidth().padding(12.dp), textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun DraftLoadingScreen() {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(color = Gold)
        Spacer(Modifier.height(16.dp))
        Text("جارٍ استعادة مسودتك...", color = Paper, fontSize = 15.sp)
    }
}

@Composable
private fun WriteScreen(
    title: String, onTitle: (String) -> Unit,
    summary: String, onSummary: (String) -> Unit,
    chapter: String, onChapter: (String) -> Unit,
    chapters: MutableList<String>,
    saveStatus: String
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
        item {
            Text(saveStatus, color = if (saveStatus == "محفوظ على هذا الجهاز") Gold else Muted,
                fontSize = 11.sp)
            Text("هذه مسودة محلية واحدة. النشر والمزامنة بين الأجهزة غير متاحين بعد.",
                color = Muted, fontSize = 11.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun ExploreScreen() {
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Heading("تصفّح", "اعثر على ما يستحق وقتك")
        EmptyState("⌕", "مساحة الاكتشاف قيد التجهيز",
            "ستُتاح هنا تصنيفات الأعمال والاقتراحات والفرز عندما يصبح محتوى مِداد متاحاً.")
    }
}

@Composable
private fun CommunitiesScreen() {
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Heading("المجتمعات", "ناقش الأعمال وتواصل مع القرّاء")
        EmptyState("◎", "لا توجد مجتمعات بعد",
            "ستظهر مجتمعات الأعمال ومساحات النقاش بعد تفعيل الحسابات وربط قاعدة البيانات.")
    }
}

@Composable
private fun LeadersScreen() {
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Heading("قائمة الصدارة", "التقدير يُبنى على المشاركة الحقيقية")
        EmptyState("♛", "الصدارة لم تبدأ بعد",
            "ستظهر المراتب والنقاط بعد إطلاق نظام النشاط واحتساب XP من الخادم.")
    }
}

@Composable
private fun EmptyState(symbol: String, title: String, message: String) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(62.dp).background(Soft, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center) {
                Text(symbol, color = Gold, fontSize = 29.sp)
            }
            Text(title, color = Paper, fontSize = 17.sp, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center)
            Text(message, color = Muted, fontSize = 12.sp, lineHeight = 20.sp,
                textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun Heading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, color = Paper, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 11.sp)
    }
}
