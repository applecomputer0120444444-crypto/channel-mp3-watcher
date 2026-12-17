package jp.channelmp3.watcher

import android.app.*
import android.content.*
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.*
import android.widget.*
import android.app.DownloadManager
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.net.HttpURLConnection
import java.net.URL

data class Video(val id: String, val title: String, val url: String)

class MainActivity : ComponentActivity() {
    private val channelHandle = "@オレンジアニマルズ"
    private val feedUrl = "https://www.youtube.com/feeds/videos.xml?channel_id=CHANNEL_ID_REQUIRED"
    private lateinit var status: TextView
    private lateinit var list: LinearLayout
    private val prefs by lazy { getSharedPreferences("watcher", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); buildUi() }

    private fun buildUi() {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(32, 28, 32, 24); setBackgroundColor(Color.WHITE) }
        val title = TextView(this).apply { text = "Channel MP3 Watcher"; textSize = 26f; setTextColor(Color.rgb(35,35,35)); setPadding(0,0,0,8) }
        val channel = TextView(this).apply { text = "監視チャンネル: $channelHandle"; textSize = 15f; setTextColor(Color.DKGRAY) }
        status = TextView(this).apply { text = "準備完了。下のボタンで新着を確認します。"; setPadding(0,18,0,14) }
        val check = Button(this).apply { text = "新着を確認"; setOnClickListener { checkFeed() } }
        val hint = TextView(this).apply { text = "音声変換サーバーURLを設定すると、権利確認済み動画をMP3として保存できます。"; textSize = 12f; setTextColor(Color.GRAY); setPadding(0,12,0,12) }
        val backend = EditText(this).apply { hint = "変換バックエンドURL（任意）"; setText(prefs.getString("backend", "")); inputType = 33 }
        val save = Button(this).apply { text = "バックエンドURLを保存"; setOnClickListener { prefs.edit().putString("backend", backend.text.toString().trim()).apply(); status.text = "設定を保存しました。" } }
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(title); root.addView(channel); root.addView(status); root.addView(check); root.addView(hint); root.addView(backend); root.addView(save); root.addView(list)
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun checkFeed() {
        if (feedUrl.contains("CHANNEL_ID_REQUIRED")) { status.text = "初回設定が必要です。READMEの手順でチャンネルIDを設定してください。"; return }
        status.text = "確認中…"; list.removeAllViews()
        lifecycleScope.launch { val result = runCatching { withContext(Dispatchers.IO) { readFeed(feedUrl) } }
            .onSuccess { videos -> status.text = "${videos.size}件の動画を確認しました。"; videos.forEach { addVideo(it) } }
            .onFailure { status.text = "確認に失敗しました: ${it.message ?: "通信エラー"}" } }
    }

    private fun readFeed(url: String): List<Video> {
        val c = URL(url).openConnection() as HttpURLConnection; c.connectTimeout = 15000; c.readTimeout = 15000
        c.setRequestProperty("User-Agent", "ChannelMp3Watcher/1.0"); c.inputStream.use { input ->
            val parser = XmlPullParserFactory.newInstance().newPullParser(); parser.setInput(input, "UTF-8")
            val out = mutableListOf<Video>(); var event = parser.eventType; var inEntry = false; var id=""; var title=""; var link=""
            while (event != XmlPullParser.END_DOCUMENT) { if (event == XmlPullParser.START_TAG && parser.name == "entry") { inEntry=true; id=""; title=""; link="" }
                if (inEntry && event == XmlPullParser.START_TAG) when(parser.name) { "videoId" -> id=parser.nextText(); "title" -> title=parser.nextText(); "link" -> link=parser.getAttributeValue(null,"href") ?: "" }
                if (event == XmlPullParser.END_TAG && parser.name == "entry") { if(id.isNotBlank()) out += Video(id,title,link); inEntry=false }; event=parser.next() }
            return out
        }
    }

    private fun addVideo(video: Video) { val row = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(0,12,0,12) }
        row.addView(TextView(this).apply { text=video.title; textSize=16f }); row.addView(TextView(this).apply { text="MP3変換はバックエンド設定後に利用できます"; textSize=12f; setTextColor(Color.GRAY) })
        val open = Button(this).apply { text="YouTubeで開く"; setOnClickListener { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(video.url))) } }; row.addView(open)
        val endpoint = prefs.getString("backend", "")?.trim().orEmpty()
        if (endpoint.isNotBlank()) row.addView(Button(this).apply { text="MP3を取得"; setOnClickListener { downloadMp3(endpoint, video) } })
        list.addView(row) }

    private fun downloadMp3(endpoint: String, video: Video) {
        val url = endpoint + (if (endpoint.contains("?")) "&" else "?") + "videoId=" + Uri.encode(video.id)
        val request = DownloadManager.Request(Uri.parse(url)).setTitle(video.title).setDescription("Channel MP3 Watcher")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalPublicDir(android.os.Environment.DIRECTORY_MUSIC, "ChannelMp3/${video.id}.mp3")
            .setMimeType("audio/mpeg")
        (getSystemService(DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
        Toast.makeText(this, "MP3の取得を開始しました", Toast.LENGTH_SHORT).show()
    }
}
