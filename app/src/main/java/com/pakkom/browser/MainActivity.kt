package com.pakkom.browser

import android.app.*
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.graphics.Color
import android.content.res.Configuration
import android.view.*
import android.view.inputmethod.EditorInfo
import android.widget.*
import org.mozilla.geckoview.*
import org.json.JSONArray
import java.net.URLEncoder

class MainActivity : Activity() {
 companion object { private var engine: GeckoRuntime? = null }
 data class Tab(val session: GeckoSession, var url: String = "", var title: String = "Tab baru")
 private val tabs = mutableListOf<Tab>(); private var active = 0
 private val prefs by lazy { getSharedPreferences("browser", MODE_PRIVATE) }
 private val burgundy = Color.rgb(120,18,56)
 private lateinit var root: LinearLayout; private lateinit var bar: LinearLayout; private lateinit var body: LinearLayout; private lateinit var address: EditText; private lateinit var view: GeckoView
 private var dark = false; private var desktop = false; private var attached = false
 private val fg get() = if(dark) Color.WHITE else Color.rgb(35,30,34)
 private val bg get() = if(dark) Color.rgb(29,25,30) else Color.rgb(250,247,249)
 private fun dp(n:Int) = (n*resources.displayMetrics.density).toInt()
 override fun onCreate(b:Bundle?) { super.onCreate(b); engine = engine ?: GeckoRuntime.create(applicationContext); dark=prefs.getBoolean("dark",false); val saved=read("tabs"); if(saved.isEmpty()) addTab() else saved.take(20).forEach { addTab(it) }; active=prefs.getInt("active",0).coerceIn(0,tabs.lastIndex); build() }
 private fun read(key:String):List<String> { val a=JSONArray(prefs.getString(key,"[]") ?: "[]"); return (0 until a.length()).map{a.getString(it)} }
 private fun write(key:String, values:List<String>) { prefs.edit().putString(key,JSONArray(values).toString()).apply() }
 private fun save(){ write("tabs",tabs.map{it.url}); prefs.edit().putInt("active",active).apply() }
 private fun addTab(url:String="") { val s=GeckoSession(); val t=Tab(s,url); tabs.add(t); s.navigationDelegate=object:GeckoSession.NavigationDelegate { override fun onLocationChange(session:GeckoSession,url:String?,perms:MutableList<GeckoSession.PermissionDelegate.ContentPermission>,hasUserGesture:Boolean){ if(url!=null){ t.url=url; if(tabs.getOrNull(active)==t && ::address.isInitialized) address.setText(url); save() } } }; s.contentDelegate=object:GeckoSession.ContentDelegate { override fun onTitleChange(session:GeckoSession,title:String?){ t.title=title ?: "Tab" } }; s.open(engine!!); if(url.isNotBlank()) s.loadUri(url) }
 private fun button(label:String, action:()->Unit):Button = Button(this).apply { text=label; isAllCaps=false; setTextColor(fg); setOnClickListener{action()} }
 private fun row()=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL}
 private fun col()=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setBackgroundColor(bg)}
 private fun text(s:String,size:Float=16f)=TextView(this).apply{text=s;textSize=size;setTextColor(fg);setPadding(dp(12),dp(8),dp(12),dp(8))}
 private fun detach(){if(attached){view.releaseSession();attached=false}}
 private fun build(){detach();root=col();setContentView(root);window.statusBarColor=burgundy;window.navigationBarColor=burgundy
 bar=row().apply{setBackgroundColor(burgundy)};root.addView(bar);refreshTabs()
 val nav=row();root.addView(nav);nav.addView(button("‹"){tabs[active].session.goBack()});nav.addView(button("›"){tabs[active].session.goForward()});nav.addView(button("↻"){tabs[active].session.reload()});address=EditText(this).apply{setSingleLine(true);hint="Cari atau masuk URL";setTextColor(fg);setHintTextColor(Color.GRAY);textSize=14f;imeOptions=EditorInfo.IME_ACTION_GO;setOnEditorActionListener{_,_,_->navigate(text.toString());true}};nav.addView(address,LinearLayout.LayoutParams(0,dp(48),1f));nav.addView(button("⋮"){menu()})
 body=col();root.addView(body,LinearLayout.LayoutParams(-1,0,1f));view=GeckoView(this)
 val bottom=row();root.addView(bottom);listOf("Beranda","Tab","Workspace","Tools","Setelan").forEachIndexed{i,s->bottom.addView(button(s){when(i){0->home();1->tabPicker();2->workspace();3->tools();else->menu()}},LinearLayout.LayoutParams(0,dp(52),1f))};showTab() }
 private fun refreshTabs(){bar.removeAllViews();val scroll=HorizontalScrollView(this);val strip=row();scroll.addView(strip);bar.addView(scroll,LinearLayout.LayoutParams(0,dp(48),1f));tabs.forEachIndexed{i,t->strip.addView(button(if(i==active) "● ${t.title.take(16)}" else t.title.take(16)){active=i;showTab()}.apply{setTextColor(Color.WHITE);setBackgroundColor(if(i==active) Color.rgb(155,48,83) else burgundy)})};bar.addView(button("+"){addTab();active=tabs.lastIndex;showTab()}.apply{setTextColor(Color.WHITE);setBackgroundColor(burgundy)})}
 private fun showTab(){detach();body.removeAllViews();refreshTabs();address.setText(tabs[active].url);if(tabs[active].url.isBlank()) home() else {body.addView(view,LinearLayout.LayoutParams(-1,-1));view.setSession(tabs[active].session);attached=true};save()}
 private fun navigate(raw:String){val s=raw.trim();if(s.isEmpty())return;val url=when{ s.startsWith("https://")->s; s.startsWith("http://")->"https://"+s.removePrefix("http://"); !s.contains(' ')&&s.contains('.')&&!s.contains(":")->"https://$s";else->"https://www.google.com/search?q="+URLEncoder.encode(s,"UTF-8")};tabs[active].url=url;showTab();tabs[active].session.loadUri(url);(getSystemService(INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager).hideSoftInputFromWindow(address.windowToken,0);address.clearFocus()}
 private fun home(){detach();body.removeAllViews();val scroll=ScrollView(this);val c=col();c.setPadding(dp(12),dp(16),dp(12),dp(16));scroll.addView(c);body.addView(scroll);val logo=ImageView(this).apply{setImageResource(com.pakkom.browser.R.drawable.logo)};c.addView(logo,LinearLayout.LayoutParams(dp(76),dp(76)).apply{gravity=Gravity.CENTER});c.addView(text("PakKom Browser",27f).apply{gravity=Gravity.CENTER;setTypeface(null,1)});val search=EditText(this).apply{hint="Cari di web, atau ketik alamat";setTextColor(fg);setSingleLine(true);imeOptions=EditorInfo.IME_ACTION_GO;setOnEditorActionListener{_,_,_->navigate(text.toString());true}};c.addView(search);val links=listOf("Google" to "google.com","YouTube" to "youtube.com","Drive" to "drive.google.com","GitHub" to "github.com")+read("shortcuts").map{it.substringBefore('|') to it.substringAfter('|')};links.chunked(4).forEach{group->val r=row();c.addView(r);group.forEach{(n,u)->r.addView(button(n){navigate(u)},LinearLayout.LayoutParams(0,dp(65),1f))}};c.addView(button("+ Tambah pintasan"){prompt("Nama | alamat website"){write("shortcuts",read("shortcuts")+it);home()}});c.addView(text("Workspace saya",19f));c.addView(button("Buka atau simpan workspace"){workspace()});c.addView(text("Bookmark",19f));read("bookmarks").take(6).forEach{u->c.addView(button(u){navigate(u)})} }
 private fun prompt(title:String,done:(String)->Unit){val e=EditText(this);AlertDialog.Builder(this).setTitle(title).setView(e).setPositiveButton("Simpan"){_,_->if(e.text.isNotBlank())done(e.text.toString())}.setNegativeButton("Batal",null).show()}
 private fun tabPicker(){AlertDialog.Builder(this).setTitle("Tab (${tabs.size})").setItems(tabs.map{it.title+" — "+it.url.take(40)}.toTypedArray()){_,i->active=i;showTab()}.setPositiveButton("Tab baru"){_,_->addTab();active=tabs.lastIndex;showTab()}.setNeutralButton("Tutup tab aktif"){_,_->detach();tabs.removeAt(active).session.close();if(tabs.isEmpty())addTab();active=active.coerceAtMost(tabs.lastIndex);showTab()}.show()}
 private fun workspace(){val names=read("workspaces");AlertDialog.Builder(this).setTitle("Workspace").setItems(names.toTypedArray()){_,i->read("ws:"+names[i]).filter{it.isNotBlank()}.take(20).forEach{addTab(it)};active=tabs.lastIndex;showTab()}.setPositiveButton("Simpan tab saat ini"){_,_->prompt("Nama workspace"){n->write("workspaces",(names+n).distinct());write("ws:$n",tabs.map{it.url})}}.show()}
 private fun tools(){AlertDialog.Builder(this).setTitle("Tools").setItems(arrayOf("Lihat alamat halaman","Bagikan halaman","Buka GitHub")){_,i->when(i){0->AlertDialog.Builder(this).setMessage(tabs[active].url).setPositiveButton("OK",null).show();1->startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,tabs[active].url),"Bagikan"));2->navigate("github.com")}}.show()}
 private fun menu(){val options=arrayOf("Tambah bookmark","Bookmark","Mode desktop","Tema terang / gelap","Periksa pembaruan","Atur repository update");AlertDialog.Builder(this).setTitle("Setelan").setItems(options){_,i->when(i){0->{val u=tabs[active].url;if(u.isNotBlank())write("bookmarks",(read("bookmarks")+u).distinct())};1->AlertDialog.Builder(this).setItems(read("bookmarks").toTypedArray()){_,j->navigate(read("bookmarks")[j])}.show();2->{desktop=!desktop;tabs[active].session.settings.userAgentMode=if(desktop) GeckoSessionSettings.USER_AGENT_MODE_DESKTOP else GeckoSessionSettings.USER_AGENT_MODE_MOBILE;tabs[active].session.reload()};3->{dark=!dark;prefs.edit().putBoolean("dark",dark).apply();build()};4->{val repo=prefs.getString("repo","")!!;if(repo.matches(Regex("[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+")))navigate("https://github.com/$repo/releases/latest") else prompt("Repository: pemilik/nama"){prefs.edit().putString("repo",it.trim()).apply()}};5->prompt("Repository: pemilik/nama"){prefs.edit().putString("repo",it.trim()).apply()}}}.show()}
 override fun onConfigurationChanged(c:Configuration){super.onConfigurationChanged(c);build()}
 override fun onPause(){save();super.onPause()}
 override fun onDestroy(){detach();tabs.forEach{it.session.close()};super.onDestroy()}
}
