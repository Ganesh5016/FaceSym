package com.facesym.ai.ui.viewmodel;

import com.facesym.ai.data.local.ScanRepository;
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
public final class HeatmapViewModel_Factory implements Factory<HeatmapViewModel> {
  private final Provider<ScanRepository> repositoryProvider;

  public HeatmapViewModel_Factory(Provider<ScanRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public HeatmapViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static HeatmapViewModel_Factory create(Provider<ScanRepository> repositoryProvider) {
    return new HeatmapViewModel_Factory(repositoryProvider);
  }

  public static HeatmapViewModel newInstance(ScanRepository repository) {
    return new HeatmapViewModel(repository);
  }
}
