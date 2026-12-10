package com.nexus.virtualstudio

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

data class Workspace(val id:String,var name:String,var notes:String="",val apps:MutableSet<String> = mutableSetOf())
class MainActivity : Activity() {
    private val background = Color.rgb(9, 12, 22)
    private val panel = Color.rgb(20, 26, 42)
    private val accent = Color.rgb(91, 160, 235)
    private val muted = Color.rgb(157, 170, 193)
    private val white = Color.rgb(240, 245, 255)
    private lateinit var content: LinearLayout
    private val prefs by lazy { getSharedPreferences("nexus_studio", MODE_PRIVATE) }
    private val workspaces = mutableListOf<Workspace>()
    private val media = mutableSetOf<String>()
    private var activeWorkspaceId = ""
    private val workspace: Workspace? get() = workspaces.firstOrNull { it.id == activeWorkspaceId }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadWorkspaces()
        media.addAll(prefs.getStringSet("media", emptySet()) ?: emptySet())
        window.statusBarColor = background
        window.navigationBarColor = background
        window.decorView.systemUiVisibility = 0

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(26), dp(22), dp(30))
            setBackgroundColor(this@MainActivity.background)
        }
        val scroll = ScrollView(this).apply {
            setBackgroundColor(this@MainActivity.background)
            isFillViewport = true
            addView(content)
        }
        setContentView(scroll)
        render()
    }

    private fun render() {
        content.removeAllViews()
        content.addView(label("NEXUS  /  STUDIO", 12, accent, true))
        content.addView(space(12))
        content.addView(label("Build your workspace.", 28, white, true))
        content.addView(space(7))
        content.addView(label("Organise app workspaces and manage media sources from one place.", 14, muted))
        content.addView(space(22))

        renderWorkspaceSection()

        content.addView(space(17))
        section("02  /  MEDIA ENGINE", "Import images and videos from your phone. Access is granted only to files you select.")
        val mediaButtons = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        mediaButtons.addView(smallButton("＋  ADD IMAGES") { pickMedia("image/*", 101) }, LinearLayout.LayoutParams(0, dp(44), 1f))
        mediaButtons.addView(spaceWidth(8))
        mediaButtons.addView(smallButton("＋  ADD VIDEOS") { pickMedia("video/*", 102) }, LinearLayout.LayoutParams(0, dp(44), 1f))
        content.addView(mediaButtons)
        content.addView(space(10))
        if (media.isEmpty()) {
            content.addView(label("Your media library is empty. Add images or videos to begin.", 13, muted))
        } else {
            media.sorted().forEach { value ->
                val uri = Uri.parse(value)
                val card = card()
                card.addView(label(uri.lastPathSegment?.substringAfterLast('/') ?: "Media item", 14, white, true))
                card.addView(space(7))
                val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
                row.addView(smallButton("PREVIEW") { preview(uri) }, LinearLayout.LayoutParams(0, dp(40), 1f))
                row.addView(spaceWidth(8))
                row.addView(smallButton("REMOVE") { media.remove(value); save(); render() }, LinearLayout.LayoutParams(0, dp(40), 1f))
                card.addView(row)
                content.addView(card, matchWrap())
                content.addView(space(8))
            }
        }
        content.addView(space(18))
        content.addView(label("NEXT MODULES", 11, muted, true))
        content.addView(space(7))
        content.addView(label("Camera routing and live production are separate milestones. This version does not replace the camera in other apps or isolate apps from Android.", 12, muted))
        content.addView(space(18))
        content.addView(label("NEXUS VIRTUAL STUDIO  •  v0.2.0", 10, muted, true))
    }

    private fun section(title: String, description: String) {
        content.addView(label(title, 12, accent, true))
        content.addView(space(7))
        content.addView(label(description, 13, muted))
        content.addView(space(12))
    }

    private fun renderWorkspaceSection() {
        section("01  /  VIRTUAL ENVIRONMENT", "Project workspaces with their own pinned apps and notes. Android continues to manage each app's own data and permissions.")
        val bar=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
        bar.addView(actionButton("＋ NEW WORKSPACE"){createWorkspace()},LinearLayout.LayoutParams(0,dp(44),1f))
        bar.addView(spaceWidth(8))
        bar.addView(smallButton("SWITCH"){switchWorkspace()},LinearLayout.LayoutParams(dp(90),dp(44)))
        content.addView(bar); content.addView(space(10))
        val current=workspace ?: return
        val box=card()
        box.addView(label("ACTIVE WORKSPACE",10,accent,true)); box.addView(space(4))
        box.addView(label(current.name,22,white,true)); box.addView(space(5))
        box.addView(label("${current.apps.size} pinned apps • Private workspace notes",12,muted))
        box.addView(space(10))
        box.addView(smallButton("＋ PIN INSTALLED APP"){pinApp(current)},matchWrap()); box.addView(space(8))
        if(current.apps.isEmpty())box.addView(label("No apps pinned yet.",12,muted))
        current.apps.toList().sortedBy{appName(it)}.forEach{pkg->
            val row=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL}
            row.addView(label(appName(pkg),14,white,true),LinearLayout.LayoutParams(0,dp(42),1f))
            row.addView(smallButton("OPEN"){openApp(pkg)},LinearLayout.LayoutParams(dp(72),dp(40)))
            row.addView(spaceWidth(5))
            row.addView(smallButton("×"){current.apps.remove(pkg);persistWorkspaces();render()},LinearLayout.LayoutParams(dp(44),dp(40)))
            box.addView(row)
        }
        box.addView(space(12)); box.addView(label("WORKSPACE NOTES",11,accent,true)); box.addView(space(5))
        val notes=EditText(this).apply{setText(current.notes);hint="Project instructions and reminders";setTextColor(white);setHintTextColor(muted);minLines=3;gravity=Gravity.TOP;setPadding(dp(10),dp(9),dp(10),dp(9));setBackgroundColor(Color.rgb(12,18,30))}
        box.addView(notes,matchWrap()); box.addView(space(7))
        box.addView(smallButton("SAVE NOTES"){current.notes=notes.text.toString();persistWorkspaces();Toast.makeText(this,"Notes saved",Toast.LENGTH_SHORT).show()},matchWrap())
        box.addView(space(10))
        val manage=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
        manage.addView(smallButton("RENAME"){renameWorkspace(current)},LinearLayout.LayoutParams(0,dp(40),1f))
        manage.addView(spaceWidth(8))
        manage.addView(smallButton("DELETE"){removeWorkspace(current)},LinearLayout.LayoutParams(0,dp(40),1f))
        box.addView(manage); content.addView(box,matchWrap())
        workspaces.filter{it.id!=current.id}.forEach{w->content.addView(space(6));content.addView(smallButton("SWITCH TO  •  ${w.name}"){activeWorkspaceId=w.id;persistWorkspaces();render()},matchWrap())}
    }

    private fun createWorkspace(){
        val field=EditText(this).apply{hint="Workspace name";setTextColor(white);setHintTextColor(muted)}
        AlertDialog.Builder(this).setTitle("New workspace").setView(field).setNegativeButton("CANCEL",null)
            .setPositiveButton("CREATE"){_,_->
                val n=field.text.toString().trim()
                if(n.isBlank()||workspaces.any{it.name.equals(n,true)}){Toast.makeText(this,"Enter a unique name",Toast.LENGTH_SHORT).show();return@setPositiveButton}
                val w=Workspace(java.util.UUID.randomUUID().toString(),n);workspaces.add(w);activeWorkspaceId=w.id;persistWorkspaces();render()
            }.show()
    }
    private fun switchWorkspace(){
        if(workspaces.isEmpty()){createWorkspace();return}
        AlertDialog.Builder(this).setTitle("Switch workspace").setItems(workspaces.map{it.name}.toTypedArray()){_,i->activeWorkspaceId=workspaces[i].id;persistWorkspaces();render()}.show()
    }
    private fun renameWorkspace(w:Workspace){
        val field=EditText(this).apply{setText(w.name);setTextColor(white)}
        AlertDialog.Builder(this).setTitle("Rename workspace").setView(field).setNegativeButton("CANCEL",null)
            .setPositiveButton("SAVE"){_,_->val n=field.text.toString().trim();if(n.isNotBlank()&&workspaces.none{it.id!=w.id&&it.name.equals(n,true)}){w.name=n;persistWorkspaces();render()}else Toast.makeText(this,"Name unavailable",Toast.LENGTH_SHORT).show()}.show()
    }
    private fun removeWorkspace(w:Workspace){
        AlertDialog.Builder(this).setTitle("Delete ${w.name}?").setMessage("Only its Nexus shortcuts and notes are removed. Installed apps and their data remain untouched.")
            .setNegativeButton("CANCEL",null).setPositiveButton("DELETE"){_,_->workspaces.remove(w);if(activeWorkspaceId==w.id)activeWorkspaceId=workspaces.firstOrNull()?.id?: "";persistWorkspaces();render()}.show()
    }
    private fun pinApp(w:Workspace){
        val q=Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps=packageManager.queryIntentActivities(q,0).filter{it.activityInfo.packageName!=packageName&&it.activityInfo.packageName !in w.apps}.distinctBy{it.activityInfo.packageName}.sortedBy{it.loadLabel(packageManager).toString().lowercase()}
        if(apps.isEmpty()){Toast.makeText(this,"No additional apps available",Toast.LENGTH_SHORT).show();return}
        AlertDialog.Builder(this).setTitle("Pin app to ${w.name}").setItems(apps.map{it.loadLabel(packageManager).toString()}.toTypedArray()){_,i->w.apps.add(apps[i].activityInfo.packageName);persistWorkspaces();render()}.show()
    }
    private fun appName(pkg:String):String=try{packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg,0)).toString()}catch(_:Exception){pkg}
    private fun openApp(pkg:String){val i=packageManager.getLaunchIntentForPackage(pkg);if(i!=null)try{startActivity(i)}catch(_:Exception){Toast.makeText(this,"Unable to open app",Toast.LENGTH_SHORT).show()}else Toast.makeText(this,"App not installed",Toast.LENGTH_SHORT).show()}
    private fun loadWorkspaces(){
        workspaces.clear()
        try{
            val a=org.json.JSONArray(prefs.getString("workspace_data","[]"))
            for(i in 0 until a.length()){val o=a.getJSONObject(i);val set=mutableSetOf<String>();val ar=o.optJSONArray("apps")?:org.json.JSONArray();for(j in 0 until ar.length())set.add(ar.getString(j));workspaces.add(Workspace(o.getString("id"),o.getString("name"),o.optString("notes",""),set))}
        }catch(_:Exception){}
        activeWorkspaceId=prefs.getString("active_workspace","")?:""
        if(workspaces.isEmpty()){val w=Workspace(java.util.UUID.randomUUID().toString(),"Personal");workspaces.add(w);activeWorkspaceId=w.id;persistWorkspaces()}
        if(workspaces.none{it.id==activeWorkspaceId})activeWorkspaceId=workspaces.first().id
    }
    private fun persistWorkspaces(){
        val a=org.json.JSONArray()
        workspaces.forEach{w->val o=org.json.JSONObject().put("id",w.id).put("name",w.name).put("notes",w.notes);val ar=org.json.JSONArray();w.apps.forEach{ar.put(it)};o.put("apps",ar);a.put(o)}
        prefs.edit().putString("workspace_data",a.toString()).putString("active_workspace",activeWorkspaceId).apply()
    }

    private fun pickMedia(type: String, request: Int) {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            this.type = type
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        try { startActivityForResult(intent, request) }
        catch (_: Exception) { Toast.makeText(this, "No compatible file picker found", Toast.LENGTH_SHORT).show() }
    }

    @Deprecated("Uses Android document picker result for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK || data == null) return
        val picked = mutableListOf<Uri>()
        data.clipData?.let { clip -> for (i in 0 until clip.itemCount) picked.add(clip.getItemAt(i).uri) }
        data.data?.let { if (picked.isEmpty()) picked.add(it) }
        picked.forEach { uri ->
            try { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {}
            media.add(uri.toString())
        }
        save()
        render()
        Toast.makeText(this, "${picked.size} media item(s) added", Toast.LENGTH_SHORT).show()
    }

    private fun preview(uri: Uri) {
        val mime = contentResolver.getType(uri) ?: "*/*"
        val intent = Intent(Intent.ACTION_VIEW).setDataAndType(uri, mime)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        try { startActivity(intent) }
        catch (_: Exception) { Toast.makeText(this, "No app available to preview this file", Toast.LENGTH_SHORT).show() }
    }

    private fun save() { prefs.edit().putStringSet("media", media.toSet()).apply() }

    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(15), dp(14), dp(15), dp(14))
        setBackgroundColor(panel)
    }

    private fun actionButton(text: String, action: () -> Unit) = Button(this).apply {
        this.text = text; setTextColor(white); setBackgroundColor(Color.rgb(38, 76, 122))
        setOnClickListener { action() }
    }

    private fun smallButton(text: String, action: () -> Unit) = Button(this).apply {
        this.text = text; textSize = 11f; setTextColor(white); setBackgroundColor(Color.rgb(38, 55, 82))
        setOnClickListener { action() }
    }

    private fun label(text: String, size: Int, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            this.text = text; textSize = size.toFloat(); setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.START; setLineSpacing(dp(2).toFloat(), 1f)
        }

    private fun space(height: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(height)) }
    private fun spaceWidth(width: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(dp(width), 1) }
    private fun matchWrap() = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
