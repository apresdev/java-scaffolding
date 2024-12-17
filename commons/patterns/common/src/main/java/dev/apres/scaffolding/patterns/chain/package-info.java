/**
 * <h1>Chain of Responsibility Design Pattern</h1>
 *
 * <h2>What is the Chain of Responsibility Design Pattern?</h2>
 *
 * <p>Chain of Responsibility Pattern or Chain of Responsibility Method is a Behavioral Design Pattern, which allows an object to send a request to
 * other objects without knowing who is going to handle it.
 *
 * <ul>
 *   <li>
 *     This pattern is frequently used in the chain of multiple objects, where each object either handles the request and/or passes it on to the next
 *     object in the chain.
 *   </li>
 *   <li>
 *     This pattern encourages loose coupling between sender and receiver, providing freedom in handling the request.
 *   </li>
 * </ul>
 *
 * <h2>Characteristics of the Chain of Responsibility Design Pattern</h2>
 *
 * <p>Below are the main characteristics of chain of responsibility design pattern:
 * <ul>
 *   <li>
 *     <b>Loose Coupling</b>: This means the sender of a request does not need to know which specific object will handle it. Similarly, the handler
 *     does not need to understand how the requests are sent. This keeps the components separate and flexible.
 *   </li>
 *   <li>
 *     <b>Dynamic Chain</b>: While the program is running, changing the chain is simple. This makes your code incredibly flexible because you may
 *     add or delete handlers without changing the main body of the code.
 *   </li>
 *   <li>
 *     <b>Single Responsibility Principle</b>: Each handler in the chain has one job: either to handle the request. This keeps the code organized
 *     and focused, making it easier to manage.
 *   </li>
 *   <li>
 *     <b>Sequential Order</b>: Requests move through the chain one at a time. Each handler gets a chance to process the request in a specific
 *     order, ensuring consistency.
 *   </li>
 *   <li>
 *     <b>Fallback Mechanism</b>: If a request isn’t handled by any of the handlers, the chain can include a fallback option. This means there’s a
 *     default way to deal with requests that don’t fit anywhere else.
 *   </li>
 * </ul>
 *
 * <h2>Components of the Chain of Responsibility Design Pattern</h2>
 *
 * <p>The Chain of Responsibility Pattern consists of the following key components:
 * <ul>
 *   <li>
 *     <b>Handler Interface or Abstract Class</b>: This is the base class that defines the interface for handling requests and, in many cases, for
 *     chaining to the next handler in the sequence.
 *   </li>
 *   <li>
 *     <b>Concrete Handlers</b>: These are the classes that implement how the requests are going to be handled. They can handle the request or pass
 *     it to the next handler in the chain if it is unable to handle that request.
 *   </li>
 *   <li>
 *     <b>Client</b>: The request is sent by the client, who then forwards it to the chain’s first handler. Which handler will finally handle the
 *     request is unknown to the client.
 *   </li>
 * </ul>
 */
package dev.apres.scaffolding.patterns.chain;
