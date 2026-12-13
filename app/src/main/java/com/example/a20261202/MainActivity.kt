package com.example.a20261202

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.a20261202.ui.theme.ExpiredRed
import com.example.a20261202.ui.theme.SafeGreen
import com.example.a20261202.ui.theme.SoonOrange
import com.example.a20261202.ui.theme._20261202Theme
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeParseException
import java.time.temporal.ChronoUnit

data class Food(
    val id: Int,
    val name: String,
    val quantity: Int,
    val expiryDate: LocalDate
)

fun getDaysLeft(expiryDate: LocalDate): Long {
    return ChronoUnit.DAYS.between(LocalDate.now(), expiryDate)
}

fun getStatus(daysLeft: Long): String {
    return when {
        daysLeft < 0 -> "기한 지남"
        daysLeft <= 3 -> "임박"
        else -> "여유"
    }
}

fun getDdayText(daysLeft: Long): String {
    return when {
        daysLeft > 0 -> "D-$daysLeft"
        daysLeft == 0L -> "D-Day"
        else -> "D+${-daysLeft}"
    }
}

fun getStatusColor(status: String): Color {
    return when (status) {
        "기한 지남" -> ExpiredRed
        "임박" -> SoonOrange
        else -> SafeGreen
    }
}

fun saveFoods(context: Context, foods: List<Food>) {
    val array = JSONArray()
    for (food in foods) {
        val item = JSONObject()
        item.put("id", food.id)
        item.put("name", food.name)
        item.put("quantity", food.quantity)
        item.put("expiryDate", food.expiryDate.toString())
        array.put(item)
    }
    val file = File(context.filesDir, "food_data.json")
    file.writeText(array.toString())
}

fun loadFoods(context: Context): List<Food>? {
    val file = File(context.filesDir, "food_data.json")
    if (!file.exists()) {
        return emptyList()
    }
    return try {
        val array = JSONArray(file.readText())
        val result = mutableListOf<Food>()
        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)
            result.add(
                Food(
                    id = item.getInt("id"),
                    name = item.getString("name"),
                    quantity = item.getInt("quantity"),
                    expiryDate = LocalDate.parse(item.getString("expiryDate"))
                )
            )
        }
        result
    } catch (e: Exception) {
        null
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        setContent {
            _20261202Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    FridgeApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun FridgeApp(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val loadedFoods = remember { loadFoods(context) }
    val loadFailed = loadedFoods == null
    val foods = remember {
        mutableStateListOf<Food>().apply { addAll(loadedFoods ?: emptyList()) }
    }
    var nextId by remember { mutableIntStateOf((loadedFoods?.maxOfOrNull { it.id } ?: 0) + 1) }

    NavHost(
        navController = navController,
        startDestination = "home",
        modifier = modifier
    ) {
        composable("home") {
            HomeScreen(
                foods = foods,
                loadFailed = loadFailed,
                onOpenList = { filter -> navController.navigate("list/$filter") },
                onAddFood = { navController.navigate("edit/-1") }
            )
        }

        composable(
            route = "list/{filter}",
            arguments = listOf(navArgument("filter") { type = NavType.StringType })
        ) { backStackEntry ->
            val filter = backStackEntry.arguments?.getString("filter") ?: "ALL"

            ListScreen(
                foods = foods,
                initialFilter = filter,
                onEditFood = { foodId -> navController.navigate("edit/$foodId") },
                onAddFood = { navController.navigate("edit/-1") },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "edit/{foodId}",
            arguments = listOf(navArgument("foodId") { type = NavType.IntType })
        ) { backStackEntry ->
            val foodId = backStackEntry.arguments?.getInt("foodId") ?: -1
            val food = foods.find { it.id == foodId }

            EditScreen(
                food = food,
                onSave = { name, quantity, date ->
                    if (food == null) {
                        foods.add(Food(nextId, name, quantity, date))
                        nextId++
                    } else {
                        val index = foods.indexOfFirst { it.id == food.id }
                        if (index != -1) {
                            foods[index] = Food(food.id, name, quantity, date)
                        }
                    }
                    if (!loadFailed) {
                        saveFoods(context, foods)
                    }
                    navController.popBackStack()
                },
                onDelete = {
                    foods.removeAll { it.id == foodId }
                    if (!loadFailed) {
                        saveFoods(context, foods)
                    }
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}

@Composable
fun ScreenHeader(title: String, subtitle: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.primary,
                RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
            )
            .padding(start = 8.dp, end = 20.dp, top = 12.dp, bottom = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "뒤로 가기",
                tint = Color.White
            )
        }
        Column {
            Text(
                title,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )
        }
    }
}

@Composable
fun StatusCard(
    icon: ImageVector,
    label: String,
    value: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color)
            Text(value, style = MaterialTheme.typography.headlineMedium, color = color)
            Text(
                label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun HomeScreen(
    foods: List<Food>,
    loadFailed: Boolean,
    onOpenList: (String) -> Unit,
    onAddFood: () -> Unit
) {
    val totalKinds = foods.size
    val totalQuantity = foods.sumOf { it.quantity }
    val soonCount = foods.count { getStatus(getDaysLeft(it.expiryDate)) == "임박" }
    val expiredCount = foods.count { getStatus(getDaysLeft(it.expiryDate)) == "기한 지남" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
        ) {
            Image(
                painter = painterResource(R.drawable.fresh_vegetables),
                contentDescription = "신선한 채소 이미지",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color(0xCC00332D))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(20.dp)
            ) {
                Text(
                    "냉장고 구조대",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Text(
                    "소비기한 임박 식재료를 놓치지 마세요",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (loadFailed) {
                Text(
                    "저장된 데이터를 불러오지 못했습니다. 기존 파일은 덮어쓰지 않으며, 이번 실행의 변경 내용은 저장되지 않습니다.",
                    color = MaterialTheme.colorScheme.error
                )
            }

            Text("식재료 현황", style = MaterialTheme.typography.titleMedium)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatusCard(
                    icon = Icons.AutoMirrored.Filled.List,
                    label = "전체 식재료",
                    value = "${totalKinds}종",
                    color = MaterialTheme.colorScheme.primary,
                    onClick = { onOpenList("ALL") },
                    modifier = Modifier.weight(1f)
                )
                StatusCard(
                    icon = Icons.Default.ShoppingCart,
                    label = "전체 수량",
                    value = "$totalQuantity",
                    color = MaterialTheme.colorScheme.primary,
                    onClick = { onOpenList("ALL") },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatusCard(
                    icon = Icons.Default.Notifications,
                    label = "소비기한 임박",
                    value = "${soonCount}개",
                    color = SoonOrange,
                    onClick = { onOpenList("SOON") },
                    modifier = Modifier.weight(1f)
                )
                StatusCard(
                    icon = Icons.Default.Warning,
                    label = "소비기한 지남",
                    value = "${expiredCount}개",
                    color = ExpiredRed,
                    onClick = { onOpenList("EXPIRED") },
                    modifier = Modifier.weight(1f)
                )
            }

            Button(
                onClick = onAddFood,
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("식재료 등록")
            }
        }
    }
}

@Composable
fun FilterButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (selected) {
        Button(
            onClick = onClick,
            modifier = modifier,
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            Text(label, maxLines = 1)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier,
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            Text(label, maxLines = 1)
        }
    }
}

@Composable
fun ListScreen(
    foods: List<Food>,
    initialFilter: String,
    onEditFood: (Int) -> Unit,
    onAddFood: () -> Unit,
    onBack: () -> Unit
) {
    var currentFilter by rememberSaveable { mutableStateOf(initialFilter) }
    var searchText by rememberSaveable { mutableStateOf("") }

    val shownFoods = foods
        .filter { food ->
            val status = getStatus(getDaysLeft(food.expiryDate))
            val matchesFilter = when (currentFilter) {
                "SOON" -> status == "임박"
                "EXPIRED" -> status == "기한 지남"
                "SAFE" -> status == "여유"
                else -> true
            }
            val matchesSearch = food.name.contains(searchText.trim(), ignoreCase = true)
            matchesFilter && matchesSearch
        }
        .sortedBy { it.expiryDate }

    val emptyMessage = if (foods.isEmpty()) {
        "등록된 식재료가 없습니다."
    } else {
        "조건에 맞는 식재료가 없습니다."
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenHeader(
                title = "식재료 목록",
                subtitle = "${shownFoods.size}개 표시 중",
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchText,
                        onValueChange = { searchText = it },
                        label = { Text("이름 검색") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Search, contentDescription = null)
                        },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = {
                            searchText = ""
                            currentFilter = "ALL"
                        },
                        modifier = Modifier.height(56.dp)
                    ) {
                        Text("초기화")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterButton("전체", currentFilter == "ALL", { currentFilter = "ALL" }, Modifier.weight(1f))
                    FilterButton("임박", currentFilter == "SOON", { currentFilter = "SOON" }, Modifier.weight(1f))
                    FilterButton("기한 지남", currentFilter == "EXPIRED", { currentFilter = "EXPIRED" }, Modifier.weight(1f))
                    FilterButton("여유", currentFilter == "SAFE", { currentFilter = "SAFE" }, Modifier.weight(1f))
                }

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    if (shownFoods.isEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                emptyMessage,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 88.dp)
                        ) {
                            items(shownFoods, key = { it.id }) { food ->
                                FoodItem(food = food, onClick = { onEditFood(food.id) })
                            }
                        }
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = onAddFood,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            icon = { Icon(imageVector = Icons.Default.Add, contentDescription = null) },
            text = { Text("식재료 등록") }
        )
    }
}

@Composable
fun FoodItem(food: Food, onClick: () -> Unit) {
    val daysLeft = getDaysLeft(food.expiryDate)
    val status = getStatus(daysLeft)
    val statusColor = getStatusColor(status)

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(statusColor)
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(food.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "수량 ${food.quantity}  ·  소비기한 ${food.expiryDate}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        getDdayText(daysLeft),
                        style = MaterialTheme.typography.titleMedium,
                        color = statusColor
                    )
                    Text(
                        status,
                        style = MaterialTheme.typography.labelLarge,
                        color = statusColor,
                        modifier = Modifier
                            .background(
                                statusColor.copy(alpha = 0.12f),
                                MaterialTheme.shapes.extraSmall
                            )
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun EditScreen(
    food: Food?,
    onSave: (String, Int, LocalDate) -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf(food?.name ?: "") }
    var quantityText by remember { mutableStateOf(food?.quantity?.toString() ?: "") }
    var dateText by remember { mutableStateOf(food?.expiryDate?.toString() ?: "") }
    var errorMessage by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val title = if (food == null) "식재료 등록" else "식재료 수정"
    val subtitle = if (food == null) "새 식재료를 등록합니다" else "식재료 정보를 수정합니다"

    val previewDate = try {
        LocalDate.parse(dateText)
    } catch (e: DateTimeParseException) {
        null
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("식재료 삭제") },
            text = { Text("${food?.name ?: ""}을(를) 삭제할까요?") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        onDelete()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ExpiredRed)
                ) {
                    Text("삭제")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDeleteDialog = false }) {
                    Text("취소")
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(title = title, subtitle = subtitle, onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("식재료 이름") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = null)
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = quantityText,
                onValueChange = { quantityText = it },
                label = { Text("수량") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.ShoppingCart, contentDescription = null)
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = dateText,
                onValueChange = { dateText = it },
                label = { Text("소비기한 (YYYY-MM-DD)") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.DateRange, contentDescription = null)
                },
                supportingText = { Text("예: 2026-12-31") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (previewDate != null) {
                val days = getDaysLeft(previewDate)
                val status = getStatus(days)
                Text(
                    "${getDdayText(days)}  ·  $status",
                    style = MaterialTheme.typography.titleMedium,
                    color = getStatusColor(status)
                )
            }

            if (errorMessage.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.error.copy(alpha = 0.1f),
                            MaterialTheme.shapes.small
                        )
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                    Text(
                        errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            Button(
                onClick = {
                    val quantity = quantityText.toIntOrNull()
                    val date = try {
                        LocalDate.parse(dateText)
                    } catch (e: DateTimeParseException) {
                        null
                    }

                    if (name.isBlank()) {
                        errorMessage = "식재료 이름을 입력해 주세요."
                    } else if (quantity == null || quantity <= 0) {
                        errorMessage = "수량은 1 이상의 숫자로 입력해 주세요."
                    } else if (date == null) {
                        errorMessage = "소비기한을 YYYY-MM-DD 형식의 실제 날짜로 입력해 주세요."
                    } else {
                        onSave(name.trim(), quantity, date)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Icon(imageVector = Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (food == null) "등록" else "수정 저장")
            }

            if (food != null) {
                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    border = BorderStroke(1.dp, ExpiredRed),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ExpiredRed)
                ) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("삭제")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    _20261202Theme {
        HomeScreen(foods = emptyList(), loadFailed = false, onOpenList = {}, onAddFood = {})
    }
}