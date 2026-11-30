package com.jagchpari.agent

data class ChatCommandPlan(
    val operation: String = "edit",
    val sourceFolderName: String? = null,
    val destinationFolderName: String? = null,
    val videoNames: List<String> = emptyList(),
    val audioName: String? = null,
    val audioMode: String? = null,
    val removeTechnicalDefects: Boolean = false,
    val removeIrrelevantScenes: Boolean = false,
    val mergeVideos: Boolean = false,
    val applyFilter: Boolean = false,
    val filterId: String? = null,
    val filterIds: List<String> = emptyList(),
    val filterCount: Int = 0,
    val backgroundEffect: String = "none",
    val keepPersonSharp: Boolean = false,
    val needsClarification: Boolean = false,
    val clarificationQuestion: String? = null,
    val explanation: String = ""
)
