package com.example.tenwell.ui.compose

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tenwell.AppViewModelFactory
import com.example.tenwell.ui.viewmodel.CartViewModel
import com.example.tenwell.ui.viewmodel.OrderViewModel

@Composable
fun activityOrderViewModel(factory: AppViewModelFactory): OrderViewModel {
    val activity = LocalContext.current as ComponentActivity
    return viewModel(viewModelStoreOwner = activity, factory = factory)
}

@Composable
fun activityCartViewModel(factory: AppViewModelFactory): CartViewModel {
    val activity = LocalContext.current as ComponentActivity
    return viewModel(viewModelStoreOwner = activity, factory = factory)
}
