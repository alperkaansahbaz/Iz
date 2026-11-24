package com.bil403.iz.data.remote

import okhttp3.Dns
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.dnsoverhttps.DnsOverHttps
import java.net.InetAddress
import java.net.UnknownHostException

/**
 * Şifreli DNS (DNS-over-HTTPS).
 *
 * Sorun: bazı internet sağlayıcıları TMDB için yapılan düz DNS sorgusuna 127.0.0.1 cevabı veriyor.
 * Çözüm: "bu alan adının IP'si ne?" sorusu HTTPS içinde Cloudflare'e sorulur.
 * Cloudflare'e ulaşılamazsa (ör. okul ağı engelliyorsa) cihazın kendi DNS'ine düşülür.
 */
class SecureDns(bootstrapClient: OkHttpClient) : Dns {

    private val encrypted: Dns = DnsOverHttps.Builder()
        .client(bootstrapClient)
        .url("https://cloudflare-dns.com/dns-query".toHttpUrl())
        // Cloudflare'in kendi adresini de DNS'e sormamak için IP'lerini baştan veriyoruz.
        .bootstrapDnsHosts(
            InetAddress.getByAddress(byteArrayOf(1, 1, 1, 1)),
            InetAddress.getByAddress(byteArrayOf(1, 0, 0, 1)),
        )
        .includeIPv6(false)
        .build()

    override fun lookup(hostname: String): List<InetAddress> =
        try {
            encrypted.lookup(hostname)
        } catch (_: UnknownHostException) {
            Dns.SYSTEM.lookup(hostname)
        }
}
