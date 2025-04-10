package dev.apres.scaffolding.blob;

import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dev.apres.scaffolding.io.InputStreamSupplier;
import dev.apres.scaffolding.lifecycle.Terminable;

/**
 * The BlobStoreConnector provides a generic interface for Binary Large Object (Blob) storage solutions.  Common examples of BlobStores include AWS'
 * Simple Storage Service (S3), the Azure Blob Storage service, and the GCP Cloud Storage service.
 */
public interface BlobStoreConnector extends Terminable {

  /**
   * Requests permission to upload an object to a BlobStore.
   *
   * <p>It is expected that any decision-making about whether the request is rejected due to the contents of the request (i.e. only allow images,
   * only allow files under a given size, etc.) is handled outside the BlobStore (i.e. within a web controller or other policy enforcement point).
   *
   * @param request The information defining the object that will be uploaded.
   * @return The prepared upload endpoint (includes the HTTP method and URL where the object can be uploaded).
   */
  @Nonnull
  PreparedUploadEndpoint prepareUpload(@Nonnull UploadObjectRequest request);

  /**
   * Deletes an object in the BlobStore at the given path.
   *
   * @param path The path to the object to delete.
   */
  void deleteObject(@Nonnull String path);

  /**
   * Puts an object in the BlobStore at the given path.
   *
   * @param path The path to the object to store.
   * @param content The content of the object to store.
   * @param contentType The content type of the object to store.
   */
  void putObject(@Nonnull String path, @Nonnull InputStreamSupplier content, @Nonnull String contentType);

  /**
   * Lists the objects in a given path within the Blob Store.
   *
   * @param path The path to the collection of objects to list.
   * @param after Where you want the blob store to start listing from. Starts listing after this specified key. After can be any key in the
   *     bucket.
   * @return The stream of object metadata representing the objects in the blob store.
   */
  @Nonnull
  Stream<ObjectMetadata> listObjects(@Nonnull String path, @Nullable String after);

}
