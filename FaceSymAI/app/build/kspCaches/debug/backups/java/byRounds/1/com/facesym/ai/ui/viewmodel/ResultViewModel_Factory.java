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
public final class ResultViewModel_Factory implements Factory<ResultViewModel> {
  private final Provider<ScanRepository> repositoryProvider;

  public ResultViewModel_Factory(Provider<ScanRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public ResultViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static ResultViewModel_Factory create(Provider<ScanRepository> repositoryProvider) {
    return new ResultViewModel_Factory(repositoryProvider);
  }

  public static ResultViewModel newInstance(ScanRepository repository) {
    return new ResultViewModel(repository);
  }
}
