@file:Suppress("UNCHECKED_CAST")

package com.foxitesign.presentation.utils

import com.foxitesign.presentation.dashboard.DashboardActivity
import org.koin.java.KoinJavaComponent.inject
import xyz.core.createdocuments.domain.CurrentPlan
import xyz.core.createdocuments.domain.GetTokenInfoData
import xyz.database.SharedPreferenceManager

private val preferenceManager: SharedPreferenceManager by inject(SharedPreferenceManager::class.java)
fun setTokenInfo(getTokenInfoData: GetTokenInfoData, dashboardActivity: DashboardActivity) {

    val remainingTemplate: Int = getTokenInfoData.totalTemplatesAdded
    val currentPlan: CurrentPlan = getTokenInfoData.currentPlan
    val accountType: String = getTokenInfoData.companyDetails.accountType
    val quotaType: String = currentPlan.quotaType
    val endDate: Long = currentPlan.dateEnd
    setQuotaType(quotaType)
    setAccountType(accountType)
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
    setRemainingFolder(remainingFolder, totalFolder)
    setDateExperied(endDate)
    setRemainingTemplate(remainingTemplate, templatesQuota)
}

fun setDateExperied(endDate: Long) {
    var isExperies: Boolean = false
    val tsLong = System.currentTimeMillis() / 1000

    if (endDate < tsLong) {
        isExperies = true
    } else {
        isExperies = false
    }
    preferenceManager.setIsSetDateExperied(isExperies)
}

fun getDateExperied(): Boolean {
    return preferenceManager.isSetDateExperied()
}

fun setAccountType(type: String) {
    preferenceManager.setAccountType(type)
}

fun getAccountType(): String {
    return preferenceManager.getAccountType()!!
}

fun setQuotaType(type: String) {
    preferenceManager.setQuotaType(type)
}

fun getQuotaType(): String {
    return preferenceManager.getQuotaType()!!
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

fun isFolderRemaining(): Boolean {
    return preferenceManager.isRemainingFolder()
}

fun getFolderRemainingCount(): Int {
    return preferenceManager.getRemainingFolder()
}

fun getFolderTotalCount(): Int {
    return preferenceManager.getTotalFolder()
}

fun setRemainingTemplate(remainingTemplate: Int, totalTemplate: Int) {
    var isRemaining = false
    if (remainingTemplate < totalTemplate) {
        isRemaining = true
    }
    preferenceManager.setIsRemainingTemplate(isRemaining)
    preferenceManager.setRemainingTemplate(remainingTemplate)
    preferenceManager.setTotalTemplate(totalTemplate)
}

fun isTemplateRemaining(): Boolean {
    return preferenceManager.isRemainingTemplate()
}

fun getTemplateRemainingCount(): Int {
    return preferenceManager.getRemainingTemplate()
}

fun getTemplateTotalCount(): Int {
    return preferenceManager.getTotalTemplate()
}













