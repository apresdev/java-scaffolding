package dev.apres.scaffolding.blob;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.model.annotation.Model;

/**
 * An UploadRequest represents a request for a grant to upload an object into the BlobStore.
 *
 * <p>It is expected that the caller will provide the path within the object store where the object will be placed and several properties to ensure
 * object integrity, include the expected contentType (e.g. image/png), the expected contentLength (the size of the file in bytes), and the expected
 * MD5 checksum of the file.  It is expected that the CSP BlobStore will reject the upload if the caller changes any of these between the upload
 * request and the actual upload.
 */
@Model
public interface UploadObjectRequest {

  /**
   * Returns the path within the blob store where the object will be uploaded to.
   *
   * @return The path within the blob store where the object will be uploaded to.
   */
  @Model.Property(description = "The path within the blob store where the object will be uploaded to.")
  @Nonnull
  String path();

  /**
   * Returns the expected MIME type of the object.
   *
   * <p>Used to ensure object integrity.
   *
   * @return The expected MIME type of the object.
   */
  @Model.Property(description = "The expected MIME type of the object, used to ensure object integrity.")
  @Nonnull
  String contentType();

  /**
   * Returns the optional expected Content-Encoding of the request.
   *
   * <p>Used to ensure object integrity.
   *
   * @return The expected Content-Encoding of the request.
   */
  @Model.Property(description = "The expected Content-Encoding of the request, used to ensure object integrity.")
  @Nullable
  String contentEncoding();

  /**
   * Returns the expected size of the object in bytes.
   *
   * <p>Used to ensure object integrity.
   *
   * @return The expected size of the object in bytes.
   */
  @Model.Property(description = "The expected size of the object in bytes, used to ensure object integrity.")
  @Nonnull
  Long contentLength();

  /**
   * Returns the expected MD5 checksum of the object, encoded in base64.
   *
   * <p>Used to ensure object integrity.
   *
   * @return The expected MD5 checksum of the object, encoded in base64.
   */
  @Model.Property(description = "The expected MD5 checksum of the object, encoded in base64, used to ensure object integrity.")
  @Nonnull
  String contentMd5();

}
