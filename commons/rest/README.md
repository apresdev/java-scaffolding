# REST

Simple library to expose REST APIs with [Javalin](https://javalin.io/), providing a way to expose endpoints via Dagger dependency injection.

NOTE: this is very rudimentary for now, not really ready for use

TODO:

* auth
* automated verification based on OpenAPI spec
* request/response logging
* metrics/tracing integration
* Jetty server configuration
* CORS
* expose metrics / prometheus endpoint that doesn't require dedicated http server
* admin listening port
* config end point
* error/exception handling
* debug data
* add server info headers in responses
* serde should use Serde interface and support more than just JSON available with Javalin
* validator
* crud helper
* see if an annotation processor could convert JAX-RS endpoints into Javalin endpoints
