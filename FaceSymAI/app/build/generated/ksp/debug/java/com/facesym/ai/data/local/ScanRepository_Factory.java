package com.facesym.ai.data.local;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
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
public final class ScanRepository_Factory implements Factory<ScanRepository> {
  private final Provider<ScanDao> scanDaoProvider;

  public ScanRepository_Factory(Provider<ScanDao> scanDaoProvider) {
    this.scanDaoProvider = scanDaoProvider;
  }

  @Override
  public ScanRepository get() {
    return newInstance(scanDaoProvider.get());
  }

  public static ScanRepository_Factory create(Provider<ScanDao> scanDaoProvider) {
    return new ScanRepository_Factory(scanDaoProvider);
  }

  public static ScanRepository newInstance(ScanDao scanDao) {
    return new ScanRepository(scanDao);
  }
}
