# Blob Stores

## AWS S3

[API](https://docs.aws.amazon.com/AmazonS3/latest/API/Type_API_Reference.html)

## Azure Blob Storage

[API](https://learn.microsoft.com/en-us/rest/api/storageservices/blob-service-rest-api)

## GCP Cloud Storage

[API](https://cloud.google.com/storage/docs/apis)

# Blob Store Features

---

## Prepare Upload

This creates a time-bound upload endpoint that allows user agents to upload objects directly into the underlying CSP BlobStore. This is useful as it
allows user agents to bypass the API backend when uploading files while still allow the API backend to authorize uploads.

### AWS

This is supported via the pre-signed URLs:

- [Sharing objects with presigned URLs](https://docs.aws.amazon.com/AmazonS3/latest/userguide/ShareObjectPreSignedURL.html)

### Azure

This is supported via the shared access signature (SAS):

- [Shared Access Signature (SAS)](https://learn.microsoft.com/en-us/rest/api/storageservices/delegate-access-with-shared-access-signature)
- [Blob Storage Example](https://learn.microsoft.com/en-us/rest/api/storageservices/service-sas-examples#blob-examples)

### GCP

This is supported via signed URLs:

- [Signed URLs](https://cloud.google.com/storage/docs/access-control/signed-urls)

---

## List Objects

This allows you to list the object metadata within the underlying CSP Blob Store.

### AWS

The following meta-data is supported by AWS:

- path
- eTag
- size
- lastModified

### Azure

The following meta-data is supported by Azure:

- path
- eTag
- size
- lastModified

### GCP

The following meta-data is supported by GCP:

- path
- eTag
- size
- lastModified
