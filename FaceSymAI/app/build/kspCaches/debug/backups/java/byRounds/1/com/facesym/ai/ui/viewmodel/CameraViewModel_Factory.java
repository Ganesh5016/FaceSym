package com.facesym.ai.ui.viewmodel;

import com.facesym.ai.data.local.ScanRepository;
import com.facesym.ai.ml.AsymmetryAnalyzer;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast"
})
public final class CameraViewModel_Factory implements Factory<CameraViewModel> {
  private final Provider<ScanRepository> repositoryProvider;

  private final Provider<AsymmetryAnalyzer> asymmetryAnalyzerProvider;

  public CameraViewModel_Factory(Provider<ScanRepository> repositoryProvider,
      Provider<AsymmetryAnalyzer> asymmetryAnalyzerProvider) {
    this.repositoryProvider = repositoryProvider;
    this.asymmetryAnalyzerProvider = asymmetryAnalyzerProvider;
  }

  @Override
  public CameraViewModel get() {
    return newInstance(repositoryProvider.get(), asymmetryAnalyzerProvider.get());
  }

  public static CameraViewModel_Factory create(Provider<ScanRepository> repositoryProvider,
      Provider<AsymmetryAnalyzer> asymmetryAnalyzerProvider) {
    return new CameraViewModel_Factory(repositoryProvider, asymmetryAnalyzerProvider);
  }

  public static CameraViewModel newInstance(ScanRepository repository,
      AsymmetryAnalyzer asymmetryAnalyzer) {
    return new CameraViewModel(repository, asymmetryAnalyzer);
  }
}
