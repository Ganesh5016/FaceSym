package com.facesym.ai.ui.viewmodel;

import androidx.datastore.core.DataStore;
import androidx.datastore.preferences.core.Preferences;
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
public final class SettingsViewModel_Factory implements Factory<SettingsViewModel> {
  private final Provider<ScanRepository> repositoryProvider;

  private final Provider<DataStore<Preferences>> dataStoreProvider;

  public SettingsViewModel_Factory(Provider<ScanRepository> repositoryProvider,
      Provider<DataStore<Preferences>> dataStoreProvider) {
    this.repositoryProvider = repositoryProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public SettingsViewModel get() {
    return newInstance(repositoryProvider.get(), dataStoreProvider.get());
  }

  public static SettingsViewModel_Factory create(Provider<ScanRepository> repositoryProvider,
      Provider<DataStore<Preferences>> dataStoreProvider) {
    return new SettingsViewModel_Factory(repositoryProvider, dataStoreProvider);
  }

  public static SettingsViewModel newInstance(ScanRepository repository,
      DataStore<Preferences> dataStore) {
    return new SettingsViewModel(repository, dataStore);
  }
}
