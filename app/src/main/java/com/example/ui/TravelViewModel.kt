package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.local.AppDatabase
import com.example.data.model.ChecklistEntity
import com.example.data.model.Place
import com.example.data.model.TripEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TravelViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val tripDao = db.tripDao()
    private val checklistDao = db.checklistDao()

    val initialPlaces = listOf(
        Place(
            id = 1L,
            name = "ดอยอินทนนท์",
            location = "เชียงใหม่",
            type = "ภูเขา",
            drawableRes = R.drawable.img_destination_chiangmai_1786581923367,
            imageUrl = "https://images.unsplash.com/photo-1528181304800-259b08848526",
            description = "ยอดเขาที่สูงที่สุดในประเทศไทย มีธรรมชาติสมบูรณ์และอากาศเย็นสบายตลอดทั้งปี พร้อมเส้นทางศึกษาธรรมชาติกิ่วแม่ปาน"
        ),
        Place(
            id = 2L,
            name = "เกาะล้าน",
            location = "ชลบุรี",
            type = "ทะเล",
            drawableRes = R.drawable.img_destination_phuket_1786581933913,
            imageUrl = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e",
            description = "เกาะยอดนิยมใกล้กรุงเทพฯ ชายหาดน้ำใส หาดตาแหวน หาดแสม เหมาะสำหรับการพักผ่อนสัปดาห์หยุดยาว"
        ),
        Place(
            id = 3L,
            name = "วัดอรุณราชวราราม",
            location = "กรุงเทพมหานคร",
            type = "วัด",
            drawableRes = R.drawable.img_destination_bangkok_1786581944927,
            imageUrl = "https://images.unsplash.com/photo-1528181304800-259b08848526",
            description = "พระปรางค์วัดอรุณฯ ริมแม่น้ำเจ้าพระยา สถาปัตยกรรมไทยอันวิจิตรงดงามและจุดชมวิวพระอาทิตย์ตกดินสุดประทับใจ"
        ),
        Place(
            id = 4L,
            name = "เขาใหญ่",
            location = "นครราชสีมา",
            type = "ธรรมชาติ",
            drawableRes = R.drawable.img_hero_thailand_1786581912601,
            imageUrl = "https://images.unsplash.com/photo-1441974231531-c6227db76b6e",
            description = "อุทยานแห่งชาติเขาใหญ่ แหล่งมรดกโลกธรรมชาติ เดินป่า ส่องสัตว์ ชมน้ำตกเหวนรกและน้ำตกเหวสุวัต"
        ),
        Place(
            id = 5L,
            name = "อ่าวมาหยา",
            location = "กระบี่",
            type = "ทะเล",
            imageUrl = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e",
            description = "ชายหาดชื่อดังระดับโลกบนเกาะพีพีเล หาดทรายขาวละเอียดและภูเขาหินปูนโอบล้อมน้ำทะเลสีมรกต"
        ),
        Place(
            id = 6L,
            name = "ภูทับเบิก",
            location = "เพชรบูรณ์",
            type = "ภูเขา",
            imageUrl = "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b",
            description = "ยอดเขาที่สูงที่สุดในจังหวัดเพชรบูรณ์ ชมทะเลหมอกยามเช้า ไร่กะหล่ำปลีเขียวขจีสุดสายตา"
        )
    )

    private val _customPlaces = MutableStateFlow<List<Place>>(emptyList())
    private val _allPlaces = MutableStateFlow(initialPlaces)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("ทั้งหมด")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    val categories = listOf("ทั้งหมด", "ทะเล", "ภูเขา", "วัด", "ธรรมชาติ")

    val filteredPlaces: StateFlow<List<Place>> = combine(
        _allPlaces,
        _searchQuery,
        _selectedCategory
    ) { places, query, category ->
        places.filter { place ->
            val matchesQuery = query.isBlank() ||
                place.name.contains(query, ignoreCase = true) ||
                place.location.contains(query, ignoreCase = true) ||
                place.type.contains(query, ignoreCase = true)

            val matchesCategory = category == "ทั้งหมด" || place.type == category

            matchesQuery && matchesCategory
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), initialPlaces)

    val tripPlan: StateFlow<List<TripEntity>> = tripDao.getAllTripItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val checklist: StateFlow<List<ChecklistEntity>> = checklistDao.getAllChecklistItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedPlace = MutableStateFlow<Place?>(null)
    val selectedPlace: StateFlow<Place?> = _selectedPlace.asStateFlow()

    private val _snackbarEvent = MutableSharedFlow<String>()
    val snackbarEvent = _snackbarEvent.asSharedFlow()

    private val _showAddPlaceDialog = MutableStateFlow(false)
    val showAddPlaceDialog = _showAddPlaceDialog.asStateFlow()

    private val _showAddChecklistDialog = MutableStateFlow(false)
    val showAddChecklistDialog = _showAddChecklistDialog.asStateFlow()

    init {
        initDefaultChecklist()
    }

    private fun initDefaultChecklist() {
        viewModelScope.launch {
            if (checklistDao.getCount() == 0) {
                val defaultItems = listOf(
                    ChecklistEntity(title = "บัตรประชาชน", isChecked = false),
                    ChecklistEntity(title = "เงินสด / บัตรเครดิต", isChecked = false),
                    ChecklistEntity(title = "เสื้อผ้า & ชุดว่ายน้ำ", isChecked = false),
                    ChecklistEntity(title = "โทรศัพท์มือถือ & สายชาร์จ", isChecked = false),
                    ChecklistEntity(title = "Power Bank", isChecked = false),
                    ChecklistEntity(title = "ยาประจำตัว & ชุดปฐมพยาบาล", isChecked = false),
                    ChecklistEntity(title = "อุปกรณ์กันแดด & หมวก", isChecked = false)
                )
                checklistDao.insertAll(defaultItems)
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelected(category: String) {
        _selectedCategory.value = category
    }

    fun selectPlaceForDetail(place: Place?) {
        _selectedPlace.value = place
    }

    fun addToTrip(place: Place) {
        viewModelScope.launch {
            val exists = tripPlan.value.any { it.placeId == place.id }
            if (exists) {
                _snackbarEvent.emit("${place.name} อยู่ในแผนการเดินทางแล้ว")
            } else {
                tripDao.insertTripItem(
                    TripEntity(
                        placeId = place.id,
                        name = place.name,
                        location = place.location,
                        type = place.type,
                        description = place.description,
                        imageUrl = place.imageUrl
                    )
                )
                _snackbarEvent.emit("เพิ่ม ${place.name} ลงในแผนการเดินทางแล้ว")
            }
        }
    }

    fun removeFromTrip(placeId: Long, name: String) {
        viewModelScope.launch {
            tripDao.deleteTripItem(placeId)
            _snackbarEvent.emit("ลบ $name ออกจากแผนการเดินทางแล้ว")
        }
    }

    fun toggleChecklist(item: ChecklistEntity) {
        viewModelScope.launch {
            checklistDao.updateChecklistItem(item.copy(isChecked = !item.isChecked))
        }
    }

    fun addChecklistItem(title: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            checklistDao.insertChecklistItem(ChecklistEntity(title = title.trim(), isChecked = false, isCustom = true))
            _snackbarEvent.emit("เพิ่มรายการ: $title แล้ว")
        }
    }

    fun deleteChecklistItem(id: Long) {
        viewModelScope.launch {
            checklistDao.deleteChecklistItem(id)
        }
    }

    fun addNewCustomPlace(name: String, location: String, type: String, description: String) {
        if (name.isBlank() || location.isBlank()) return
        val newPlace = Place(
            id = System.currentTimeMillis(),
            name = name.trim(),
            location = location.trim(),
            type = if (type.isBlank()) "ธรรมชาติ" else type.trim(),
            description = if (description.isBlank()) "สถานที่ท่องเที่ยวอันสวยงามในประเทศไทย" else description.trim(),
            isCustom = true
        )
        _allPlaces.value = _allPlaces.value + newPlace
        viewModelScope.launch {
            _snackbarEvent.emit("เพิ่มสถานที่ใหม่: $name สำเร็จ")
        }
    }

    fun setAddPlaceDialogVisible(visible: Boolean) {
        _showAddPlaceDialog.value = visible
    }

    fun setAddChecklistDialogVisible(visible: Boolean) {
        _showAddChecklistDialog.value = visible
    }
}
