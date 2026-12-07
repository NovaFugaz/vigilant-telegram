# Keep Retrofit / Gson DTO classes, fields, and constructors
-keep class com.bexai.bexaiinventory.data.remote.dto.** { *; }

# Keep ViewModel reflective constructors used by viewModel() / SavedStateViewModelFactory
-keepclassmembers class com.bexai.bexaiinventory.presentation.viewmodel.** extends androidx.lifecycle.AndroidViewModel {
    public <init>(android.app.Application);
    public <init>(android.app.Application, androidx.lifecycle.SavedStateHandle);
}

# Keep ML Kit / Firebase ComponentRegistrar no-arg constructors (required in R8 full mode)
-keep class * implements com.google.firebase.components.ComponentRegistrar {
    public <init>();
}

# Keep DataTransport backend factory constructor used by ML Kit telemetry (R8 full mode)
-keep class * implements com.google.android.datatransport.runtime.backends.BackendFactory {
    public <init>();
}
