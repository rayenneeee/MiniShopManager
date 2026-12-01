package com.example.minishopmanager

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Handler
import android.os.Looper
import android.util.LruCache
import android.view.View
import android.widget.ImageView
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.Executors

/**
 * Chargement de photos depuis Internet, sans bibliothèque externe :
 *  - téléchargement sur un pool de threads (jamais sur le thread UI),
 *  - cache mémoire LruCache pour ne pas retélécharger en scrollant,
 *  - "wiki:Titre" = photo principale de l'article Wikipédia (API REST),
 *  - en cas d'échec (pas de réseau…), l'illustration vectorielle reste affichée.
 */
object PhotoLoader {

    private const val USER_AGENT = "MiniShopManager/1.0 (projet etudiant Android)"
    private val pool = Executors.newFixedThreadPool(4)
    private val main = Handler(Looper.getMainLooper())
    private val cache = object : LruCache<String, Bitmap>(24 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap) = value.byteCount
    }
    private val urlsWiki = HashMap<String, String>()

    fun charger(iv: ImageView, source: String, placeholder: Int) {
        iv.tag = source
        cache.get(source)?.let { afficherPhoto(iv, it); return }
        afficherIllustration(iv, placeholder)
        if (source.isBlank()) return
        pool.execute {
            val bmp = try { telecharger(resoudre(source)) } catch (e: Exception) { null }
            if (bmp != null) {
                cache.put(source, bmp)
                main.post { if (iv.tag == source) afficherPhoto(iv, bmp) }
            }
        }
    }

    private fun afficherIllustration(iv: ImageView, res: Int) {
        iv.scaleType = ImageView.ScaleType.CENTER_INSIDE
        val hauteur = (iv.parent as? View)?.layoutParams?.height ?: 0
        val p = if (hauteur > 0) hauteur / 5 else (iv.resources.displayMetrics.density * 22).toInt()
        iv.setPadding(p, p, p, p)
        iv.setImageResource(res)
    }

    private fun afficherPhoto(iv: ImageView, bmp: Bitmap) {
        (iv.parent as? View)?.clipToOutline = true
        iv.scaleType = ImageView.ScaleType.CENTER_CROP
        iv.setPadding(0, 0, 0, 0)
        iv.setImageBitmap(bmp)
        iv.alpha = 0f
        iv.animate().alpha(1f).setDuration(250).start()
    }

    /** "wiki:Sousse" -> URL de la miniature de l'article fr.wikipedia.org/wiki/Sousse */
    private fun resoudre(source: String): String {
        if (!source.startsWith("wiki:")) return source
        val titre = source.removePrefix("wiki:").trim()
        synchronized(urlsWiki) { urlsWiki[titre]?.let { return it } }
        val api = "https://fr.wikipedia.org/api/rest_v1/page/summary/" +
            URLEncoder.encode(titre.replace(' ', '_'), "UTF-8").replace("+", "%20")
        val json = JSONObject(String(lire(api)))
        val url = json.getJSONObject("thumbnail").getString("source")
        synchronized(urlsWiki) { urlsWiki[titre] = url }
        return url
    }

    private fun telecharger(url: String): Bitmap? {
        val octets = lire(url)
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(octets, 0, octets.size, opts)
        var echelle = 1
        while (opts.outWidth / (echelle * 2) >= 600) echelle *= 2
        return BitmapFactory.decodeByteArray(octets, 0, octets.size,
            BitmapFactory.Options().apply { inSampleSize = echelle })
    }

    private fun lire(url: String): ByteArray {
        val c = URL(url).openConnection() as HttpURLConnection
        c.setRequestProperty("User-Agent", USER_AGENT)
        c.connectTimeout = 8000
        c.readTimeout = 12000
        c.instanceFollowRedirects = true
        try {
            if (c.responseCode !in 200..299) throw Exception("HTTP ${c.responseCode}")
            return c.inputStream.use { it.readBytes() }
        } finally {
            c.disconnect()
        }
    }
}
