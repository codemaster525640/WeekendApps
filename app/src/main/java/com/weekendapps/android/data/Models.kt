package com.weekendapps.android.data

/**
 * Money is stored in SEN (integer). Never a Double, never a Float.
 * RM119.00 == 11900. This is the single most common bug in ticketing apps.
 */
@JvmInline
value class Sen(val value: Int) {
    fun format(): String = if (value == 0) "Free" else "RM%.2f".format(value / 100.0)
    fun formatShort(): String = if (value == 0) "Free" else "RM${value / 100}"
    operator fun plus(o: Sen) = Sen(value + o.value)
    operator fun minus(o: Sen) = Sen(value - o.value)
    operator fun times(n: Int) = Sen(value * n)
}

enum class Category(val label: String, val emoji: String, val photo: String) {
    FOOD("Food & Bazaar", "🍢", "food"),
    CONCERTS("Concerts", "🎤", "music"),
    SPORTS("Sports", "⚽", "sport"),
    FESTIVALS("Festivals", "🎉", "food"),
    WORKSHOPS("Workshops", "🧵", "craft"),
    FAMILY("Family", "👨‍👩‍👧", "family"),
    SHOPPING("Shopping", "🛍️", "shop"),
    COMMUNITY("Community", "🤝", "tech"),
    TECHNOLOGY("Technology", "💻", "tech"),
    NETWORKING("Networking", "💼", "tech"),
    EDUCATION("Education", "📚", "craft"),
    FITNESS("Fitness", "🏋️", "sport"),
    OUTDOOR("Outdoor", "⛰️", "outdoor")
}

data class TicketType(
    val id: String,
    val name: String,
    val price: Sen,
    val quantity: Int,
    val sold: Int
) {
    val remaining: Int get() = quantity - sold
}

data class Event(
    val id: String,
    val title: String,
    val category: Category,
    val organizer: String,
    val organizerVerified: Boolean = true,
    val venue: String,
    val lat: Double,
    val lng: Double,
    val distanceKm: Double,
    val day: String,          // "Sat"
    val timeLabel: String,    // "8:30 PM"
    val dateLabel: String,    // "12 July 2026"
    val description: String,
    val ticketTypes: List<TicketType>,
    val rating: Double,
    val reviewCount: Int,
    val familyFriendly: Boolean = false,
    val sponsored: Boolean = false
) {
    val minPrice: Sen get() = ticketTypes.minOfOrNull { it.price.value }?.let { Sen(it) } ?: Sen(0)
    val isFree: Boolean get() = minPrice.value == 0
    val remaining: Int get() = ticketTypes.sumOf { it.remaining }
    val sellingFast: Boolean get() = remaining in 1..40
    val photo: String get() = category.photo
}

data class Order(
    val eventId: String,
    val ticketTypeId: String,
    val qty: Int,
    val subtotal: Sen,
    val discount: Sen,      // the 10% in-app organizer discount
    val fee: Sen,
    val total: Sen,
    val pointsEarned: Int,
    val code: String = "WA-8F2K-91QX"
)

/** Builds an order server-side-style: discount and fee are computed, never trusted from the client. */
fun buildOrder(event: Event, tt: TicketType, qty: Int): Order {
    val subtotal = tt.price * qty
    val discount = Sen((subtotal.value * 0.10).toInt())   // in-app organizer discount
    val fee = if (subtotal.value == 0) Sen(0) else Sen(200)
    val total = subtotal - discount + fee
    return Order(
        eventId = event.id, ticketTypeId = tt.id, qty = qty,
        subtotal = subtotal, discount = discount, fee = fee, total = total,
        pointsEarned = total.value / 100
    )
}

enum class PaymentMethod(val label: String, val sub: String, val emoji: String) {
    FPX("FPX Online Banking", "Maybank2u, CIMB Clicks, +14 more", "🏦"),
    DUITNOW("DuitNow QR", "Scan with any Malaysian bank app", "⚡"),
    CARD("Credit / Debit card", "Visa, Mastercard", "💳"),
    GPAY("Google Pay", "Pay with your saved card", "🅖")
}

data class AppNotification(val emoji: String, val title: String, val body: String, val time: String, val unread: Boolean)

/**
 * In-memory repository. Swap the body of [nearby]/[byId] for Retrofit calls
 * against /v1/events/nearby — nothing in the UI layer changes.
 */
object EventRepository {

    private val events = listOf(
        Event("e1", "Pasar Malam Taman Connaught", Category.FOOD,
            "Persatuan Peniaga Connaught", true, "Cheras, Kuala Lumpur", 3.0810, 101.7370, 2.4,
            "Sat", "5:00 PM", "12 July 2026",
            "The longest night market in Malaysia — 700 stalls down one street. Come hungry, park early, bring cash.",
            listOf(TicketType("t1", "Free entry", Sen(0), 9999, 0)),
            4.8, 1204, familyFriendly = true),

        Event("e2", "Rentak Ruang: Indie Night", Category.CONCERTS,
            "Ruang Live", true, "REXKL, Jalan Sultan, KL", 3.1428, 101.6975, 5.1,
            "Sat", "8:30 PM", "12 July 2026",
            "A night of homegrown indie in the belly of an old cinema. Four acts, one stage, no barricades. Doors 8:30 PM, first set 9:00 PM sharp. Halal food trucks in the courtyard until midnight. Ages 16+.",
            listOf(
                TicketType("t2", "Early Bird", Sen(6500), 450, 412),
                TicketType("t3", "Door Sales", Sen(8500), 100, 0)
            ),
            4.9, 342),

        Event("e3", "Batik Canting Workshop", Category.WORKSHOPS,
            "Kraf Warisan", true, "Central Market, KL", 3.1458, 101.6958, 6.8,
            "Sun", "10:00 AM", "13 July 2026",
            "Three hours with a tjanting tool and hot wax. You leave with a finished piece and a new respect for the people who do this all day.",
            listOf(TicketType("t4", "Workshop seat", Sen(12000), 28, 22)),
            4.7, 189, familyFriendly = true),

        Event("e4", "Bukit Tabur Sunrise Hike", Category.OUTDOOR,
            "Jom Hike MY", true, "Melawati, Selangor", 3.2210, 101.7620, 11.2,
            "Sun", "6:00 AM", "13 July 2026",
            "Quartz ridge, 5:30 AM meet, headlamps required. Moderate scrambling — not for first-timers. Guide included.",
            listOf(TicketType("t5", "Guided hike", Sen(4500), 100, 88)),
            4.6, 521),

        Event("e5", "Sunway Splash Family Day", Category.FAMILY,
            "Sunway Malls", true, "Sunway Lagoon, Petaling Jaya", 3.0685, 101.6069, 14.0,
            "Sat", "10:00 AM", "12 July 2026",
            "Whole-park access, kids under 6 free, lockers included. Bring your own towel.",
            listOf(TicketType("t6", "Day pass", Sen(8900), 2000, 640)),
            4.5, 2310, familyFriendly = true, sponsored = true),

        Event("e6", "KL Car-Free Morning Ride", Category.SPORTS,
            "DBKL", true, "Dataran Merdeka, KL", 3.1478, 101.6935, 7.3,
            "Sun", "7:00 AM", "13 July 2026",
            "7 km of closed roads through the old city. Any bike, any pace. Free water stations at Masjid Jamek.",
            listOf(TicketType("t7", "Free entry", Sen(0), 9999, 0)),
            4.4, 876, familyFriendly = true),

        Event("e7", "Bangsar Sunday Makers Market", Category.SHOPPING,
            "Bangsar Village", true, "Bangsar, Kuala Lumpur", 3.1300, 101.6700, 4.2,
            "Sun", "11:00 AM", "13 July 2026",
            "Forty independent makers — ceramics, zines, sambal, secondhand denim. Cash and DuitNow accepted.",
            listOf(TicketType("t8", "Free entry", Sen(0), 9999, 0)),
            4.6, 433),

        Event("e8", "Nasi Lemak Masterclass", Category.FOOD,
            "Dapur Mak Cik", true, "Publika, Solaris Dutamas", 3.1720, 101.6650, 3.9,
            "Sat", "2:00 PM", "12 July 2026",
            "Sambal from scratch, coconut rice done properly, and the argument about whether cucumber belongs. Small class, everything included.",
            listOf(TicketType("t9", "Class seat", Sen(15000), 20, 18)),
            4.9, 97)
    )

    fun all(): List<Event> = events
    fun byId(id: String): Event = events.firstOrNull { it.id == id } ?: events[1]
    fun nearby(maxKm: Double = 15.0): List<Event> = events.filter { it.distanceKm <= maxKm }.sortedBy { it.distanceKm }
    fun byDay(day: String): List<Event> = events.filter { it.day == day }
    fun free(): List<Event> = events.filter { it.isFree }
    fun trending(): List<Event> = events.sortedByDescending { it.reviewCount }
    fun byCategory(c: Category): List<Event> = events.filter { it.category == c }

    /**
     * Stage-1 recommender: weighted rules. Ships with a human-readable reason,
     * because an unexplained recommendation feels like an ad.
     */
    fun recommended(interests: Set<Category>): Pair<List<Event>, String> {
        val scored = events.map { e ->
            var s = 0.0
            if (e.category in interests) s += 0.35
            s += 0.25 * (1.0 - (e.distanceKm / 20.0).coerceIn(0.0, 1.0))   // distance decay
            s += 0.20 * (e.reviewCount / 2500.0).coerceAtMost(1.0)          // popularity
            s += 0.10 * (e.rating / 5.0)                                    // social proof
            if (e.isFree) s += 0.10                                         // price fit
            e to s
        }.sortedByDescending { it.second }.map { it.first }

        val top = interests.firstOrNull()?.label ?: "food"
        return scored.take(4) to "Because you booked $top events before, here are new ones near Cheras."
    }

    val notifications = listOf(
        AppNotification("🔥", "Only 2 seats left", "Nasi Lemak Masterclass — you saved this one.", "12m", true),
        AppNotification("✅", "Payment confirmed", "2 × Early Bird for Rentak Ruang. Ticket ready.", "2h", true),
        AppNotification("📍", "3 new events near Cheras", "Pasar malam, a night ride, and a makers market.", "5h", false),
        AppNotification("💸", "Price dropped to RM45", "Bukit Tabur Sunrise Hike — was RM60.", "1d", false),
        AppNotification("🏆", "You reached Silver", "Cashback is now 3% on every booking.", "2d", false),
        AppNotification("⭐", "How was Bangsar Makers Market?", "Leave a review, earn 50 points.", "3d", false)
    )
}
