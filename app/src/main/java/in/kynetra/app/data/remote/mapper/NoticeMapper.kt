package `in`.kynetra.app.data.remote.mapper

import `in`.kynetra.app.domain.model.Notice
import `in`.kynetra.app.data.remote.dto.NoticeResponse

object NoticeMapper {
    fun toDomain(dto: NoticeResponse.NoticeItem): Notice {
        val terms = dto.terms?.filter { it.kind == "subject" }?.map { it.name }?.joinToString(", ") ?: ""
        val closes = dto.closes
        val today = java.time.LocalDate.now(java.time.ZoneId.of("Asia/Kolkata"))
        val daysLeft = closes?.let {
            try {
                java.time.temporal.ChronoUnit.DAYS.between(today, java.time.LocalDate.parse(it))
            } catch (e: Exception) {
                null
            }
        }
        val isUrgent = dto.status == "open" && daysLeft?.let { it in 0L..7L } == true

        return Notice(
            id = dto.id,
            title = dto.title,
            kind = dto.kind,
            status = dto.status,
            region = dto.region,
            closes = closes,
            description = dto.description,
            institution = dto.institution,
            subject = terms,
            qualification = dto.qualification,
            opens = dto.opens,
            reference = dto.reference,
            verified = dto.verified,
            officialUrl = dto.officialUrl,
            pdfUrl = dto.pdfUrl,
            applicationUrl = dto.applicationUrl,
            amendmentUrl = dto.amendmentUrl,
            path = dto.path,
            updatedAt = System.currentTimeMillis(),
            isUrgent = isUrgent,
            daysLeft = daysLeft
        )
    }

    fun toDomainList(response: NoticeResponse): List<Notice> {
        return response.items?.map { toDomain(it) } ?: emptyList()
    }

    fun toDomainDetail(response: NoticeResponse): Notice? {
        return response.item?.let { toDomain(it) }
    }
}
