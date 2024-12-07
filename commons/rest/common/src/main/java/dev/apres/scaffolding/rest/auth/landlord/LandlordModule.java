package dev.apres.scaffolding.rest.auth.landlord;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.IntoSet;

import dev.apres.scaffolding.rest.auth.jwt.JwtModule;
import dev.apres.scaffolding.rest.auth.jwt.JwtProcessor;

@Module(includes = { JwtModule.class })
public interface LandlordModule {

  @Binds
  @IntoSet
  JwtProcessor bindJwtLandlordProcessor(LandlordJwtProcessor handler);

}
