data class Metadata(
    var name: String, 
    val createdAt: java.time.LocalDateTime = java.time.LocalDateTime.now(), 
    var lastModifiedAt: java.time.LocalDateTime = java.time.LocalDateTime.now()
) {
    fun updateModificationTime() {
        lastModifiedAt = java.time.LocalDateTime.now()
    }
}