package `in`.kynetra.app.domain.usecase

import `in*.kynetra.app.domain.model.Notice
import `in*.kynetra.app.domain.model.Result
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.*

class GetNoticesTest {
    // Placeholder for use case unit tests
    fun testGetNoticesReturnsSuccess() = runTest {
        val useCase = object : GetNotices {
            override operator fun invoke(
                kind: String, query: String?, region: String?, subject: String?, page: Int, archive: Boolean
            ) = flow {
                emit(Result.Success(listOf(Notice(
                    id = "1",
                    title = "Test Notice",
                    kind = "phd",
                    status = "open",
                    region = "All India",
                    closes = null,
                    description = "Test",
                    institution = null,
                    subject = null,
                    qualification = null,
                    opens = null,
                    reference = null,
                    verified = null,
                    officialUrl = null,
                    pdfUrl = null,
                    applicationUrl = null,
                    amendmentUrl = null,
                    path = null,
                    updatedAt = null
                ))))
            }
        }
        val result = useCase("phd", null, null, null, 1, false).first()
        assert(result is Result.Success)
        assert((result as Result.Success).data.size == 1)
    }
}
