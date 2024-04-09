package dev.apres.scaffolding.serde;

import java.util.Set;
import javax.annotation.Nonnull;

import com.google.common.net.MediaType;

class MockContentHandler implements ContentHandler {

  @Nonnull
  @Override
  public MediaType defaultMediaType() {
    return MediaType.ANY_TYPE;
  }

  @Nonnull
  @Override
  public Set<MediaType> supportedMediaTypes() {
    return Set.of(defaultMediaType());
  }

  @Nonnull
  @Override
  public String defaultFileExtension() {
    return "test";
  }

  @Nonnull
  @Override
  public Set<String> supportedFileExtensions() {
    return Set.of(defaultFileExtension());
  }

}
