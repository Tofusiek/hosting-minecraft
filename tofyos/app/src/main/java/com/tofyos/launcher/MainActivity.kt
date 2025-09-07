package com.tofyos.launcher

import android.content.Intent
import android.content.pm.ResolveInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.rememberScrollableState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tofyos.launcher.ui.theme.TofyTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TofyTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    LauncherHome()
                }
            }
        }
    }
}

@Composable
private fun LauncherHome() {
    val context = LocalContext.current
    val pm = context.packageManager

    var showDrawer by remember { mutableStateOf(false) }

    val mainIntent = remember {
        Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
    }

    val apps by remember {
        mutableStateOf(pm.queryIntentActivities(mainIntent, 0).sortedBy { it.loadLabel(pm).toString().lowercase(Locale.getDefault()) })
    }

    Box(modifier = Modifier
        .fillMaxSize()
        .background(Color(0xFF0B0B0C))) {

        Column(modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 32.dp)) {
            ClockWidget(modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.weight(1f))
            DockRow(apps = apps.take(5))
            Spacer(Modifier.height(12.dp))
            DrawerHandle(onClick = { showDrawer = true })
        }

        AnimatedVisibility(visible = showDrawer) {
            AppDrawer(apps = apps, onDismiss = { showDrawer = false })
        }
    }
}

@Composable
private fun ClockWidget(modifier: Modifier = Modifier) {
    val time = remember { mutableStateOf("") }
    val date = remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            time.value = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            date.value = SimpleDateFormat("EEE d MMM", Locale.getDefault()).format(Date())
            kotlinx.coroutines.delay(1000)
        }
    }

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = time.value, fontSize = 64.sp, color = Color(0xFFEDEEF0), fontWeight = FontWeight.SemiBold, letterSpacing = (-1).sp)
        Text(text = date.value, fontSize = 16.sp, color = Color(0xFF9AA0A6))
    }
}

@Composable
private fun DockRow(apps: List<ResolveInfo>) {
    val context = LocalContext.current
    val pm = context.packageManager

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        apps.forEach { info ->
            val label = info.loadLabel(pm).toString()
            Box(modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Color(0xFF1C1D20))
                .clickable {
                    val intent = pm.getLaunchIntentForPackage(info.activityInfo.packageName)
                    if (intent != null) context.startActivity(intent)
                }, contentAlignment = Alignment.Center) {
                Text(text = label.take(1), color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun DrawerHandle(onClick: () -> Unit) {
    Box(modifier = Modifier
        .fillMaxWidth()
        .height(40.dp)
        .clip(CircleShape)
        .background(Color(0xFF141517))
        .clickable { onClick() }, contentAlignment = Alignment.Center) {
        Text("Swipe up for apps • Tap to open", color = Color(0xFF9AA0A6), fontSize = 12.sp)
    }
}

@Composable
private fun AppDrawer(apps: List<ResolveInfo>, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val pm = context.packageManager

    Surface(color = Color(0xF2151517), modifier = Modifier.fillMaxSize().clickable { onDismiss() }) {}

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.9f)
            .align(Alignment.BottomCenter),
        color = Color(0xFF0F1012),
        tonalElevation = 2.dp,
        shape = MaterialTheme.shapes.large
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Text("All apps", color = Color(0xFFEDEEF0), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(apps) { info ->
                    val label = info.loadLabel(pm).toString()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable {
                                val intent = pm.getLaunchIntentForPackage(info.activityInfo.packageName)
                                if (intent != null) context.startActivity(intent)
                                onDismiss()
                            }
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF1C1D20)), contentAlignment = Alignment.Center) {
                            Text(text = label.take(1), color = Color.White, fontWeight = FontWeight.Medium)
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(text = label, color = Color(0xFFEDEEF0), modifier = Modifier.weight(1f))
                        Text(text = "Open", color = Color(0xFF9FB2FF), textAlign = TextAlign.End)
                    }
                }
            }
        }
    }
}