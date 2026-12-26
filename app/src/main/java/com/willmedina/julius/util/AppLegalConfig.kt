package com.willmedina.julius.util

import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * URLs e referências legais centralizadas do aplicativo Julius.
 *
 * Antes de submeter à Google Play Store, publique o arquivo `docs/privacy-policy.md`
 * (ex.: GitHub Pages, Cloudflare Pages ou Firebase Hosting) e atualize as constantes abaixo
 * caso utilize um domínio próprio.
 */
object AppLegalConfig {
    const val PRIVACY_POLICY_URL: String =
        "https://willmedina87.github.io/julius-android/privacy-policy.html"

    const val SUPPORT_EMAIL: String = "suporte@willmedina.com"

    fun openPrivacyPolicy(context: Context): Result<Unit> = runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_POLICY_URL)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
