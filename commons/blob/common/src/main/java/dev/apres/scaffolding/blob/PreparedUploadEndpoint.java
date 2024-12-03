package dev.apres.scaffolding.blob;

import java.net.URL;
import javax.annotation.Nonnull;

import dev.apres.scaffolding.http.HttpMethod;
import dev.apres.scaffolding.model.annotation.Model;

/**
 * A prepared upload request.  Defines the HTTP verb and URL to use when uploading an object.
 *
 * <p>Note, the URL is expected to be signed (and therefore trusted by the cloud service provider).  As such, these should only be provided if the
 * caller of the BlobStore is also trusted (this trust model is beyond the scope of the Blob Store, it is expected it is implemented in a web
 * controller or similar policy enforcement point).
 *
 * <p>Additionally, the URLs are expected to be time-bound, meaning the grant expires in a "short" period of time.  The "shortness" of the expiration
 * duration is up to the Blob Store implementation; however, it is expected that this will be a configurable duration parameter.
 */
@Model
public interface PreparedUploadEndpoint {

  /**
   * Returns the HTTP method to use when uploading the object.
   *
   * @return The HTTP method to use when uploading the object.
   */
  @Model.Property(description = "The HTTP verb to use when uploading an object.")
  @Nonnull
  HttpMethod method();

  /**
   * Returns the URL to use when uploading the object.
   *
   * @return The URL to use when uploading the object.
   */
  @Model.Property(description = "The URL to use when uploading an object.")
  @Nonnull
  URL url();

}
