import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.CanvasBasedWindow
import androidx.compose.ui.window.ComposeViewport
import kotlinx.browser.document
import org.example.admin.App  // 패키지명 맞춰서!

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    console.log("=== MAIN.KT STARTED ===")

    // Google Fonts link 추가
    val link = document.createElement("link") as org.w3c.dom.HTMLLinkElement
    link.rel = "stylesheet"
    link.href = "https://fonts.googleapis.com/css2?family=Noto+Sans+KR:wght@400;700&display=swap"
    document.head?.appendChild(link)

    // CSS 스타일 주입
    val style = document.createElement("style") as org.w3c.dom.HTMLStyleElement
    style.textContent = """
        * {
            font-family: 'Noto Sans KR', sans-serif !important;
        }
    """.trimIndent()
    document.head?.appendChild(style)

    console.log("=== FONT LOADED ===")

    // Compose 앱 시작
    ComposeViewport(content = {
            App()
        })
}
