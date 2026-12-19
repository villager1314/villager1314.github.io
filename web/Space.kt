@file:Suppress("UnsafeCastFromDynamic")

external val document: dynamic
external val window: dynamic
external val navigator: dynamic

private val root get() = document.documentElement
private fun id(key: String): dynamic = document.getElementById(key)
private fun each(selector: String, action: (dynamic) -> Unit) {
    document.querySelectorAll(selector).forEach(action)
}

private fun preference(key: String): String? = try {
    window.localStorage.getItem("space-" + key)
} catch (_: Throwable) { null }

private fun remember(key: String, value: String) {
    try { window.localStorage.setItem("space-" + key, value) } catch (_: Throwable) {}
}

private fun language(en: Boolean) {
    root.lang = if (en) "en" else "zh-CN"
    each("[data-en]") {
        if (it.dataset.zh == null) it.dataset.zh = it.textContent
        it.textContent = if (en) it.dataset.en else it.dataset.zh
    }
    each("[data-label]") {
        if (it.dataset.original == null) it.dataset.original = it.getAttribute("aria-label")
        it.setAttribute("aria-label", if (en) it.dataset.label else it.dataset.original)
    }
    id("lang").querySelector("span").textContent = if (en) "中文" else "EN"
    id("lang").setAttribute("aria-label", if (en) "切换至中文" else "Switch to English")
}

private fun theme(name: String) {
    root.dataset.theme = name
    document.querySelector("meta[name=theme-color]").content =
        if (name == "dark") "#101421" else "#f8f9ff"
}

private fun markSection() {
    var current = "#top"
    each("main section[id]") {
        if (it.getBoundingClientRect().top <= 116) current = "#" + it.id
    }
    if (window.scrollY + window.innerHeight >= root.scrollHeight - 3) {
        current = if (window.location.hash == "#about" && id("about").getBoundingClientRect().top >= 0)
            "#about" else "#skills"
    }
    each("nav a") {
        if (it.hash == current) it.setAttribute("aria-current","location")
        else it.removeAttribute("aria-current")
    }
}

private fun connection() {
    id("protocol").textContent = window.location.protocol.replace(":", "").toUpperCase()
    id("host").textContent = window.location.host
    id("online").textContent = if (navigator.onLine == true) "Online" else "Offline"
    id("status").classList.toggle("offline", navigator.onLine == false)
}

fun main() {
    val dark = window.matchMedia("(prefers-color-scheme: dark)")
    fun autoTheme() = theme(preference("theme") ?: if (dark.matches) "dark" else "light")
    autoTheme()
    if (dark.addEventListener != null) dark.addEventListener("change", { autoTheme() })
    id("theme").onclick = {
        val choice = if (root.dataset.theme == "dark") "light" else "dark"
        theme(choice)
        remember("theme", choice)
    }
    language(preference("language") == "en")
    id("lang").onclick = {
        language(root.lang != "en")
        remember("language", root.lang)
        markSection()
    }
    each("[data-filter]") { button ->
        button.onclick = {
            val category = button.dataset.filter
            each("[data-filter]") { it.setAttribute("aria-pressed", (it == button).toString()) }
            each("[data-kind]") { it.hidden = category != "all" && category != it.dataset.kind }
            markSection()
        }
    }
    for (event in arrayOf("scroll", "resize", "hashchange")) {
        window.addEventListener(event, { markSection() })
    }
    connection()
    window.addEventListener("online", { connection() })
    window.addEventListener("offline", { connection() })
    root.classList.add("ready")
    markSection()
}
