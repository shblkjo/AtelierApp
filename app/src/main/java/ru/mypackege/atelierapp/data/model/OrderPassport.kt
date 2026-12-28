
package ru.mypackege.atelierapp.data.model

data class OrderPassport(
    val id: Long? = null,
    val orderId: Long? = null,
    val cutterId: Long? = null,
    val measurements: String? = null,
    val fittingDate: String? = null,
    val materials: String? = null,
    val features: String? = null,
    val stageNotes: String? = null,
    val techDrawings: Map<String, String> = emptyMap()
)
