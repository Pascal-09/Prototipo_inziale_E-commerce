package com.progetto.ecommerce.Activities

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.util.SparseArray
import android.view.SurfaceHolder
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.util.isNotEmpty
import com.google.android.gms.vision.CameraSource
import com.google.android.gms.vision.Detector
import com.google.android.gms.vision.barcode.Barcode
import com.google.android.gms.vision.barcode.BarcodeDetector
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.progetto.ecommerce.Retrofit
import com.progetto.ecommerce.databinding.ActivityScanQrBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ScanQR : AppCompatActivity() {

    //private val ordine : Ordine? = intent.getParcelableExtra("ordine_selezionato")

    private lateinit var binding: ActivityScanQrBinding

    private lateinit var cameraSource : CameraSource
    private lateinit var detector: BarcodeDetector

    private val cameraPermission = Manifest.permission.CAMERA

    private val TAG = "test"
    private val requestPermission = registerForActivityResult(ActivityResultContracts.RequestPermission())
    {
        isGranted : Boolean ->
        if(isGranted)
        {
            Log.i(TAG, "Il permesso è stato concesso.")
            setupControls()
        }
        else Log.i(TAG, "Il permesso è stato negato.")

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScanQrBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupPermissions()
    }

    private fun setupPermissions() {


        val permission = ContextCompat.checkSelfPermission(this, cameraPermission)

        if(permission == PackageManager.PERMISSION_GRANTED){
            Log.i(TAG, "fico")
            setupControls()
        }
        else if(shouldShowRequestPermissionRationale(cameraPermission)){
            Log.i(TAG, "non poi così fico")
            val builder = AlertDialog.Builder(this)
            builder.setMessage("La cosa serve per questo. Non fare lo scemo.")
            builder.setTitle("Permesso richiesto")

            builder.setPositiveButton("Ok")
            {
                dialog, id ->
                Log.i(TAG, "ok")
                requestPermission.launch(cameraPermission)
            }
            builder.setNegativeButton("No sono cringe")
            {
                dialog, id ->
                Log.i(TAG, "Cringe")
                //dai la versione scrausa

            }

            val dialog = builder.create()
            dialog.show()
        }
        else if(permission == PackageManager.PERMISSION_DENIED)
        {
            Log.i(TAG, "non è fico")
            requestPermission.launch(cameraPermission)

            /*
            val intent = Intent(this, DettagliOrdini::class.java)
            intent.putExtra("ordine_selezionato", ordine)
            startActivity(intent)
             */
        }
    }

    private fun setupControls()
    {
        detector = BarcodeDetector.Builder(this).build()
        cameraSource = CameraSource.Builder(this, detector).setAutoFocusEnabled(true).build()
        binding.svScanner.holder.addCallback(surfaceCallback)
        detector.setProcessor(processor)
    }

    private val surfaceCallback = object : SurfaceHolder.Callback
    {
        override fun surfaceCreated(holder: SurfaceHolder) {
            try {
                if (ActivityCompat.checkSelfPermission(this@ScanQR, cameraPermission) == PackageManager.PERMISSION_GRANTED) {
                    cameraSource.start(holder)
                }
            } catch (e: Exception) {
                Log.e("Error", e.toString())
            }
        }

        override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {

        }

        override fun surfaceDestroyed(holder: SurfaceHolder) {
            cameraSource.stop()
        }
    }

    private val processor = object : Detector.Processor<Barcode>
    {
        override fun release() {

        }

        override fun receiveDetections(detections: Detector.Detections<Barcode>) {
            if(detections.detectedItems.isNotEmpty())
            {
                val qrCodes : SparseArray<Barcode> = detections.detectedItems
                val code = qrCodes.valueAt(0)
                Log.i(TAG, code.displayValue)

                binding.tvScanner.text = code.displayValue

                val list = code.displayValue.split("-")

                if(list.size > 1)
                    Log.i(TAG, "QR code format OK!")
                else Log.e(TAG, "ERROR IN QR CODE FORMAT")
                //updateShipping(code.displayValue)

            } else
            {
                //non fare nulla
            }
        }

    }

    private fun updateShipping(qrResult: String) {
        val stringList = qrResult.split("-")
        if (stringList.size == 2) {

            val gson = Gson()
            val string = "{\"idOrdine\": ${stringList[0]}, \n \"idAcquirente\": ${stringList[1]}}"
            val json = gson.fromJson(string, JsonObject::class.java)

            Retrofit(this@ScanQR).retrofit.update_shipping_status(json).enqueue(
                object : Callback<JsonObject>
                {
                    override fun onResponse(call: Call<JsonObject>?, response: Response<JsonObject>?
                    ) {
                        if (response!!.isSuccessful)
                        {
                            val array = arrayOf("ok", "warning", "connError", "error")

                            for (a in array)
                            {
                                val msg = response.body().get(a)
                                if (msg != null)
                                    Log.i(a, msg.toString())
                                if(a == "error" || a == "connError" || msg.toString() == "0 rows affected")
                                    Toast.makeText(this@ScanQR, "Errore nell'aggiornamento dell'ordine!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    override fun onFailure(call: Call<JsonObject>?, t: Throwable?) {
                        Toast.makeText(this@ScanQR, "Errore di connessione!", Toast.LENGTH_SHORT).show()
                    }

                }
            )
        }
        else
            Toast.makeText(this@ScanQR, "Codice QR non valido!", Toast.LENGTH_SHORT).show()
    }
}