package `in`.kynetra.app.security

import android.content.Context
import android.security.NetworkSecurityPolicy
import okhttp3.CertificatePinner
import okhttp3.OkHttpClient
import java.security.cert.Certificate
import java.security.cert.X509Certificate
import javax.net.ssl.SSLPeerUnverifiedException

object CertificatePinning {

    // SHA-256 hash of the public key for kynetra.in
    // These should be updated when the SSL certificate is renewed
    private const val KYNETRA_PIN = "sha256/AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA="

    fun createPinnedOkHttpClient(client: OkHttpClient): OkHttpClient {
        return client.newBuilder()
            .certificatePinner(CertificatePinner.Builder()
                .add("kynetra.in", KYNETRA_PIN)
                .build())
            .build()
    }

    fun isCleartextTrafficPermitted(context: Context): Boolean {
        return NetworkSecurityPolicy.getInstance().isCleartextTrafficPermitted()
    }

    fun validateUrl(url: String): Boolean {
        if (url.isBlank()) return false
        return try {
            val uri = android.net.Uri.parse(url)
            uri.scheme in listOf("https", "http") &&
                uri.host.isNotEmpty() &&
                uri.userInfo == null
        } catch (e: Exception) {
            false
        }
    }

    fun getCertificateSha256Pins(certificates: List<Certificate>): List<String> {
        return certificates.map { cert ->
            val x509 = cert as X509Certificate
            val publicKey = x509.publicKey.encoded
            val digest = java.security.MessageDigest.getInstance("SHA-256")
            val hash = digest.digest(publicKey)
            "sha256/${hash.joinToString("") { "%02x".format(it) }}"
        }
    }
}
