@file:Suppress("UNCHECKED_CAST")

package com.foxitesign.presentation.utils

import com.foxitesign.presentation.models.Properties

fun getFieldsTitlesData(properties: ArrayList<Any>, fieldTitle: String): Any? {
    val dataInfoList: ArrayList<Properties> = properties as ArrayList<Properties>
    val item = dataInfoList.find { it.title == fieldTitle }
    val index = dataInfoList.indexOf(item)
    if (index < 0) {
        return "Exception"
    }
    val propertiesData: Properties = properties[index]
    return propertiesData.value
}

fun getFieldsTitlesDataForOtherInfo(properties: ArrayList<Any>, fieldTitle: String): Any? {
    val dataInfoList: ArrayList<Properties> = properties as ArrayList<Properties>
    val item = dataInfoList.find { it.title == fieldTitle }
    val index = dataInfoList.indexOf(item)
    if (index < 0) {
        val typeProperty = Properties("Exception", "Exception", "Exception")

        return typeProperty
    }
    val propertiesData: Properties = properties[index]
    return propertiesData
}




