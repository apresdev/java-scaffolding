package dev.apres.scaffolding.rest;

public record RestStatus(int code, String name) {

  public static final RestStatus OK = new RestStatus(200, "OK");
  public static final RestStatus BAD_REQUEST = new RestStatus(400, "Bad Request");
  public static final RestStatus UNAUTHORIZED = new RestStatus(401, "Unauthorized");
  public static final RestStatus FORBIDDEN = new RestStatus(403, "Forbidden");
  public static final RestStatus NOT_FOUND = new RestStatus(404, "Not Found");
  public static final RestStatus CONFLICT = new RestStatus(409, "Conflict");
  public static final RestStatus INTERNAL_SERVER_ERROR = new RestStatus(500, "Internal Server Error");

}
