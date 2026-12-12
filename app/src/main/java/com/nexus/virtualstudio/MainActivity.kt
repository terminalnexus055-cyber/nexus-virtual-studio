package com.nexus.virtualstudio

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val bg=Color.rgb(9,12,22); private val blue=Color.rgb(91,160,235)
    private val white=Color.rgb(240,245,255); private val muted=Color.rgb(157,170,193)
    private lateinit var root:LinearLayout
    private var disk:File?=null; private var process:Process?=null
    private val worker=Executors.newSingleThreadExecutor()
    private val log=StringBuilder()
    private fun qemu()=File(applicationInfo.nativeLibraryDir,"libqemu-system-aarch64.so")

    override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState)
        window.statusBarColor=bg;window.navigationBarColor=bg
        root=LinearLayout(this).apply{orientation=1;setPadding(24,28,24,28);setBackgroundColor(bg)}
        setContentView(ScrollView(this).apply{addView(root)})
        disk=savedInstanceState?.getString("disk")?.let{File(it)}
        draw()
    }
    override fun onSaveInstanceState(out:Bundle){disk?.let{out.putString("disk",it.absolutePath)};super.onSaveInstanceState(out)}

    private fun draw(){
        root.removeAllViews()
        root.addView(label("NEXUS  /  VIRTUAL STUDIO",12,blue,true));root.addView(gap(12))
        root.addView(label("Linux Virtual Machine",28,white,true));root.addView(gap(6))
        root.addView(label("Native Android ARM64 VM manager",14,muted));root.addView(gap(22))
        root.addView(label("01  /  VIRTUAL MACHINE",12,blue,true));root.addView(gap(8))
        root.addView(label("QEMU engine: ${if(qemu().canExecute()) "detected" else "not bundled in this build"}",14,muted))
        root.addView(label("Guest disk: ${disk?.name ?: "not selected"}",13,muted));root.addView(gap(10))
        root.addView(button("IMPORT LINUX DISK IMAGE"){pickDisk()});root.addView(gap(8))
        root.addView(button("START LINUX VM"){startVm()});root.addView(gap(8))
        root.addView(button("STOP VM"){stopVm()});root.addView(gap(20))
        root.addView(label("02  /  DESKTOP DISPLAY",12,blue,true));root.addView(gap(8))
        root.addView(label("VNC target: 127.0.0.1:5901. The VNC server must stay bound to localhost.",13,muted))
        root.addView(gap(8));root.addView(button("OPEN VNC VIEWER"){openVnc()});root.addView(gap(20))
        root.addView(label("03  /  DEVICE PROFILE",12,blue,true));root.addView(gap(8))
        root.addView(label("Target: ARM64 Android 12. Conservative starting allocation: 2 vCPUs and 768 MB guest RAM. KVM is never assumed; acceleration must be verified at runtime.",13,muted))
        root.addView(gap(20));root.addView(label("04  /  ENGINE LOG",12,blue,true));root.addView(gap(8))
        root.addView(label(if(log.isEmpty()) "No engine output yet." else log.toString(),12,muted))
        root.addView(gap(18));root.addView(label("STATUS: Control-centre scaffold. Linux boot and virtual-camera support are not yet verified. This build will report the missing QEMU binary rather than pretending the VM works.",11,Color.rgb(201,168,76),true))
    }

    private fun pickDisk(){
        val i=Intent(Intent.ACTION_OPEN_DOCUMENT).apply{addCategory(Intent.CATEGORY_OPENABLE);type="*/*";addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)}
        startActivityForResult(i,71)
    }
    @Deprecated("Document picker compatibility")
    override fun onActivityResult(request:Int,result:Int,data:Intent?){super.onActivityResult(request,result,data)
        if(request!=71||result!=RESULT_OK)return
        val uri=data?.data?:return
        worker.execute{try{
            val target=File(filesDir,"guest-disk.img")
            contentResolver.openInputStream(uri).use{input->requireNotNull(input);FileOutputStream(target).use{output->input.copyTo(output)}}
            runOnUiThread{disk=target;log.append("Imported guest disk: ${target.name} (${target.length()} bytes)\n");draw()}
        }catch(e:Exception){runOnUiThread{toast("Import failed: ${e.message}")}}}
    }
    private fun startVm(){
        val bin=qemu();val image=disk
        if(!bin.canExecute()){log.append("QEMU launch blocked: native ARM64 QEMU executable is absent from this APK.\n");draw();toast("QEMU engine is not bundled yet.");return}
        if(image==null||!image.exists()){toast("Import a guest disk first.");return}
        if(process?.isAlive==true){toast("VM is already running.");return}
        worker.execute{try{
            val args=listOf(bin.absolutePath,"-machine","virt","-cpu","max","-smp","2","-m","768","-drive","file=${image.absolutePath},format=raw,if=virtio","-display","none","-serial","stdio","-vnc","127.0.0.1:1")
            val p=ProcessBuilder(args).directory(filesDir).redirectErrorStream(true).start();process=p
            p.inputStream.bufferedReader().useLines{lines->lines.forEach{line->synchronized(log){log.append(line).append('\n');if(log.length>10000)log.delete(0,log.length-8000)}}}
            process=null;runOnUiThread{log.append("QEMU exited.\n");draw()}
        }catch(e:Exception){runOnUiThread{log.append("QEMU error: ${e.message}\n");draw()}}}
        log.append("QEMU start requested (2 vCPUs, 768 MB RAM, VNC localhost:5901).\n");draw()
    }
    private fun stopVm(){val p=process;if(p==null){toast("No running VM process.");return};p.destroy();process=null;log.append("Stop requested.\n");draw()}
    private fun openVnc(){
        try{startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("vnc://127.0.0.1:5901")))}
        catch(_:Exception){AlertDialog.Builder(this).setTitle("Connect AVNC").setMessage("In AVNC create a connection to host 127.0.0.1, port 5901. Start the VM first.").setPositiveButton("OK",null).show()}
    }
    private fun label(s:String,size:Int,color:Int,bold:Boolean=false)=TextView(this).apply{text=s;textSize=size.toFloat();setTextColor(color);if(bold)setTypeface(typeface,android.graphics.Typeface.BOLD);setPadding(0,3,0,3)}
    private fun button(s:String,action:()->Unit)=Button(this).apply{text=s;setTextColor(white);setBackgroundColor(Color.rgb(38,76,122));setOnClickListener{action()}}
    private fun gap(h:Int)=View(this).apply{layoutParams=LinearLayout.LayoutParams(1,(h*resources.displayMetrics.density).toInt())}
    private fun toast(s:String)=Toast.makeText(this,s,Toast.LENGTH_LONG).show()
}