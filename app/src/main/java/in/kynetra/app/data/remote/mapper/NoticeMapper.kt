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

    fun toEntity(notice: Notice): `in`.kynetra.app.data.local.database.entity.NoticeEntity {
        return `in`.kynetra.app.data.local.database.entity.NoticeEntity(
            id = notice.id,
            title = notice.title,
            kind = notice.kind,
            status = notice.status,
            region = notice.region,
            closes = notice.closes,
            description = notice.description,
            institution = notice.institution,
            subject = notice.subject,
            qualification = notice.qualification,
            opens = notice.opens,
            reference = notice.reference,
            verified = notice.verified,
            officialUrl = notice.officialUrl,
            pdfUrl = notice.pdfUrl,
            applicationUrl = notice.applicationUrl,
            amendmentUrl = notice.amendmentUrl,
            path = notice.path,
            updatedAt = notice.updatedAt,
            isUrgent = notice.isUrgent,
            daysLeft = notice.daysLeft
        )
    }

    fun toDomain(entity: `in`.kynetra.app.data.local.database.entity.NoticeEntity): Notice {
        return Notice(
            id = entity.id,
            title = entity.title,
            kind = entity.kind,
            status = entity.status,
            region = entity.region,
            closes = entity.closes,
            description = entity.description,
            institution = entity.institution,
            subject = entity.subject,
            qualification = entity.qualification,
            opens = entity.opens,
            reference = entity.reference,
            verified = entity.verified,
            officialUrl = entity.officialUrl,
            pdfUrl = entity.pdfUrl,
            applicationUrl = entity.applicationUrl,
            amendmentUrl = entity.amendmentUrl,
            path = entity.path,
            updatedAt = entity.updatedAt,
            isUrgent = entity.isUrgent,
            daysLeft = entity.daysLeft
        )
    }
}
