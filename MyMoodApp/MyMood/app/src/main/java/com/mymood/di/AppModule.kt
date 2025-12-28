package com.mymood

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.mymood.data.local.AppDatabase
import com.mymood.data.repo.MoodRepository
import com.mymood.security.AuthManager
import com.mymood.settings.SettingsStore
import com.mymood.viewmodel.AuthViewModel
import com.mymood.viewmodel.MoodViewModel
import com.mymood.viewmodel.SettingsViewModel

object AppModule {

    private fun db(context: Context) = AppDatabase.get(context)

    private fun moodRepo(context: Context) =
        MoodRepository(db(context).moodDao())

    private fun settingsStore(context: Context) =
        SettingsStore(context)

    private fun authManager(context: Context) =
        AuthManager(context)

    fun authVmFactory(context: Context): ViewModelProvider.Factory =
        simpleFactory { AuthViewModel(authManager(context)) }

    fun moodVmFactory(context: Context): ViewModelProvider.Factory =
        simpleFactory { MoodViewModel(moodRepo(context)) }

    fun settingsVmFactory(context: Context): ViewModelProvider.Factory =
        simpleFactory { SettingsViewModel(settingsStore(context)) }

    private inline fun <reified VM : ViewModel> simpleFactory(crossinline creator: () -> VM) =
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return creator() as T
            }
        }
}
