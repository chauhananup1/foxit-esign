package xyz.database

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.lang.reflect.Type


class SharedPreferenceManager(context: Context) {

    private val sharedPreferences = context.getSharedPreferences("FoxitEsign", Context.MODE_PRIVATE)

    fun setFilePath(filePath: String) {
        sharedPreferences.edit().putString("FilePath", filePath).apply()
    }

    fun getFilePath() = sharedPreferences.getString("FilePath", "")


    fun setGlobalAuthenticationLevel(AuthenticationLevel: String) {
        sharedPreferences.edit().putString("AuthenticationLevel", AuthenticationLevel).apply()
    }

    fun getGlobalAuthenticationLevel() = sharedPreferences.getString("AuthenticationLevel", "")

    fun setUri(uri: String) {
        sharedPreferences.edit().putString("uri", uri).apply()
    }

    fun getUri() = sharedPreferences.getString("uri", "")

    fun setEmail(username: String) {
        sharedPreferences.edit().putString("Email", username).apply()
    }

    fun getEmail() = sharedPreferences.getString("Email", "")

    fun setUserId(UserId: Int) {
        sharedPreferences.edit().putInt("UserId", UserId).apply()
    }

    fun getUserId() = sharedPreferences.getInt("UserId", 0)

    fun setName(name: String) {
        sharedPreferences.edit().putString("Name", name).apply()
    }

    fun getName() = sharedPreferences.getString("Name", "")

    fun setAuthorizationCode(AuthorizationCode: String?) {
        sharedPreferences.edit().putString("AuthorizationCode", AuthorizationCode).apply()
    }

    fun getAuthorizationCode() = sharedPreferences.getString("AuthorizationCode", "")

    fun setToken(Token: String?) {
        sharedPreferences.edit().putString("Token", Token).apply()
    }

    fun getToken() = sharedPreferences.getString("Token", "")


    fun setEsignToken(Token: String?) {
        sharedPreferences.edit().putString("EsignToken", Token).apply()
    }

    fun getEsignToken() = sharedPreferences.getString("EsignToken", "")


    fun getId() = sharedPreferences.getString("id", "")


    fun setMobile(id: String) {
        sharedPreferences.edit().putString("mobile", id).apply()
    }

    fun getMobile() = sharedPreferences.getString("mobile", "")

    fun setDocumentType(type: String) {
        sharedPreferences.edit().putString("type", type).apply()
    }

    fun getDocumentType() = sharedPreferences.getString("type", "")

    fun setDocumentFromMyDownload(MyDownload: String) {
        sharedPreferences.edit().putString("MyDownload", MyDownload).apply()
    }

    fun getDocumentFromMyDownload() = sharedPreferences.getString("MyDownload", "")

    fun setEnvelopeName(EnvelopeName: String) {
        sharedPreferences.edit().putString("EnvelopeName", EnvelopeName).apply()
    }

    fun getEnvelopeName() = sharedPreferences.getString("EnvelopeName", "")

    fun setUrl(Url: String) {
        sharedPreferences.edit().putString("Url", Url).apply()
    }

    fun getUrl() = sharedPreferences.getString("Url", "")

    fun setSettingType(SettingType: String) {
        sharedPreferences.edit().putString("SettingType", SettingType).apply()
    }

    fun getSettingType() = sharedPreferences.getString("SettingType", "")


    fun setFromSettingPage(isFromSetting: Boolean) {
        sharedPreferences.edit().putBoolean("isFromSetting", isFromSetting).apply()
    }

    fun getFromSettingPage() = sharedPreferences.getBoolean("isFromSetting", false)


    fun setFromHomePage(FromHomePage: String) {
        sharedPreferences.edit().putString("FromHomePage", FromHomePage).apply()
    }

    fun getFromHomePage() = sharedPreferences.getString("FromHomePage", "")

    fun setTemplateId(TemplateId: Int) {
        sharedPreferences.edit().putInt("TemplateId", TemplateId).apply()
    }

    fun getTemplateId() = sharedPreferences.getInt("TemplateId", 0)

    fun setFromTemplate(FromTemplate: String) {
        sharedPreferences.edit().putString("FromTemplate", FromTemplate).apply()
    }

    fun getFromTemplate() = sharedPreferences.getString("FromTemplate", "")


    fun setPassword(password: String) {
        sharedPreferences.edit().putString("Password", password).apply()
    }

    fun getPassword() = sharedPreferences.getString("Password", "")

    fun setLoggedIn(login: Boolean) {
        sharedPreferences.edit().putBoolean("LoggedIn", login).apply()
    }

    fun isLoggedIn() = sharedPreferences.getBoolean("LoggedIn", false)


    fun setTutorial(Tutorial: Boolean) {
        sharedPreferences.edit().putBoolean("Tutorial", Tutorial).apply()
    }

    fun isTutorial() = sharedPreferences.getBoolean("Tutorial", false)

    fun setInPersonSignning(InPersonSignning: Boolean) {
        sharedPreferences.edit().putBoolean("InPersonSignning", InPersonSignning).apply()
    }

    fun isInPersonSignning() = sharedPreferences.getBoolean("InPersonSignning", false)


    fun setIsAddContactSheetOpen(isOpen: Boolean) {
        sharedPreferences.edit().putBoolean("isOpen", isOpen).apply()
    }

    fun isIsAddContactSheetOpen() = sharedPreferences.getBoolean("isOpen", false)

    fun setEmailGroup(EmailGroup: Boolean) {
        sharedPreferences.edit().putBoolean("EmailGroup", EmailGroup).apply()
    }

    fun isEmailGroup() = sharedPreferences.getBoolean("EmailGroup", false)

    fun setAllowOnePersonToSign(AllowOnePersonToSign: Boolean) {
        sharedPreferences.edit().putBoolean("AllowOnePersonToSign", AllowOnePersonToSign).apply()
    }

    fun isAllowOnePersonToSign() = sharedPreferences.getBoolean("AllowOnePersonToSign", false)

    fun setEmailGroupAdded(EmailGroupAdded: Boolean) {
        sharedPreferences.edit().putBoolean("EmailGroupAdded", EmailGroupAdded).apply()
    }

    fun isEmailGroupAdded() = sharedPreferences.getBoolean("EmailGroupAdded", false)

    fun setEnforceSigningSequence(EnforceSigningSequence: Boolean) {
        sharedPreferences.edit().putBoolean("EnforceSigningSequence", EnforceSigningSequence)
            .apply()
    }

    fun isEnforceSigningSequence() = sharedPreferences.getBoolean("EnforceSigningSequence", false)

    fun setApiUrl(apiUrl: String) {
        sharedPreferences.edit().putString("apiUrl", apiUrl).apply()
    }

    fun getApiUrl() = sharedPreferences.getString("apiUrl", "")


    fun setRemainingFolder(remainingFolder: Int) {
        sharedPreferences.edit().putInt("remainingFolder", remainingFolder).apply()
    }

    fun getRemainingFolder() = sharedPreferences.getInt("remainingFolder", 0)

    fun setTotalFolder(totalFolder: Int) {
        sharedPreferences.edit().putInt("totalFolder", totalFolder).apply()
    }

    fun getTotalFolder() = sharedPreferences.getInt("totalFolder", 0)

    fun setIsRemainingFolder(isRemainingFolder: Boolean) {
        sharedPreferences.edit().putBoolean("isRemainingFolder", isRemainingFolder).apply()
    }

    fun isRemainingFolder() = sharedPreferences.getBoolean("isRemainingFolder", false)


    fun setRemainingTemplate(remainingTemplate: Int) {
        sharedPreferences.edit().putInt("remainingTemplate", remainingTemplate).apply()
    }

    fun getRemainingTemplate() = sharedPreferences.getInt("remainingTemplate", 0)

    fun setTotalTemplate(totalTemplate: Int) {
        sharedPreferences.edit().putInt("totalTemplate", totalTemplate).apply()
    }

    fun getTotalTemplate() = sharedPreferences.getInt("totalTemplate", 0)


    fun setIsRemainingTemplate(isRemainingTemplate: Boolean) {
        sharedPreferences.edit().putBoolean("isRemainingTemplate", isRemainingTemplate).apply()
    }

    fun isRemainingTemplate() = sharedPreferences.getBoolean("isRemainingTemplate", false)


    fun setQuotaType(quotaType: String) {
        sharedPreferences.edit().putString("quotaType", quotaType).apply()
    }

    fun getQuotaType() = sharedPreferences.getString("quotaType", "")


    fun setAccountType(accountType: String) {
        sharedPreferences.edit().putString("accountType", accountType).apply()
    }

    fun getAccountType() = sharedPreferences.getString("accountType", "")


    fun setIsSetDateExperied(dateCheck: Boolean) {
        sharedPreferences.edit().putBoolean("dateCheck", dateCheck).apply()
    }

    fun isSetDateExperied() = sharedPreferences.getBoolean("dateCheck", false)

    fun setForDraft(forDraft: Boolean) {
        sharedPreferences.edit().putBoolean("forDraft", forDraft).apply()
    }

    fun isForDraft() = sharedPreferences.getBoolean("forDraft", false)


}