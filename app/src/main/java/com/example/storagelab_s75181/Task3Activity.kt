package com.example.storagelab_s75181

import android.Manifest
import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab_s75181.databinding.ActivityTask3Binding

class Task3Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask3Binding

    private var selectedImageUri: Uri? = null
    private var copiedImageName = ""
    private var copiedImageSize = 0L

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    // PHOTO PICKER
    // Change ImageOnly to VideoOnly or ImageAndVideo for Modify A.
    private val pickImage = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            b.ivPreview.setImageURI(uri)
            show("Picked: $uri")
        } else {
            show("No image picked")
        }
    }

    // CREATE TEXT DOCUMENT (Modify B: change to application/json)
    private val createDoc = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        uri?.let {
            contentResolver.openOutputStream(it)?.use { os ->
                os.write(
                    "Receipt #001\nTotal: RM25.00\n".toByteArray()
                )
            }
            show("Saved: $it")
        }
    }

    // OPEN DOCUMENT
    private val openDoc = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            val text = contentResolver.openInputStream(it)
                ?.bufferedReader()?.use { reader ->
                    reader.readText()
                }
            show(text ?: "Could not be read")
        }
    }

    // EXPORT SUMMARY THROUGH SAF
    private val exportSummary = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        uri?.let {
            val summary = """
                Image Name: $copiedImageName
                Image Size: $copiedImageSize bytes
            """.trimIndent()

            try {
                contentResolver.openOutputStream(it)?.use { output ->
                    output.write(summary.toByteArray())
                }
                show("Summary exported: $it")
            } catch (e: Exception) {
                show("Export failed: ${e.message}")
            }
        }
    }

    // REQUEST IMAGE PERMISSION
    private val askPerm = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        show("READ_MEDIA_IMAGES granted = $granted")
        listImages()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask3Binding.inflate(layoutInflater)
        setContentView(b.root)

        // RUN: PICK PHOTO
        b.btnPick.setOnClickListener {
            pickImage.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageOnly
                )
            )
        }

        // RUN: SAVE DOCUMENT
        b.btnSaveDoc.setOnClickListener {
            createDoc.launch("receipt.txt")
        }

        // RUN: OPEN DOCUMENT
        b.btnOpenDoc.setOnClickListener {
            openDoc.launch(arrayOf("text/plain"))
        }

        // RUN: SAVE TO GALLERY
        b.btnSaveMedia.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                saveBitmapToPictures()
            } else {
                show("Requires Android 10 or higher")
            }
        }

        // INVESTIGATE: LIST IMAGES
        b.btnQueryMedia.setOnClickListener {
            listImages()
        }

        // INVESTIGATE: REQUEST PERMISSION
        b.btnPermission.setOnClickListener {
            if (Build.VERSION.SDK_INT >= 33) {
                askPerm.launch(Manifest.permission.READ_MEDIA_IMAGES)
            } else {
                show("Requires Android 13 or higher")
            }
        }

        // MAKE: COPY PHOTO TO GALLERY
        b.btnCopyGallery.setOnClickListener {
            copyPhotoToGallery()
        }

        // MAKE: EXPORT SUMMARY
        b.btnExportSummary.setOnClickListener {
            if (copiedImageName.isBlank()) {
                show("Copy a photo first")
            } else {
                exportSummary.launch("image_summary.txt")
            }
        }
    }

    // MEDIASTORE: SAVE GENERATED CYAN IMAGE
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun saveBitmapToPictures() {

        val bmp = Bitmap.createBitmap(
            400, 400, Bitmap.Config.ARGB_8888
        )

        Canvas(bmp).drawColor(Color.CYAN)

        val values = ContentValues().apply {
            put(
                MediaStore.Images.Media.DISPLAY_NAME,
                "task3_${System.currentTimeMillis()}.png"
            )
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(
                MediaStore.Images.Media.RELATIVE_PATH,
                Environment.DIRECTORY_PICTURES + "/StorageLab"
            )
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }

        var uri: Uri? = null

        try {
            uri = contentResolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                values
            ) ?: throw Exception("Failed to create MediaStore entry")

            val output = contentResolver.openOutputStream(uri)
                ?: throw Exception("Cannot open output stream")

            output.use {
                if (!bmp.compress(Bitmap.CompressFormat.PNG, 100, it)) {
                    throw Exception("Image compression failed")
                }
            }

            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            contentResolver.update(uri, values, null, null)

            show("Saved: $uri")

        } catch (e: Exception) {
            uri?.let { contentResolver.delete(it, null, null) }
            show("Save failed: ${e.message}")
        } finally {
            bmp.recycle()
        }
    }

    // INVESTIGATE: LIST IMAGES
    private fun listImages() {

        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME
        )

        contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projection,
            null,
            null,
            "${MediaStore.Images.Media.DATE_ADDED} DESC"
        )?.use { cursor ->

            show("Visible images: ${cursor.count}")

            val nameIndex = cursor.getColumnIndexOrThrow(
                MediaStore.Images.Media.DISPLAY_NAME
            )

            var n = 0

            while (cursor.moveToNext() && n < 5) {
                show(" - ${cursor.getString(nameIndex)}")
                n++
            }

        } ?: show("Could not query images")
    }

    // MAKE: COPY SELECTED PHOTO TO GALLERY
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun copyPhotoToGallery() {

        val sourceUri = selectedImageUri

        if (sourceUri == null) {
            show("Please pick a photo first")
            return
        }

        val name = b.etImageName.text.toString().trim()

        if (name.isBlank()) {
            show("Please enter an image name")
            return
        }

        if (name.contains("/") || name.contains("\\") ||
            (!name.endsWith(".png", true) &&
                    !name.endsWith(".jpg", true) &&
                    !name.endsWith(".jpeg", true))) {
            show("Enter a valid .png, .jpg or .jpeg filename")
            return
        }

        val mimeType = if (name.endsWith(".png", true)) {
            "image/png"
        } else {
            "image/jpeg"
        }

        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, name)
            put(MediaStore.Images.Media.MIME_TYPE, mimeType)
            put(
                MediaStore.Images.Media.RELATIVE_PATH,
                Environment.DIRECTORY_PICTURES + "/StorageLab"
            )
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }

        var destinationUri: Uri? = null

        try {
            destinationUri = contentResolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                values
            ) ?: throw Exception("Could not create gallery image")

            val input = contentResolver.openInputStream(sourceUri)
                ?: throw Exception("Cannot read selected image")

            val output = contentResolver.openOutputStream(destinationUri)
                ?: throw Exception("Cannot write gallery image")

            input.use { source ->
                output.use { destination ->
                    source.copyTo(destination)
                }
            }

            // Get actual copied file size
            copiedImageSize = contentResolver
                .openFileDescriptor(destinationUri, "r")
                ?.use { it.statSize }
                ?: 0L

            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)

            contentResolver.update(
                destinationUri, values, null, null
            )

            copiedImageName = name

            show("Photo copied successfully!")
            show("Name: $copiedImageName")
            show("Size: $copiedImageSize bytes")

        } catch (e: Exception) {
            destinationUri?.let {
                contentResolver.delete(it, null, null)
            }
            show("Copy failed: ${e.message}")
        }
    }
}
