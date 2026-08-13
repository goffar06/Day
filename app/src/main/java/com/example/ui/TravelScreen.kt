package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.ChecklistEntity
import com.example.data.model.Place
import com.example.data.model.TripEntity
import com.example.ui.theme.DeleteRedBackground
import com.example.ui.theme.DeleteRedText
import com.example.ui.theme.FavoriteBg
import com.example.ui.theme.ProPolishBackground
import com.example.ui.theme.ProPolishBorder
import com.example.ui.theme.ProPolishOnPrimaryContainer
import com.example.ui.theme.ProPolishPrimary
import com.example.ui.theme.ProPolishPrimaryContainer
import com.example.ui.theme.ProPolishSurface
import com.example.ui.theme.ProPolishSurfaceContainer
import com.example.ui.theme.TealMapAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TileFlightBg
import com.example.ui.theme.TileFlightBorder
import com.example.ui.theme.TileFlightText
import com.example.ui.theme.TileFoodBg
import com.example.ui.theme.TileFoodBorder
import com.example.ui.theme.TileFoodText
import com.example.ui.theme.TileHotelBg
import com.example.ui.theme.TileHotelBorder
import com.example.ui.theme.TileHotelText
import com.example.ui.theme.TileMuseumBg
import com.example.ui.theme.TileMuseumBorder
import com.example.ui.theme.TileMuseumText
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TravelScreen(
    viewModel: TravelViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val places by viewModel.filteredPlaces.collectAsState()
    val tripPlan by viewModel.tripPlan.collectAsState()
    val checklist by viewModel.checklist.collectAsState()
    val selectedPlace by viewModel.selectedPlace.collectAsState()
    val showAddPlaceDialog by viewModel.showAddPlaceDialog.collectAsState()
    val showAddChecklistDialog by viewModel.showAddChecklistDialog.collectAsState()

    var activeBottomTab by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvent.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            ProfessionalBottomNavigation(
                activeTab = activeBottomTab,
                onTabSelect = { index -> activeBottomTab = index }
            )
        },
        containerColor = ProPolishBackground,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(ProPolishBackground)
                .padding(innerPadding)
        ) {
            // Header Section
            item {
                ProHeader(
                    onAddPlaceClick = { viewModel.setAddPlaceDialogVisible(true) }
                )
            }

            // Search Bar Section
            item {
                Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                    SearchBar(
                        query = searchQuery,
                        onQueryChange = viewModel::onSearchQueryChanged
                    )
                }
            }

            // Hero Destination Feature Banner
            item {
                Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)) {
                    HeroFeatureBanner(
                        onClick = {
                            val heroPlace = viewModel.initialPlaces.find { it.name.contains("อ่าวมาหยา") || it.name.contains("เกาะล้าน") }
                                ?: viewModel.initialPlaces.first()
                            viewModel.selectPlaceForDetail(heroPlace)
                        }
                    )
                }
            }

            // Service Tiles Grid
            item {
                Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)) {
                    ServiceTilesGrid(
                        onTileClick = { filterKeyword ->
                            viewModel.onSearchQueryChanged(filterKeyword)
                        }
                    )
                }
            }

            // Main Content Area based on Filter or Scroll
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // Category Filters
                    CategoryChips(
                        categories = viewModel.categories,
                        selectedCategory = selectedCategory,
                        onSelectCategory = viewModel::onCategorySelected
                    )

                    // Places Section
                    PlacesSection(
                        places = places,
                        onShowDetail = viewModel::selectPlaceForDetail,
                        onAddToTrip = viewModel::addToTrip
                    )

                    // Trip Plan Section
                    TripPlanSection(
                        tripPlan = tripPlan,
                        onRemoveFromTrip = viewModel::removeFromTrip,
                        onOpenMapForPlace = { name, location ->
                            openGoogleMap(context, name, location)
                        }
                    )

                    // Packing Checklist Section
                    ChecklistSection(
                        checklist = checklist,
                        onToggle = viewModel::toggleChecklist,
                        onDeleteCustomItem = viewModel::deleteChecklistItem,
                        onAddClick = { viewModel.setAddChecklistDialogVisible(true) }
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }

    // Modal / Bottom Sheet for Place Detail
    selectedPlace?.let { place ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { viewModel.selectPlaceForDetail(null) },
            sheetState = sheetState,
            containerColor = ProPolishSurface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            PlaceDetailSheetContent(
                place = place,
                onClose = { viewModel.selectPlaceForDetail(null) },
                onOpenMap = {
                    openGoogleMap(context, place.name, place.location)
                },
                onAddToTrip = {
                    viewModel.addToTrip(place)
                    viewModel.selectPlaceForDetail(null)
                }
            )
        }
    }

    // Dialog: Add Custom Place
    if (showAddPlaceDialog) {
        AddCustomPlaceDialog(
            categories = viewModel.categories.filter { it != "ทั้งหมด" },
            onDismiss = { viewModel.setAddPlaceDialogVisible(false) },
            onConfirm = { name, location, category, desc ->
                viewModel.addNewCustomPlace(name, location, category, desc)
                viewModel.setAddPlaceDialogVisible(false)
            }
        )
    }

    // Dialog: Add Custom Checklist Item
    if (showAddChecklistDialog) {
        AddChecklistItemDialog(
            onDismiss = { viewModel.setAddChecklistDialogVisible(false) },
            onConfirm = { title ->
                viewModel.addChecklistItem(title)
                viewModel.setAddChecklistDialogVisible(false)
            }
        )
    }
}

@Composable
fun ProHeader(
    onAddPlaceClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "สวัสดีตอนเช้า 👋",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = TextSecondary
            )
            Text(
                text = "ไปเที่ยวไหนดี?",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                letterSpacing = (-0.5).sp
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                onClick = onAddPlaceClick,
                shape = CircleShape,
                color = ProPolishPrimaryContainer,
                modifier = Modifier.testTag("add_custom_place_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "เพิ่มสถานที่",
                        tint = ProPolishOnPrimaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "เพิ่มสถานที่",
                        color = ProPolishOnPrimaryContainer,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(ProPolishPrimaryContainer)
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "โปรไฟล์",
                    tint = ProPolishPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun HeroFeatureBanner(
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = ProPolishPrimary),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clickable { onClick() }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_thailand_1786581912601),
                contentDescription = "แนะนำสถานที่",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f))
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(20.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = ProPolishPrimaryContainer,
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    Text(
                        text = "แนะนำ",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ProPolishOnPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        letterSpacing = 1.sp
                    )
                }

                Text(
                    text = "อ่าวมาหยา & หมู่เกาะพีพี, กระบี่",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Text(
                    text = "สัมผัสน้ำใสและหาดทรายขาวระดับโลก",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
fun ServiceTilesGrid(
    onTileClick: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ServiceTile(
                icon = "✈️",
                title = "ตั๋วเครื่องบิน",
                backgroundColor = TileFlightBg,
                borderColor = TileFlightBorder,
                textColor = TileFlightText,
                modifier = Modifier.weight(1f),
                onClick = { onTileClick("กรุงเทพ") }
            )

            ServiceTile(
                icon = "🏨",
                title = "ที่พัก",
                backgroundColor = TileHotelBg,
                borderColor = TileHotelBorder,
                textColor = TileHotelText,
                modifier = Modifier.weight(1f),
                onClick = { onTileClick("เชียงใหม่") }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ServiceTile(
                icon = "🍱",
                title = "ร้านอาหาร",
                backgroundColor = TileFoodBg,
                borderColor = TileFoodBorder,
                textColor = TileFoodText,
                modifier = Modifier.weight(1f),
                onClick = { onTileClick("ชลบุรี") }
            )

            ServiceTile(
                icon = "🏛️",
                title = "พิพิธภัณฑ์",
                backgroundColor = TileMuseumBg,
                borderColor = TileMuseumBorder,
                textColor = TileMuseumText,
                modifier = Modifier.weight(1f),
                onClick = { onTileClick("วัด") }
            )
        }
    }
}

@Composable
fun ServiceTile(
    icon: String,
    title: String,
    backgroundColor: Color,
    borderColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = backgroundColor,
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor),
        modifier = modifier.height(100.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text(text = icon, fontSize = 18.sp)
            }

            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        }
    }
}

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .testTag("search_input"),
        placeholder = {
            Text(
                text = "ค้นหาจุดหมายปลายทาง...",
                fontSize = 15.sp,
                color = TextSecondary
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "ค้นหา",
                tint = TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "ล้างค้นหา",
                        tint = TextSecondary
                    )
                }
            }
        },
        singleLine = true,
        shape = CircleShape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = ProPolishSurfaceContainer,
            unfocusedContainerColor = ProPolishSurfaceContainer,
            focusedBorderColor = ProPolishPrimary,
            unfocusedBorderColor = ProPolishBorder
        )
    )
}

@Composable
fun CategoryChips(
    categories: List<String>,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(categories) { category ->
            val isSelected = category == selectedCategory
            val icon = when (category) {
                "ทะเล" -> "🏖️ "
                "ภูเขา" -> "⛰️ "
                "วัด" -> "🛕 "
                "ธรรมชาติ" -> "🌳 "
                else -> "✨ "
            }

            Surface(
                onClick = { onSelectCategory(category) },
                shape = CircleShape,
                color = if (isSelected) ProPolishPrimary else ProPolishSurfaceContainer,
                border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, ProPolishBorder),
                modifier = Modifier.testTag("category_chip_${category}")
            ) {
                Text(
                    text = "$icon$category",
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) Color.White else TextPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
fun PlacesSection(
    places: List<Place>,
    onShowDetail: (Place) -> Unit,
    onAddToTrip: (Place) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ยอดนิยมตอนนี้",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = "ดูทั้งหมด (${places.size})",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = ProPolishPrimary
            )
        }

        if (places.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .background(ProPolishSurfaceContainer, RoundedCornerShape(20.dp))
                    .border(1.dp, ProPolishBorder, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "ไม่พบสถานที่ที่ค้นหา",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                places.forEach { place ->
                    PlaceCardItem(
                        place = place,
                        onShowDetail = { onShowDetail(place) },
                        onAddToTrip = { onAddToTrip(place) }
                    )
                }
            }
        }
    }
}

@Composable
fun PlaceCardItem(
    place: Place,
    onShowDetail: () -> Unit,
    onAddToTrip: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = ProPolishSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, ProPolishBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
            ) {
                if (place.drawableRes != null) {
                    Image(
                        painter = painterResource(id = place.drawableRes),
                        contentDescription = place.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (!place.imageUrl.isNull_orEmpty()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(place.imageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = place.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(ProPolishPrimaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🏞️ ${place.name}",
                            fontWeight = FontWeight.Bold,
                            color = ProPolishOnPrimaryContainer
                        )
                    }
                }

                // Type Badge
                Surface(
                    shape = CircleShape,
                    color = ProPolishOnPrimaryContainer.copy(alpha = 0.85f),
                    modifier = Modifier
                        .padding(12.dp)
                        .align(Alignment.TopEnd)
                ) {
                    Text(
                        text = place.type,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = place.name,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "ตำแหน่ง",
                        tint = ProPolishPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = place.location,
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onShowDetail,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("detail_btn_${place.id}"),
                        shape = CircleShape,
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = FavoriteBg,
                            contentColor = DeleteRedText
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFD0D0))
                    ) {
                        Text(
                            text = "🔎 รายละเอียด",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = onAddToTrip,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("add_trip_btn_${place.id}"),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = ProPolishPrimary)
                    ) {
                        Text(
                            text = "+ เพิ่มทริป",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

private fun String?.isNull_orEmpty(): Boolean {
    return this == null || this.trim().isEmpty()
}

@Composable
fun TripPlanSection(
    tripPlan: List<TripEntity>,
    onRemoveFromTrip: (Long, String) -> Unit,
    onOpenMapForPlace: (String, String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "🗓️ แผนการเดินทางของฉัน",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = ProPolishSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, ProPolishBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (tripPlan.isEmpty()) {
                    Text(
                        text = "ยังไม่มีสถานที่ในแผนการเดินทาง",
                        fontSize = 14.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    tripPlan.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(ProPolishSurfaceContainer, RoundedCornerShape(16.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onOpenMapForPlace(item.name, item.location) }
                            ) {
                                Text(
                                    text = "📍 ${item.name}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "(${item.location}) • ${item.type}",
                                    fontSize = 13.sp,
                                    color = TextSecondary
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(
                                    onClick = { onOpenMapForPlace(item.name, item.location) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Map,
                                        contentDescription = "แผนที่",
                                        tint = TealMapAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Button(
                                    onClick = { onRemoveFromTrip(item.placeId, item.name) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DeleteRedBackground,
                                        contentColor = DeleteRedText
                                    ),
                                    shape = CircleShape,
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                                        horizontal = 12.dp,
                                        vertical = 6.dp
                                    )
                                ) {
                                    Text(text = "ลบ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChecklistSection(
    checklist: List<ChecklistEntity>,
    onToggle: (ChecklistEntity) -> Unit,
    onDeleteCustomItem: (Long) -> Unit,
    onAddClick: () -> Unit
) {
    val completedCount = checklist.count { it.isChecked }
    val totalCount = checklist.size
    val progress = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "🎒 สิ่งที่ต้องเตรียม",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            TextButton(
                onClick = onAddClick,
                modifier = Modifier.testTag("add_checklist_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "เพิ่มรายการ",
                    tint = ProPolishPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "เพิ่มรายการ", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ProPolishPrimary)
            }
        }

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = ProPolishSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, ProPolishBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ความพร้อมการเดินทาง: $completedCount/$totalCount",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary
                    )
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = ProPolishPrimary
                    )
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = ProPolishPrimary,
                    trackColor = ProPolishSurfaceContainer
                )

                Spacer(modifier = Modifier.height(4.dp))

                checklist.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (item.isChecked) ProPolishSurfaceContainer else ProPolishSurface)
                            .border(1.dp, if (item.isChecked) Color.Transparent else ProPolishBorder, RoundedCornerShape(14.dp))
                            .clickable { onToggle(item) }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Checkbox(
                                checked = item.isChecked,
                                onCheckedChange = { onToggle(item) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = ProPolishPrimary,
                                    uncheckedColor = TextSecondary
                                )
                            )

                            Text(
                                text = item.title,
                                fontSize = 14.sp,
                                color = if (item.isChecked) TextSecondary else TextPrimary,
                                fontWeight = if (item.isChecked) FontWeight.Normal else FontWeight.Medium
                            )
                        }

                        if (item.isCustom) {
                            IconButton(onClick = { onDeleteCustomItem(item.id) }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "ลบรายการ",
                                    tint = DeleteRedText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlaceDetailSheetContent(
    place: Place,
    onClose: () -> Unit,
    onOpenMap: () -> Unit,
    onAddToTrip: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = place.name,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Default.Clear,
                    contentDescription = "ปิด",
                    tint = TextSecondary
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = "ตำแหน่ง",
                tint = ProPolishPrimary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "${place.location} • ประเภท: ${place.type}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = TextSecondary
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(20.dp))
        ) {
            if (place.drawableRes != null) {
                Image(
                    painter = painterResource(id = place.drawableRes),
                    contentDescription = place.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (!place.imageUrl.isNull_orEmpty()) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(place.imageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = place.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ProPolishPrimaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "🏞️ ${place.name}", fontWeight = FontWeight.Bold, color = ProPolishOnPrimaryContainer)
                }
            }
        }

        Text(
            text = place.description,
            fontSize = 15.sp,
            color = TextPrimary,
            lineHeight = 22.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onOpenMap,
                modifier = Modifier
                    .weight(1f)
                    .testTag("open_map_btn"),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = TealMapAccent)
            ) {
                Icon(
                    imageVector = Icons.Default.Map,
                    contentDescription = "แผนที่",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "🗺️ ดูแผนที่", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onAddToTrip,
                modifier = Modifier.weight(1f),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = ProPolishPrimary)
            ) {
                Text(text = "+ เพิ่มลงทริป", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun ProfessionalBottomNavigation(
    activeTab: Int,
    onTabSelect: (Int) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp),
        color = ProPolishSurfaceContainer,
        border = androidx.compose.foundation.BorderStroke(1.dp, ProPolishBorder)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavTabItem(
                label = "หน้าหลัก",
                iconVector = Icons.Default.Home,
                isSelected = activeTab == 0,
                onClick = { onTabSelect(0) }
            )
            NavTabItem(
                label = "สำรวจ",
                iconVector = Icons.Default.Explore,
                isSelected = activeTab == 1,
                onClick = { onTabSelect(1) }
            )
            NavTabItem(
                label = "ทริป",
                iconVector = Icons.Default.Work,
                isSelected = activeTab == 2,
                onClick = { onTabSelect(2) }
            )
            NavTabItem(
                label = "โปรไฟล์",
                iconVector = Icons.Default.Person,
                isSelected = activeTab == 3,
                onClick = { onTabSelect(3) }
            )
        }
    }
}

@Composable
fun NavTabItem(
    label: String,
    iconVector: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(CircleShape)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            modifier = Modifier
                .width(48.dp)
                .height(28.dp)
                .clip(CircleShape)
                .background(if (isSelected) ProPolishPrimaryContainer else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = iconVector,
                contentDescription = label,
                tint = if (isSelected) ProPolishOnPrimaryContainer else TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }

        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) ProPolishOnPrimaryContainer else TextSecondary
        )
    }
}

@Composable
fun AddCustomPlaceDialog(
    categories: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(categories.firstOrNull() ?: "ธรรมชาติ") }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "เพิ่มสถานที่ท่องเที่ยวใหม่", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("ชื่อสถานที่ (เช่น ดอยสุเทพ)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("จังหวัด / อำเภอ (เช่น เชียงใหม่)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(text = "หมวดหมู่:", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { cat ->
                        val selected = cat == category
                        Surface(
                            onClick = { category = cat },
                            shape = CircleShape,
                            color = if (selected) ProPolishPrimary else ProPolishSurfaceContainer
                        ) {
                            Text(
                                text = cat,
                                fontSize = 12.sp,
                                color = if (selected) Color.White else TextPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("รายละเอียดโดยย่อ") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, location, category, description) },
                enabled = name.isNotBlank() && location.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = ProPolishPrimary)
            ) {
                Text("บันทึก")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("ยกเลิก", color = TextSecondary)
            }
        }
    )
}

@Composable
fun AddChecklistItemDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var title by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "เพิ่มรายการจัดกระเป๋า", fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("ชื่อของที่ต้องเตรียม (เช่น กล้องถ่ายรูป)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(title) },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = ProPolishPrimary)
            ) {
                Text("เพิ่ม")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("ยกเลิก", color = TextSecondary)
            }
        }
    )
}

fun openGoogleMap(context: android.content.Context, name: String, location: String) {
    val query = Uri.encode("$name $location")
    val gmmIntentUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$query")
    val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
    mapIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        context.startActivity(mapIntent)
    } catch (e: Exception) {
        // Fallback or ignore
    }
}
