package com.facesym.ai.ml;

import android.content.Context;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class AsymmetryAnalyzer_Factory implements Factory<AsymmetryAnalyzer> {
  private final Provider<Context> contextProvider;

  public AsymmetryAnalyzer_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public AsymmetryAnalyzer get() {
    return newInstance(contextProvider.get());
  }

  public static AsymmetryAnalyzer_Factory create(Provider<Context> contextProvider) {
    return new AsymmetryAnalyzer_Factory(contextProvider);
  }

  public static AsymmetryAnalyzer newInstance(Context context) {
    return new AsymmetryAnalyzer(context);
  }
}
