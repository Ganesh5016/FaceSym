package com.facesym.ai.di;

import com.facesym.ai.data.local.FaceSymDatabase;
import com.facesym.ai.data.local.ScanDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class AppModule_ProvideScanDaoFactory implements Factory<ScanDao> {
  private final Provider<FaceSymDatabase> databaseProvider;

  public AppModule_ProvideScanDaoFactory(Provider<FaceSymDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public ScanDao get() {
    return provideScanDao(databaseProvider.get());
  }

  public static AppModule_ProvideScanDaoFactory create(Provider<FaceSymDatabase> databaseProvider) {
    return new AppModule_ProvideScanDaoFactory(databaseProvider);
  }

  public static ScanDao provideScanDao(FaceSymDatabase database) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideScanDao(database));
  }
}
