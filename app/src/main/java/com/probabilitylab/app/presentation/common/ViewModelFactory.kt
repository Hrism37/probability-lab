package com.probabilitylab.app.presentation.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel

/** 用简单工厂拿到带依赖的 ViewModel，避免引入额外的 DI 框架。 */
@Composable
inline fun <reified VM : ViewModel> rememberViewModel(crossinline create: () -> VM): VM {
    val factory = remember {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = create() as T
        }
    }
    return viewModel(factory = factory)
}
