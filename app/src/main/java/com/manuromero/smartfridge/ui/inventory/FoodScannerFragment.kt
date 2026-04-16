package com.manuromero.smartfridge.ui.inventory

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.manuromero.smartfridge.R
import com.manuromero.smartfridge.databinding.FragmentFoodScannerBinding
import com.manuromero.smartfridge.domain.model.Alimento
import com.manuromero.smartfridge.ui.auth.AuthViewModel
import java.io.File
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * Fragment del escáner de alimentos con IA.
 * Utiliza CameraX integrado para tomar fotos con un botón "Atrás" explícito,
 * o permite elegir una foto de la galería.
 */
class FoodScannerFragment : Fragment() {

    private var _binding: FragmentFoodScannerBinding? = null
    private val binding get() = _binding!!

    private val scannerViewModel: FoodScannerViewModel by viewModels()
    private val inventoryViewModel: InventoryViewModel by activityViewModels()
    private val authViewModel: AuthViewModel by activityViewModels()

    private lateinit var adapter: DetectedFoodAdapter
    private var currentBitmap: Bitmap? = null

    // -- CameraX --
    private var imageCapture: ImageCapture? = null
    private lateinit var cameraExecutor: ExecutorService

    // ---- Contracts de resultado ----

    /** Abre la galería, recibe la URI seleccionada */
    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                val bitmap = loadBitmapFromUri(it)
                bitmap?.let { bmp -> showImagePreview(bmp) }
            }
        }

    /** Solicita permiso de cámara */
    private val requestCameraPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                startCamera()
            } else {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.scanner_camera_denied),
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    // ---- Lifecycle ----

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFoodScannerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        cameraExecutor = Executors.newSingleThreadExecutor()
        
        setupAdapter()
        setupButtons()
        observeViewModel()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        cameraExecutor.shutdown()
        _binding = null
    }

    // ---- Setup ----

    private fun setupAdapter() {
        adapter = DetectedFoodAdapter()
        binding.detectedFoodList.layoutManager = LinearLayoutManager(requireContext())
        binding.detectedFoodList.adapter = adapter
    }

    private fun setupButtons() {
        // Main menu buttons
        binding.backButton.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.cameraButton.setOnClickListener {
            checkCameraPermissionAndStart()
        }

        binding.galleryButton.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        binding.analyzeButton.setOnClickListener {
            currentBitmap?.let { bitmap ->
                scannerViewModel.analyzeImage(bitmap)
            }
        }

        binding.addSelectedButton.setOnClickListener {
            addSelectedFoods()
        }

        // CameraX buttons
        binding.closeCameraButton.setOnClickListener {
            stopCamera()
        }

        binding.captureButton.setOnClickListener {
            takePhoto()
        }
    }

    // ---- CameraX Handling ----

    private fun checkCameraPermissionAndStart() {
        if (ContextCompat.checkSelfPermission(
                requireContext(), Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED) {
            startCamera()
        } else {
            requestCameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun startCamera() {
        // Show camera layout, hide menu
        binding.menuLayout.visibility = View.GONE
        binding.cameraLayout.visibility = View.VISIBLE

        val cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext())

        cameraProviderFuture.addListener({
            val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder()
                .build()
                .also {
                    it.setSurfaceProvider(binding.viewFinder.surfaceProvider)
                }

            imageCapture = ImageCapture.Builder().build()

            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    viewLifecycleOwner, cameraSelector, preview, imageCapture
                )
            } catch (exc: Exception) {
                Log.e("CameraX", "Use case binding failed", exc)
                Toast.makeText(requireContext(), "Error al abrir la cámara", Toast.LENGTH_SHORT).show()
                stopCamera()
            }
        }, ContextCompat.getMainExecutor(requireContext()))
    }

    private fun takePhoto() {
        val imageCapture = imageCapture ?: return

        val photoFile = File(
            requireContext().cacheDir,
            "scanner_photo_${System.currentTimeMillis()}.jpg"
        )

        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        binding.captureButton.isEnabled = false

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(requireContext()),
            object : ImageCapture.OnImageSavedCallback {
                override fun onError(exc: ImageCaptureException) {
                    Log.e("CameraX", "Photo capture failed: ${exc.message}", exc)
                    binding.captureButton.isEnabled = true
                    Toast.makeText(requireContext(), "Error al capturar", Toast.LENGTH_SHORT).show()
                }

                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    binding.captureButton.isEnabled = true
                    val savedUri = Uri.fromFile(photoFile)
                    stopCamera() // Hide camera, show menu again
                    
                    val bitmap = loadBitmapFromUri(savedUri)
                    bitmap?.let { showImagePreview(it) }
                }
            }
        )
    }

    private fun stopCamera() {
        // Unbind CameraX
        val cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext())
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            cameraProvider.unbindAll()
        }, ContextCompat.getMainExecutor(requireContext()))

        // Hide camera, show menu
        binding.cameraLayout.visibility = View.GONE
        binding.menuLayout.visibility = View.VISIBLE
    }

    // ---- Image handling ----

    private fun loadBitmapFromUri(uri: Uri): Bitmap? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(requireContext().contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    decoder.isMutableRequired = true
                }
            } else {
                @Suppress("DEPRECATION")
                MediaStore.Images.Media.getBitmap(requireContext().contentResolver, uri)
            }
        } catch (e: Exception) {
            Toast.makeText(requireContext(), R.string.error_generic, Toast.LENGTH_SHORT).show()
            null
        }
    }

    private fun showImagePreview(bitmap: Bitmap) {
        currentBitmap = bitmap
        binding.imagePreviewCard.visibility = View.VISIBLE
        binding.imagePreview.setImageBitmap(bitmap)
        binding.analyzeButton.visibility = View.VISIBLE

        // Limpiar resultados anteriores
        scannerViewModel.clearResults()
        hideResults()
    }

    // ---- ViewModel observation ----

    private fun observeViewModel() {
        scannerViewModel.isAnalyzing.observe(viewLifecycleOwner) { isAnalyzing ->
            binding.loadingState.visibility = if (isAnalyzing) View.VISIBLE else View.GONE
            binding.analyzeButton.isEnabled = !isAnalyzing
            binding.cameraButton.isEnabled = !isAnalyzing
            binding.galleryButton.isEnabled = !isAnalyzing
        }

        scannerViewModel.detectedFoods.observe(viewLifecycleOwner) { foods ->
            if (foods.isNotEmpty()) {
                showResults(foods.size)
                adapter.submitList(foods)
            }
        }

        scannerViewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            if (errorMsg != null) {
                binding.errorText.visibility = View.VISIBLE
                binding.errorText.text = errorMsg
            } else {
                binding.errorText.visibility = View.GONE
            }
        }
    }

    // ---- UI state helpers ----

    private fun showResults(count: Int) {
        binding.resultsHeader.visibility = View.VISIBLE
        binding.resultsHeader.text = getString(R.string.scanner_results_count, count)
        binding.detectedFoodList.visibility = View.VISIBLE
        binding.addSelectedButton.visibility = View.VISIBLE
    }

    private fun hideResults() {
        binding.resultsHeader.visibility = View.GONE
        binding.detectedFoodList.visibility = View.GONE
        binding.addSelectedButton.visibility = View.GONE
        binding.errorText.visibility = View.GONE
    }

    // ---- Add selected foods ----

    private fun addSelectedFoods() {
        val userId = authViewModel.getCurrentUserId() ?: return
        val selectedFoods = adapter.getSelectedItems()

        if (selectedFoods.isEmpty()) {
            Toast.makeText(requireContext(), R.string.scanner_none_selected, Toast.LENGTH_SHORT).show()
            return
        }

        selectedFoods.forEach { detected ->
            val alimento = Alimento(
                id = 0,
                userId = userId,
                nombre = detected.nombre,
                cantidad = detected.cantidad,
                unidad = detected.unidad,
                categoria = detected.categoria,
                fechaCaducidad = null
            )
            inventoryViewModel.addAlimento(alimento, userId)
        }

        Toast.makeText(
            requireContext(),
            getString(R.string.scanner_added_count, selectedFoods.size),
            Toast.LENGTH_LONG
        ).show()
        findNavController().popBackStack()
    }
}
