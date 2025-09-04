package com.foxitesign.presentation.dashboard

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.ConnectivityManager
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AlertDialog
import androidx.navigation.NavController
import androidx.navigation.findNavController
import androidx.navigation.ui.setupWithNavController
import com.foxitesign.R
import com.foxitesign.databinding.ActivityDashboardBinding
import com.foxitesign.presentation.authorization.AuthorizationActivity
import com.foxitesign.presentation.createDocuments.CreateDocumentActivity
import com.foxitesign.presentation.mydownloads.MyDownloadsActivity
import com.foxitesign.presentation.utils.*
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.itextpdf.io.image.ImageDataFactory
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Image
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel
import xyz.core.auth.domain.AuthFailure
import xyz.core.createdocuments.domain.CurrentPlan
import xyz.core.createdocuments.domain.GetTokenInfoData
import xyz.core.createdocuments.domain.Recepients
import xyz.core.domain.Failure
import xyz.database.SharedPreferenceManager
import xyz.utils.base.BaseActivity
import xyz.utils.extensions.doGone
import xyz.utils.extensions.doVisible
import xyz.utils.extensions.hideProgressDialog
import xyz.utils.extensions.showProgressDialog
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.lang.Integer.min
import java.text.SimpleDateFormat
import java.util.*


class DashboardActivity : BaseActivity<ActivityDashboardBinding>() {
    private var navController: NavController? = null
    private var drawerToggle: ActionBarDrawerToggle? = null
    var cameraFilePath: String = ""
    private val preferenceManager: SharedPreferenceManager by inject()
    private val viewModel by viewModel<HomeViewModel>()
    override fun getLayoutRes(): Int = R.layout.activity_dashboard

    override fun onResume() {
        super.onResume()
        viewModel.failure.observe(this) {
            when (it) {
                is Failure.ServerError -> showError(resources.getString(R.string.internet_error))
                is Failure.NetworkConnection -> showError(it.message)
                is AuthFailure.UnknownError -> showError(it.message)
                is Failure.DataBaseError -> showError(it.message)
                else -> showError(resources.getString(R.string.internet_error))
            }
        }
        viewModel.getTokenInfoData.observe(this) {
            if (it != null) {
                setTokenInfo(it)
                //preferenceManager.setUserId(it.companyDetails.accountOwner)
                binding.includeSideDrawer.sidebarUserName.text =
                    "${it.first_name} ${it.last_name}"
                preferenceManager.setEmail(it.user_email)

                preferenceManager.setName("${it.first_name} ${it.last_name}")
//                if (preferenceManager.getUserId() == 0) {
                viewModel.getAllRecipients(preferenceManager.getEsignToken()!!)
//                }
            }
        }
        viewModel.getAllRecipientsData.observe(this) {
            if (it != null) {

                val partyDetail: Recepients =
                    it.recepients_list.firstOrNull { it.emailId == preferenceManager.getEmail() } as Recepients

                preferenceManager.setUserId(partyDetail.partyId)
            }

        }

    }

    private fun showError(message: String?) {
        if (message == null) {
            showAlert(getString(R.string.access_token_revoked_error))
        } else {
            //showSnackBar(message)
        }

    }

    private fun showAlert(message: String) {
        val builder = AlertDialog.Builder(this, R.style.Theme_Custom_Dialog)
            .create()
        val view = layoutInflater.inflate(R.layout.alert_dialog, null)
        val button = view.findViewById<TextView>(R.id.button)
        val messageTv = view.findViewById<TextView>(R.id.messageTv)
        messageTv.text = message
        builder.setView(view)
        button.setOnClickListener {
            if (message.contains(getString(R.string.access_token_revoked_error))) {
                preferenceManager.setFromTemplate("")
                preferenceManager.setUrl("")
                preferenceManager.setDocumentType("")
                preferenceManager.setTemplateId(0)
                preferenceManager.setSettingType("")
                preferenceManager.setDocumentFromMyDownload("")

                preferenceManager.setUserId(0)
                preferenceManager.setLoggedIn(false)
                preferenceManager.setFromSettingPage(false)
                val intent = Intent(this, AuthorizationActivity::class.java)
                startActivity(intent)
                finishAffinity()

            }
            builder.dismiss()
        }
        builder.setCanceledOnTouchOutside(false)
        builder.show()
    }

    override fun onViewReady(savedInstanceState: Bundle?) {
        navController = findNavController(R.id.nav_host_fragment)
        setSupportActionBar(binding.toolbar)
        setupNavDrawer()
        activityResultLauncher.launch(
            arrayOf(Manifest.permission.CAMERA,
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE)
        )

        val mgr = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = mgr.activeNetworkInfo

        if (netInfo != null) {
            if (netInfo.isConnected) {
                viewModel.getTokenInfo(preferenceManager.getEsignToken()!!)
            } else {
                //showAlert(resources.getString(R.string.internet_error))
            }
        } else {
            //showAlert(resources.getString(R.string.internet_error))
        }



        navController!!.addOnDestinationChangedListener { _, destination, _ ->

            when (destination.id) {
                R.id.documentsFragment -> {
                    binding.toolbar.doGone()
//                    binding.toolbarTitle.text = resources.getString(R.string.documents)
//                    binding.menuImg.visibility = View.GONE
//                    binding.menuImg.visibility = View.GONE
//                    binding.backImg.visibility = View.GONE

                    preferenceManager.setFromTemplate("")
                    preferenceManager.setUrl("")
                    preferenceManager.setDocumentType("")
                    preferenceManager.setFromHomePage("")
                    preferenceManager.setTemplateId(0)
                    preferenceManager.setSettingType("")
                    preferenceManager.setInPersonSignning(false)
                    preferenceManager.setEnforceSigningSequence(false)
                    preferenceManager.setEmailGroupAdded(false)
                    preferenceManager.setDocumentFromMyDownload("")
                    preferenceManager.setAllowOnePersonToSign(false)
                    //preferenceManager.setLoggedIn(false)
                    preferenceManager.setFromSettingPage(false)
                    preferenceManager.setForDraft(false)
                    preferenceManager.setUrl("")
                    preferenceManager.setUri("")
                    preferenceManager.setFilePath("")
                    val preferences: SharedPreferences =
                        getSharedPreferences("FoxitEsignTemp", Context.MODE_PRIVATE)
                    preferences.edit().clear().apply()
                }
                R.id.templatesFragment -> {
                    binding.toolbar.doGone()
//                    binding.toolbarTitle.text = resources.getString(R.string.templates)
//                    binding.menuImg.visibility = View.GONE
//                    binding.menuImg.visibility = View.GONE
//                    binding.backImg.visibility = View.GONE

                }
                R.id.settingFragment -> {
                    binding.toolbar.doVisible()
                    binding.toolbarTitle.text = resources.getString(R.string.settings)
                    binding.menuImg.visibility = View.GONE
                    binding.menuImg.visibility = View.GONE
                    binding.backImg.visibility = View.GONE

                }
                else -> {
                    binding.toolbar.doVisible()
                    binding.toolbarTitle.text = resources.getString(R.string.home)
                    binding.menuImg.visibility = View.VISIBLE
                    binding.backImg.visibility = View.GONE

                }
            }
        }

        binding.backImg.setOnClickListener {
            onBackPressed()
        }

        binding.bottomNavView.setupWithNavController(navController!!)
        bottomNavigationView = findViewById(R.id.bottom_nav_view)


        setListener()
        preferenceManager.setFilePath("")
    }

    private fun setListener() {


        binding.createImgBtn.setOnClickListener {
            viewModel.getTokenInfo(preferenceManager.getEsignToken()!!)
            preferenceManager.setFromTemplate("")
            preferenceManager.setUrl("")
            preferenceManager.setDocumentType("")
            preferenceManager.setFromHomePage("")
            preferenceManager.setTemplateId(0)
            preferenceManager.setSettingType("")
            preferenceManager.setInPersonSignning(false)
            preferenceManager.setEnforceSigningSequence(false)
            preferenceManager.setEmailGroupAdded(false)
            preferenceManager.setDocumentFromMyDownload("")
            preferenceManager.setAllowOnePersonToSign(false)
            //preferenceManager.setLoggedIn(false)
            preferenceManager.setFromSettingPage(false)
            preferenceManager.setForDraft(false)
            val preferences: SharedPreferences =
                getSharedPreferences("FoxitEsignTemp", Context.MODE_PRIVATE)
            preferences.edit().clear().apply()

            showFirstBottomDialog(this, preferenceManager, object : ActivityCameraResultCallback {
                override fun cameraFilePath(path: String) {
                    cameraFilePath = path
                }
            })

        }
        binding.menuImg.setOnClickListener {
            preferenceManager.setFromHomePage("")
            binding.drawerLayout.openDrawer(Gravity.START)
        }

        binding.includeSideDrawer.sidebarUserName.text = preferenceManager.getName()
        binding.includeSideDrawer.logoutTv.setOnClickListener {
            binding.drawerLayout.closeDrawers()
            preferenceManager.setFromTemplate("")
            preferenceManager.setUrl("")
            preferenceManager.setApiUrl("")
            preferenceManager.setDocumentType("")
            preferenceManager.setFromHomePage("")
            preferenceManager.setEnforceSigningSequence(false)
            preferenceManager.setInPersonSignning(false)
            preferenceManager.setTemplateId(0)
            preferenceManager.setSettingType("")
            preferenceManager.setDocumentFromMyDownload("")
            preferenceManager.setUserId(0)
            preferenceManager.setLoggedIn(false)
            preferenceManager.setFromSettingPage(false)
            preferenceManager.setForDraft(false)

            val preferences: SharedPreferences =
                getSharedPreferences("FoxitEsign", Context.MODE_PRIVATE)
            preferences.edit().clear().apply()
            val intent = Intent(this, AuthorizationActivity::class.java)
            startActivity(intent)
            finishAffinity()
        }

        binding.includeSideDrawer.settingsTV.setOnClickListener {
            binding.drawerLayout.closeDrawers()
            //navController!!.navigate(R.id.action_homeFragment_to_settingFragment)
            binding.bottomNavView.selectedItemId = R.id.settingFragment
        }

        binding.includeSideDrawer.offlineDocumentsTv.setOnClickListener {
            binding.drawerLayout.closeDrawers()
            //navController!!.navigate(R.id.action_homeFragment_to_documentsFragment)
            binding.bottomNavView.selectedItemId = R.id.documentsFragment
        }

        binding.includeSideDrawer.offlineTemplatesTv.setOnClickListener {
            binding.drawerLayout.closeDrawers()
            // navController!!.navigate(R.id.action_homeFragment_to_templatesFragment)
            binding.bottomNavView.selectedItemId = R.id.templatesFragment
        }
        binding.includeSideDrawer.myDownloadTv.setOnClickListener {
            preferenceManager.setFromTemplate("")
            preferenceManager.setUrl("")
            preferenceManager.setDocumentType("")
            preferenceManager.setFromHomePage("")
            preferenceManager.setTemplateId(0)
            preferenceManager.setSettingType("")
            preferenceManager.setForDraft(false)
            preferenceManager.setDocumentFromMyDownload("")
            preferenceManager.setInPersonSignning(false)
            preferenceManager.setEnforceSigningSequence(false)
            preferenceManager.setEmailGroupAdded(false)
            binding.drawerLayout.closeDrawers()
            val intent = Intent(this,
                MyDownloadsActivity::class.java).putExtra("isFrom", true)
            startActivity(intent)

        }
    }

    private fun setupNavDrawer() {

        drawerToggle = ActionBarDrawerToggle(
            this,
            binding.drawerLayout,
            binding.toolbar,
            0,
            0
        )

        binding.drawerLayout.addDrawerListener(drawerToggle!!)
        supportActionBar!!.setDisplayHomeAsUpEnabled(false)
        supportActionBar!!.setDisplayShowTitleEnabled(false)
        supportActionBar!!.setHomeButtonEnabled(false)
        drawerToggle!!.isDrawerIndicatorEnabled = false
        // supportActionBar!!.setHomeAsUpIndicator(R.drawable.menu_bar)
        drawerToggle!!.syncState()

    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {

        if (requestCode == REQUEST_CODE && resultCode == Activity.RESULT_OK) {

            preferenceManager.setUri(cameraFilePath)


            GlobalScope.launch(Dispatchers.IO) {

                GlobalScope.launch(Dispatchers.Main) {
                    showProgressDialog()
                }
                createPdf(cameraFilePath)
            }


        } else if (requestCode == REQUEST_CODE_GALLERY && resultCode == Activity.RESULT_OK) {
            val selectedImageUri: Uri? = data?.data
            val picturePath = getPath(this, selectedImageUri!!)
            preferenceManager.setUri(picturePath)


            GlobalScope.launch(Dispatchers.IO) {
                GlobalScope.launch(Dispatchers.Main) {
                    showProgressDialog()
                }
                createPdf(picturePath)
            }

        } else if (requestCode == REQUEST_FILE && resultCode == Activity.RESULT_OK) {

            val uri = data!!.data
            val path = getFilePath(this, uri!!)

            preferenceManager.setUri(path!!)
            preferenceManager.setFilePath(path)
            val bundle = Bundle()
            val intent = Intent(this, CreateDocumentActivity::class.java)
            bundle.putString("filePath", path)
            intent.putExtras(bundle)
            startActivity(intent)
        }


        super.onActivityResult(requestCode, resultCode, data)
    }


    private fun createPdf(takenPhoto: String) {

        val randomString = UUID.randomUUID().toString().substring(0, 15)

        val pdfPath = File(
            getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                .toString() + "/$randomString.pdf"
        )
        val pdfWriter = PdfWriter(pdfPath.absolutePath)
        val pdfDocument = PdfDocument(pdfWriter)
        val document = Document(pdfDocument)
        val steam = ByteArrayOutputStream()
        val file = File(takenPhoto)
        val bitmap = imageToBitmap(file)
        val compressBitmap = compressImage(bitmap!!, 800)
        val photo = BitmapFactory.decodeFile(takenPhoto)



        compressBitmap!!.compress(Bitmap.CompressFormat.PNG, 100, steam)
        val bitmapData = steam.toByteArray()
        val imageData = ImageDataFactory.create(bitmapData)
        val image = Image(imageData)
        document.add(image)
        document.close()
        preferenceManager.setFilePath(pdfPath.absolutePath)
        preferenceManager.setUrl(pdfPath.absolutePath)
        hideProgressDialog()
        createNewDocument(pdfPath)

    }

    private fun createNewDocument(pdfPath: File) {

        val bundle = Bundle()
        val intent = Intent(this, CreateDocumentActivity::class.java)
        bundle.putString("filePath", pdfPath.absolutePath)
        intent.putExtras(bundle)
        startActivity(intent)
    }

    companion object {
        const val REQUEST_CODE = 13
        const val REQUEST_FILE = 15
        const val REQUEST_CODE_GALLERY = 14
        const val FILE_NAME = "photo.jpg"
        const val PERMISSION_CODE = 1001
        var bottomNavigationView: BottomNavigationView? = null
    }

    private fun getFilePath(context: Context, contentUri: Uri): String? {
        try {
            val filePathColumn = arrayOf(
                MediaStore.Files.FileColumns._ID,
                MediaStore.Files.FileColumns.TITLE,
                MediaStore.Files.FileColumns.SIZE,
                MediaStore.Files.FileColumns.DATE_ADDED,
                MediaStore.Files.FileColumns.DISPLAY_NAME,
            )

            val returnCursor = contentUri.let {
                context.contentResolver.query(
                    it,
                    filePathColumn,
                    null,
                    null,
                    null
                )
            }

            if (returnCursor != null) {

                returnCursor.moveToFirst()
                val nameIndex = returnCursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME)
                val name = returnCursor.getString(nameIndex)
                val file = File(context.cacheDir, name)
                val inputStream = context.contentResolver.openInputStream(contentUri)
                val outputStream = FileOutputStream(file)
                var read: Int
                val maxBufferSize = 1 * 1024 * 1024
                val bytesAvailable = inputStream!!.available()

                val bufferSize = min(bytesAvailable, maxBufferSize)
                val buffers = ByteArray(bufferSize)

                while (inputStream.read(buffers).also { read = it } != -1) {
                    outputStream.write(buffers, 0, read)
                }

                inputStream.close()
                outputStream.close()
                return file.absolutePath
            } else {
                Log.d("", "returnCursor is null")
                return null
            }
        } catch (e: Exception) {
            Log.d("", "exception caught at getFilePath(): $e")
            return null
        }
    }

    private val activityResultLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions())
    { permissions ->
        permissions.entries.forEach {
            val permissionName = it.key
            val isGranted = it.value
            if (isGranted) {

            } else {

            }
        }
    }


    override fun onBackPressed() {
        preferenceManager.setFromHomePage("")
        if (binding.drawerLayout.isOpen) {
            binding.drawerLayout.closeDrawers()
        } else if (binding.bottomNavView.selectedItemId != R.id.homeFragment) {
            binding.bottomNavView.selectedItemId = R.id.homeFragment
        } else {
            finishAffinity()
            super.onBackPressed()
        }

//        val navHostFragment: NavHostFragment? =
//            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment?
//        val currentFragment = navHostFragment!!.childFragmentManager.fragments[0]
//        if (currentFragment is TemplatesFragment) {
//            currentFragment.onBackPressed()
//        } else {
//            preferenceManager.setFromHomePage("")
//            if (binding.drawerLayout.isOpen) {
//                binding.drawerLayout.closeDrawers()
//            } else if (binding.bottomNavView.selectedItemId != R.id.homeFragment) {
//                binding.bottomNavView.selectedItemId = R.id.homeFragment
//            } else {
//                finishAffinity()
//                super.onBackPressed()
//            }
//        }

    }

    private fun setTokenInfo(getTokenInfoData: GetTokenInfoData) {

        val remainingTemplate: Int = getTokenInfoData.totalTemplatesAdded
        val currentPlan: CurrentPlan = getTokenInfoData.currentPlan
        val accountType: String = getTokenInfoData.companyDetails.accountType
        val quotaType: String = currentPlan.quotaType
        val endDate: Long = currentPlan.dateEnd
        preferenceManager.setQuotaType(quotaType)
        preferenceManager.setAccountType(accountType)
        val templatesQuota: Int = currentPlan.templatesQuota
        var remainingFolder: Int
        var totalFolder: Int

        if (quotaType == "Folder") {
            remainingFolder = currentPlan.currentFoldersCountThisCycle
            totalFolder = currentPlan.foldersQuotaPerCycle
        } else {
            remainingFolder = currentPlan.currentDocumentsCountThisCycle
            totalFolder = currentPlan.documentsQuotaPerCycle
        }
        setDateExperied(endDate)
        setRemainingFolder(remainingFolder, totalFolder)

        setRemainingTemplate(remainingTemplate, templatesQuota)
    }

    private fun setDateExperied(endDate: Long) {
        var isExpire = false

        if (endDate.toInt() == 0) {
            isExpire = false
        } else {
            val c = Calendar.getInstance()
            val sdf = SimpleDateFormat("MM/dd/yyyy")
            val firstDate: Date = sdf.parse(getShortDate(endDate))
            val secondDate: Date = sdf.parse(getShortDate(c.time.time))

            val cmp = firstDate.compareTo(secondDate)
            when {
                cmp < 0 -> {
                    isExpire = true
                }
            }
        }
        preferenceManager.setIsSetDateExperied(isExpire)
    }

    fun setRemainingFolder(remainingFolder: Int, totalFolder: Int) {
        var isRemaining = false
        if (remainingFolder < totalFolder) {
            isRemaining = true
        }
        preferenceManager.setIsRemainingFolder(isRemaining)
        preferenceManager.setRemainingFolder(remainingFolder)
        preferenceManager.setTotalFolder(totalFolder)

    }

    private fun getShortDate(ts: Long?): String {
        if (ts == null) return ""
        val calendar = Calendar.getInstance(Locale.getDefault())
        calendar.timeInMillis = ts
        return android.text.format.DateFormat.format("MM/dd/yyyy", calendar).toString()
    }
}


