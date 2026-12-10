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

class MainActivity : Activity() {
    private val background = Color.rgb(9, 12, 22)
    private val panel = Color.rgb(20, 26, 42)
    private val accent = Color.rgb(91, 160, 235)
    private val muted = Color.rgb(157, 170, 193)
    private val white = Color.rgb(240, 245, 255)
    private lateinit var content: LinearLayout
    private val prefs by lazy { getSharedPreferences("nexus_studio", MODE_PRIVATE) }
    private val profiles = mutableSetOf<String>()
    private val media = mutableSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        profiles.addAll(prefs.getStringSet("profiles", emptySet()) ?: emptySet())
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

        section("01  /  VIRTUAL ENVIRONMENT", "Workspace profiles keep project setups organised. They do not create Android-level app isolation.")
        content.addView(actionButton("＋  CREATE WORKSPACE PROFILE") { createProfile() })
        content.addView(space(9))
        if (profiles.isEmpty()) {
            content.addView(label("No profiles yet. Create one for a project or app workflow.", 13, muted))
        } else {
            profiles.sorted().forEach { name ->
                val card = card()
                card.addView(label(name, 17, white, true))
                card.addView(space(8))
                val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
                row.addView(smallButton("OPEN APP") { askPackageAndLaunch(name) }, LinearLayout.LayoutParams(0, dp(42), 1f))
                row.addView(spaceWidth(8))
                row.addView(smallButton("DELETE") { deleteProfile(name) }, LinearLayout.LayoutParams(0, dp(42), 1f))
                card.addView(row)
                content.addView(card, matchWrap())
                content.addView(space(9))
            }
        }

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

    private fun createProfile() {
        val input = EditText(this).apply { hint = "e.g. WhatsApp workspace"; setTextColor(white); setHintTextColor(muted) }
        AlertDialog.Builder(this).setTitle("New workspace profile").setMessage("Choose a name for this project workspace.")
            .setView(input)
            .setNegativeButton("CANCEL", null)
            .setPositiveButton("CREATE") { _, _ ->
                val name = input.text.toString().trim()
                if (name.isNotEmpty()) { profiles.add(name); save(); render() }
                else Toast.makeText(this, "Enter a profile name", Toast.LENGTH_SHORT).show()
            }.show()
    }

    private fun deleteProfile(name: String) {
        AlertDialog.Builder(this).setTitle("Delete profile?").setMessage("Remove '$name' from Nexus?")
            .setNegativeButton("CANCEL", null)
            .setPositiveButton("DELETE") { _, _ -> profiles.remove(name); save(); render() }.show()
    }

    private fun askPackageAndLaunch(profile: String) {
        val input = EditText(this).apply {
            hint = "Package name, e.g. com.whatsapp"
            setTextColor(white); setHintTextColor(muted)
        }
        AlertDialog.Builder(this).setTitle("Launch an installed app")
            .setMessage("Workspace: $profile. Enter the installed app's package name. This opens the app; it does not sandbox it.")
            .setView(input).setNegativeButton("CANCEL", null)
            .setPositiveButton("LAUNCH") { _, _ ->
                val pkg = input.text.toString().trim()
                if (pkg.isNotEmpty()) {
                    val launch = packageManager.getLaunchIntentForPackage(pkg)
                    if (launch != null) startActivity(launch)
                    else Toast.makeText(this, "App not found or not launchable. Check the package name.", Toast.LENGTH_LONG).show()
                }
            }.show()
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

    private fun save() {
        prefs.edit().putStringSet("profiles", profiles.toSet()).putStringSet("media", media.toSet()).apply()
    }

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
