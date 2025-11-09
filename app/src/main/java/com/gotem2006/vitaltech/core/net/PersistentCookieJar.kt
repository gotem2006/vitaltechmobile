package com.gotem2006.vitaltech.core.net

import android.content.Context
import android.util.Base64
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import java.io.*
import java.util.concurrent.ConcurrentHashMap

class PersistentCookieJar(
    context: Context,
    private val prefsName: String = "cookie_store"
) : CookieJar {

    private val prefs = context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
    private val cache = ConcurrentHashMap<String, MutableList<Cookie>>()

    init {

        val all = prefs.all
        for ((host, value) in all) {
            val list = decode(value as String)
            cache[host] = list.toMutableList()
        }
    }

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        val host = url.host
        val existing = cache[host] ?: mutableListOf()

        val merged = existing.toMutableList().apply {
            cookies.forEach { c ->
                removeAll { it.name == c.name && it.domain == c.domain && it.path == c.path }
                add(c)
            }

            removeAll { it.expiresAt < System.currentTimeMillis() }
        }
        cache[host] = merged
        prefs.edit().putString(host, encode(merged)).apply()
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val host = url.host
        val now = System.currentTimeMillis()
        val list = (cache[host] ?: emptyList()).filter { it.expiresAt > now }

        if (list.size != (cache[host]?.size ?: 0)) {
            cache[host] = list.toMutableList()
            prefs.edit().putString(host, encode(list)).apply()
        }
        return list
    }

    private fun encode(list: List<Cookie>): String {
        val baos = ByteArrayOutputStream()
        ObjectOutputStream(baos).use { out ->
            out.writeInt(list.size)
            list.forEach { out.writeObject(SerializableCookie(it)) }
        }
        return Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
    }

    private fun decode(data: String): MutableList<Cookie> {
        val bytes = Base64.decode(data, Base64.NO_WRAP)
        val bais = ByteArrayInputStream(bytes)
        val res = mutableListOf<Cookie>()
        ObjectInputStream(bais).use { inp ->
            val size = inp.readInt()
            repeat(size) {
                val sc = inp.readObject() as SerializableCookie
                res.add(sc.cookie)
            }
        }
        return res
    }

    private class SerializableCookie(@Transient val cookie: Cookie) : Serializable {
        companion object { private const val serialVersionUID = 1L }
        @Throws(IOException::class)
        private fun writeObject(out: ObjectOutputStream) {
            out.writeObject(cookie.name); out.writeObject(cookie.value)
            out.writeLong(cookie.expiresAt)
            out.writeObject(cookie.domain); out.writeObject(cookie.path)
            out.writeBoolean(cookie.secure); out.writeBoolean(cookie.httpOnly)
            out.writeBoolean(cookie.hostOnly)
        }
        @Throws(IOException::class, ClassNotFoundException::class)
        private fun readObject(ins: ObjectInputStream) {
            val name = ins.readObject() as String
            val value = ins.readObject() as String
            val expires = ins.readLong()
            val domain = ins.readObject() as String
            val path = ins.readObject() as String
            val secure = ins.readBoolean()
            val httpOnly = ins.readBoolean()
            val hostOnly = ins.readBoolean()

            val b = Cookie.Builder().name(name).value(value).path(path)
            if (hostOnly) b.hostOnlyDomain(domain) else b.domain(domain)
            if (secure) b.secure(); if (httpOnly) b.httpOnly()

            b.expiresAt(expires)
            @Suppress("UNCHECKED_CAST")
            val field = PersistentCookieJar.SerializableCookie::class.java
                .getDeclaredField("cookie").apply { isAccessible = true }
            field.set(this, b.build())
        }
    }
}
