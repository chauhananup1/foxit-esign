package com.foxitesign.presentation.utils

import android.content.Context
import com.foxitesign.presentation.models.DownloadedTemplateModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import xyz.core.documents.domain.GetDocumentsDraftData
import java.lang.reflect.Type


class TemPreferenceManager(context: Context) {

    private val sharedPreferences =
        context.getSharedPreferences("FoxitEsignTemp", Context.MODE_PRIVATE)

    fun saveArrayList(list: ArrayList<DownloadedTemplateModel>, key: String) {

        val gson = Gson()
        val json: String = gson.toJson(list)
        sharedPreferences.edit().putString(key, json).apply()

    }

    fun getArrayList(key: String): ArrayList<DownloadedTemplateModel> {

        val gson = Gson()
        val json: String? = sharedPreferences.getString(key, null)
        val type: Type = object : TypeToken<ArrayList<DownloadedTemplateModel>>() {}.type
        return gson.fromJson(json, type)
    }

    fun saveDraftDocumentDataList(list: GetDocumentsDraftData, key: String) {

        val gson = Gson()
        val json: String = gson.toJson(list)
        sharedPreferences.edit().putString(key, json).apply()

    }

    fun getDraftDocumentDataList(key: String): GetDocumentsDraftData {

        val gson = Gson()
        val json: String? = sharedPreferences.getString(key, null)
        val type: Type = object : TypeToken<GetDocumentsDraftData>() {}.type
        return gson.fromJson(json, type)
    }

    fun saveMyDownloadsArrayList(list: ArrayList<String>, key: String) {

        val gson = Gson()
        val json: String = gson.toJson(list)
        sharedPreferences.edit().putString(key, json).apply()

    }

    fun getSaveMyDownloadsArrayList(key: String): ArrayList<String> {

        val gson = Gson()
        val json: String? = sharedPreferences.getString(key, null)
        val type: Type = object : TypeToken<ArrayList<String>>() {}.type
        return gson.fromJson(json, type)
    }

    fun saveTemplateIdsArrayList(list: ArrayList<Int>, key: String) {

        val gson = Gson()
        val json: String = gson.toJson(list)
        sharedPreferences.edit().putString(key, json).apply()

    }

    fun getTemplateIdsArrayList(key: String): ArrayList<Int> {

        val gson = Gson()
        val json: String? = sharedPreferences.getString(key, null)
        val type: Type = object : TypeToken<ArrayList<Int>>() {}.type
        return gson.fromJson(json, type)
    }


}