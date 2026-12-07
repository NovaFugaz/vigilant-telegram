# Keep Retrofit / Gson DTO classes, fields, and constructors
-keep class com.bexai.bexaiinventory.data.remote.dto.** { *; }

# Keep ViewModel reflective constructors used by viewModel() / SavedStateViewModelFactory
-keepclassmembers class com.bexai.bexaiinventory.presentation.viewmodel.** extends androidx.lifecycle.AndroidViewModel {
    public <init>(android.app.Application);
    public <init>(android.app.Application, androidx.lifecycle.SavedStateHandle);
}
