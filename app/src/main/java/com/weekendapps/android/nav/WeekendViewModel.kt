package com.weekendapps.android.nav

import androidx.lifecycle.ViewModel
import com.weekendapps.android.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class Role { PARTICIPANT, ORGANIZER }

data class UiState(
    val role: Role = Role.PARTICIPANT,
    val saved: Set<String> = setOf("e2", "e3"),
    val selectedDay: Int = 1,                       // 0=Fri 1=Sat 2=Sun
    val interests: Set<Category> = setOf(Category.FOOD, Category.CONCERTS, Category.OUTDOOR),
    val qty: Int = 2,
    val payment: PaymentMethod = PaymentMethod.FPX,
    val order: Order? = null,
    val points: Int = 630,
    val cashbackSen: Int = 2450,
    val tier: String = "Silver"
)

/**
 * One ViewModel for the whole app is fine at this size. When you split into
 * feature modules, split this the same way (DiscoveryVm / BookingVm / OrganizerVm)
 * — the state shapes are already grouped that way.
 */
class WeekendViewModel : ViewModel() {

    private val _ui = MutableStateFlow(UiState())
    val ui: StateFlow<UiState> = _ui.asStateFlow()

    val countdown: String = "starts in 2d 14h 22m"
    val dayCounts = listOf(18, 47, 31)

    fun toggleSave(id: String) = _ui.update { s ->
        s.copy(saved = if (id in s.saved) s.saved - id else s.saved + id)
    }

    fun selectDay(i: Int) = _ui.update { it.copy(selectedDay = i) }

    fun setRole(r: Role) = _ui.update { it.copy(role = r) }

    fun setQty(n: Int) = _ui.update { it.copy(qty = n.coerceIn(1, 6)) }

    fun setPayment(p: PaymentMethod) = _ui.update { it.copy(payment = p) }

    /** Builds the order the way the server would — client never computes its own total. */
    fun startOrder(event: Event) = _ui.update { s ->
        val tt = event.ticketTypes.first()
        s.copy(order = buildOrder(event, tt, s.qty))
    }

    fun confirmPayment() = _ui.update { s ->
        val pts = s.order?.pointsEarned ?: 0
        s.copy(points = s.points + pts, cashbackSen = s.cashbackSen + (s.order?.total?.value ?: 0) / 33)
    }

    fun savedEvents(): List<Event> = EventRepository.all().filter { it.id in _ui.value.saved }

    fun recommendation() = EventRepository.recommended(_ui.value.interests)

    fun eventsForSelectedDay(): List<Event> {
        val day = listOf("Fri", "Sat", "Sun")[_ui.value.selectedDay]
        val list = EventRepository.byDay(day)
        return list.ifEmpty { EventRepository.nearby() }
    }
}
