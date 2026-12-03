
public class BeanLifecycleAndScopes {

    /*
     * ============================================================
     *              SPRING BEAN LIFECYCLE AND SCOPES
     * ============================================================
     *
     * 1. WHAT IS THE SPRING BEAN LIFECYCLE?
     *
     * The Spring Bean Lifecycle describes the complete journey
     * of a Spring-managed bean inside the Spring IoC container.
     *
     * It begins when Spring creates a bean and continues through
     * dependency injection, initialization, usage, and destruction.
     *
     * A bean generally passes through these stages:
     *
     * 1. Bean definition registration
     * 2. Bean instantiation
     * 3. Dependency injection
     * 4. Aware interface callbacks
     * 5. BeanPostProcessor before initialization
     * 6. Initialization callbacks
     * 7. BeanPostProcessor after initialization
     * 8. Bean is ready for use
     * 9. Destruction callbacks
     *
     * Important:
     *
     * This is a conceptual lifecycle. Actual execution depends on
     * bean scope, lazy initialization, proxying, and container behavior.
     *
     *
     * 2. WHY DO WE NEED THE BEAN LIFECYCLE?
     *
     * Consider a database connection manager.
     *
     * Before the application uses it, we may need to:
     *
     * - Load configuration.
     * - Initialize resources.
     * - Establish connections.
     * - Validate configuration.
     *
     * Before the application shuts down, we may need to:
     *
     * - Close connections.
     * - Release resources.
     * - Stop background tasks.
     *
     * Spring provides lifecycle callbacks so that developers can
     * execute initialization and cleanup logic at appropriate times.
     *
     *
     * 3. BEAN INSTANTIATION
     *
     * Instantiation means creating an object of a class.
     *
     * Example:
     *
     * @Component
     * public class EmployeeService {
     *
     *     public EmployeeService() {
     *         System.out.println("Constructor called");
     *     }
     * }
     *
     * When Spring creates this bean, its constructor is executed.
     *
     * Spring can instantiate beans using:
     *
     * - Constructors.
     * - Factory methods.
     * - FactoryBean implementations.
     *
     * Constructor selection and dependency resolution are handled
     * by the Spring container.
     *
     *
     * 4. DEPENDENCY INJECTION
     *
     * After creating a bean, Spring resolves and injects its
     * required dependencies.
     *
     * Example:
     *
     * @Component
     * public class EmployeeService {
     *
     *     private final EmployeeRepository repository;
     *
     *     public EmployeeService(EmployeeRepository repository) {
     *         this.repository = repository;
     *     }
     * }
     *
     * Spring resolves EmployeeRepository and supplies it to
     * EmployeeService.
     *
     * Constructor injection is generally preferred for required
     * dependencies.
     *
     *
     * 5. AWARE INTERFACES
     *
     * Spring provides Aware interfaces through which a bean can
     * receive references to certain container infrastructure objects.
     *
     * Common examples:
     *
     * BeanNameAware:
     * - Receives the bean name.
     *
     * BeanFactoryAware:
     * - Receives the BeanFactory.
     *
     * ApplicationContextAware:
     * - Receives the ApplicationContext.
     *
     * Example:
     *
     * @Component
     * public class MyBean implements BeanNameAware {
     *
     *     @Override
     *     public void setBeanName(String name) {
     *         System.out.println("Bean name: " + name);
     *     }
     * }
     *
     * Important:
     *
     * Aware callbacks are useful for special infrastructure
     * requirements, but ordinary application beans should generally
     * use dependency injection instead of depending directly
     * on the container.
     *
     *
     * 6. BEANPOSTPROCESSOR
     *
     * BeanPostProcessor is a Spring extension interface.
     *
     * It allows developers and frameworks to process bean instances
     * before and after initialization callbacks.
     *
     * Important methods:
     *
     * postProcessBeforeInitialization()
     *
     * postProcessAfterInitialization()
     *
     * Conceptual flow:
     *
     * Bean created
     *      |
     *      v
     * Dependencies injected
     *      |
     *      v
     * Aware callbacks
     *      |
     *      v
     * Before initialization processing
     *      |
     *      v
     * Initialization callbacks
     *      |
     *      v
     * After initialization processing
     *      |
     *      v
     * Bean ready for use
     *
     * Example:
     *
     * public class MyBeanPostProcessor implements BeanPostProcessor {
     *
     *     @Override
     *     public Object postProcessBeforeInitialization(
     *             Object bean, String beanName) {
     *
     *         System.out.println("Before: " + beanName);
     *         return bean;
     *     }
     *
     *     @Override
     *     public Object postProcessAfterInitialization(
     *             Object bean, String beanName) {
     *
     *         System.out.println("After: " + beanName);
     *         return bean;
     *     }
     * }
     *
     * Returning the bean allows processing to continue.
     * A processor may also return a wrapper or proxy.
     *
     *
     * 7. INITIALIZATION CALLBACKS
     *
     * Spring provides multiple ways to execute initialization
     * logic after dependency injection.
     *
     * Three commonly used approaches:
     *
     * 1. @PostConstruct
     * 2. InitializingBean
     * 3. Custom initMethod
     *
     *
     * A. @PostConstruct
     *
     * @PostConstruct is a Jakarta annotation.
     *
     * It marks a method that should execute during bean
     * initialization.
     *
     * Example:
     *
     * @Component
     * public class EmployeeService {
     *
     *     @PostConstruct
     *     public void initialize() {
     *         System.out.println("Initialization completed");
     *     }
     * }
     *
     * It is commonly preferred for simple initialization logic.
     *
     *
     * B. INITIALIZINGBEAN
     *
     * InitializingBean is a Spring interface.
     *
     * It defines:
     *
     * afterPropertiesSet()
     *
     * Example:
     *
     * @Component
     * public class EmployeeService implements InitializingBean {
     *
     *     @Override
     *     public void afterPropertiesSet() {
     *         System.out.println("Bean initialized");
     *     }
     * }
     *
     * This callback executes after the bean's properties have
     * been populated.
     *
     *
     * C. CUSTOM INITMETHOD
     *
     * We can specify an initialization method using @Bean.
     *
     * Example:
     *
     * @Configuration
     * public class AppConfig {
     *
     *     @Bean(initMethod = "initialize")
     *     public MyService myService() {
     *         return new MyService();
     *     }
     * }
     *
     * public class MyService {
     *
     *     public void initialize() {
     *         System.out.println("Custom initialization");
     *     }
     * }
     *
     *
     * 8. INITIALIZATION CALLBACK ORDER
     *
     * For a normal Spring bean, the initialization sequence is:
     *
     * 1. Constructor executes.
     * 2. Dependencies are injected.
     * 3. Aware callbacks execute where applicable.
     * 4. BeanPostProcessor before-initialization callbacks execute.
     * 5. @PostConstruct executes.
     * 6. InitializingBean.afterPropertiesSet() executes.
     * 7. Custom initMethod executes.
     * 8. BeanPostProcessor after-initialization callbacks execute.
     *
     * Important:
     *
     * @PostConstruct, InitializingBean, and initMethod are
     * alternative callback mechanisms. A bean can use more than
     * one, and they execute in the order described above.
     *
     *
     * 9. DESTRUCTION CALLBACKS
     *
     * Destruction callbacks execute when the Spring container
     * destroys a managed bean.
     *
     * Three commonly used approaches:
     *
     * 1. @PreDestroy
     * 2. DisposableBean
     * 3. Custom destroyMethod
     *
     *
     * A. @PreDestroy
     *
     * @PreDestroy marks a method that should execute before
     * the bean is destroyed.
     *
     * Example:
     *
     * @Component
     * public class DatabaseManager {
     *
     *     @PreDestroy
     *     public void cleanup() {
     *         System.out.println("Cleaning up resources");
     *     }
     * }
     *
     *
     * B. DISPOSABLEBEAN
     *
     * DisposableBean is a Spring interface.
     *
     * It defines:
     *
     * destroy()
     *
     * Example:
     *
     * @Component
     * public class DatabaseManager implements DisposableBean {
     *
     *     @Override
     *     public void destroy() {
     *         System.out.println("Destroy callback executed");
     *     }
     * }
     *
     *
     * C. CUSTOM DESTROYMETHOD
     *
     * Example:
     *
     * @Configuration
     * public class AppConfig {
     *
     *     @Bean(destroyMethod = "cleanup")
     *     public MyResource myResource() {
     *         return new MyResource();
     *     }
     * }
     *
     * public class MyResource {
     *
     *     public void cleanup() {
     *         System.out.println("Custom cleanup");
     *     }
     * }
     *
     *
     * 10. DESTRUCTION CALLBACK ORDER
     *
     * For a normal managed bean, the destruction callbacks
     * execute in this order:
     *
     * 1. @PreDestroy
     * 2. DisposableBean.destroy()
     * 3. Custom destroyMethod
     *
     * Important:
     *
     * Destruction callbacks are normally invoked when the
     * ApplicationContext is closed.
     *
     * The JVM terminating unexpectedly does not guarantee
     * that these callbacks will execute.
     *
     *
     * 11. WHAT ARE SPRING BEAN SCOPES?
     *
     * Bean scope defines the lifecycle and visibility of a
     * Spring-managed bean.
     *
     * It determines how Spring creates and manages instances
     * of a particular bean.
     *
     * Spring supports several scopes.
     *
     * The main scopes are:
     *
     * 1. Singleton
     * 2. Prototype
     * 3. Request
     * 4. Session
     * 5. Application
     * 6. WebSocket
     *
     *
     * 12. SINGLETON SCOPE
     *
     * Singleton is the default Spring bean scope.
     *
     * Spring creates one bean instance per bean definition
     * per ApplicationContext.
     *
     * Example:
     *
     * @Component
     * @Scope("singleton")
     * public class EmployeeService {
     * }
     *
     * Or simply:
     *
     * @Component
     * public class EmployeeService {
     * }
     *
     * Because singleton is the default scope.
     *
     * If multiple components request the same singleton bean,
     * they normally receive the same instance from that context.
     *
     * Important:
     *
     * Spring singleton is not identical to the traditional
     * Gang of Four Singleton design pattern.
     *
     * The Spring singleton is scoped to a bean definition
     * inside an individual container.
     *
     *
     * 13. PROTOTYPE SCOPE
     *
     * Prototype scope creates a new bean instance each time
     * the container is asked to resolve that bean.
     *
     * Example:
     *
     * @Component
     * @Scope("prototype")
     * public class ReportGenerator {
     * }
     *
     * Each separate lookup normally returns a new instance.
     *
     * Example:
     *
     * ReportGenerator first =
     *     context.getBean(ReportGenerator.class);
     *
     * ReportGenerator second =
     *     context.getBean(ReportGenerator.class);
     *
     * first and second are different objects.
     *
     * Important:
     *
     * Spring manages prototype creation and initialization,
     * but it does not manage the complete destruction lifecycle
     * of prototype beans.
     *
     * The application is responsible for cleaning up resources
     * held by prototype instances when necessary.
     *
     *
     * 14. SINGLETON VS PROTOTYPE
     *
     * Singleton:
     *
     * - One instance per bean definition per container.
     * - Default scope.
     * - Shared among consumers.
     * - Suitable for stateless service objects.
     *
     * Prototype:
     *
     * - New instance for each container lookup.
     * - Not the default scope.
     * - Suitable when a separate object instance is required.
     * - Destruction is not automatically managed by Spring.
     *
     * Important:
     *
     * Prototype does not mean one new instance for every method call.
     * It means a new instance when the container resolves the bean.
     *
     *
     * 15. REQUEST SCOPE
     *
     * Request scope creates one bean instance for each HTTP request.
     *
     * Example:
     *
     * @Component
     * @RequestScope
     * public class RequestData {
     * }
     *
     * If two different HTTP requests access the bean, they
     * receive different instances.
     *
     * Common use cases:
     *
     * - Request-specific information.
     * - Request metadata.
     * - Temporary request processing state.
     *
     * Request scope requires a web-aware Spring application context.
     *
     *
     * 16. SESSION SCOPE
     *
     * Session scope creates one bean instance for each HTTP session.
     *
     * Example:
     *
     * @Component
     * @SessionScope
     * public class UserSessionData {
     * }
     *
     * The same session normally accesses the same bean instance.
     *
     * Different sessions receive different instances.
     *
     * Common use cases:
     *
     * - Session-specific state.
     * - Temporary user workflow information.
     *
     * Avoid storing sensitive or large amounts of information
     * in session-scoped beans without considering security,
     * memory, and distributed deployment implications.
     *
     *
     * 17. APPLICATION SCOPE
     *
     * Application scope creates one bean instance per ServletContext.
     *
     * Example:
     *
     * @Component
     * @ApplicationScope
     * public class ApplicationData {
     * }
     *
     * It is shared across the web application within that
     * ServletContext.
     *
     * It is different from Spring singleton scope:
     *
     * Singleton:
     * - One instance per bean definition per ApplicationContext.
     *
     * Application:
     * - One instance per ServletContext.
     *
     *
     * 18. WEBSOCKET SCOPE
     *
     * WebSocket scope creates a bean instance for a WebSocket session.
     *
     * Example:
     *
     * @Component
     * @Scope("websocket")
     * public class WebSocketSessionData {
     * }
     *
     * It is useful when data must be associated with an individual
     * WebSocket connection.
     *
     * WebSocket scope requires appropriate WebSocket infrastructure.
     *
     *
     * 19. COMPARISON OF SPRING BEAN SCOPES
     *
     * Singleton:
     * - One instance per bean definition per container.
     *
     * Prototype:
     * - New instance per container lookup.
     *
     * Request:
     * - One instance per HTTP request.
     *
     * Session:
     * - One instance per HTTP session.
     *
     * Application:
     * - One instance per ServletContext.
     *
     * WebSocket:
     * - One instance per WebSocket session.
     *
     * Important:
     *
     * Request, session, application, and WebSocket scopes are
     * web-related scopes.
     *
     *
     * 20. SINGLETON BEANS AND THREAD SAFETY
     *
     * Singleton beans are shared by multiple requests and threads.
     *
     * Consider:
     *
     * @Service
     * public class CounterService {
     *
     *     private int count = 0;
     *
     *     public int increment() {
     *         return ++count;
     *     }
     * }
     *
     * Multiple threads may call increment() at the same time.
     *
     * The operation is not thread-safe.
     *
     * Possible problems:
     *
     * - Race conditions.
     * - Lost updates.
     * - Inconsistent values.
     *
     * Best practice:
     *
     * Keep service beans stateless whenever possible.
     *
     * Prefer local method variables instead of mutable shared
     * instance fields for request-specific data.
     *
     * If shared mutable state is required, use appropriate
     * concurrency controls or thread-safe data structures.
     *
     *
     * 21. PROTOTYPE BEAN INJECTED INTO SINGLETON BEAN
     *
     * Consider:
     *
     * @Component
     * @Scope("prototype")
     * public class Task {
     * }
     *
     * @Component
     * public class TaskManager {
     *
     *     private final Task task;
     *
     *     public TaskManager(Task task) {
     *         this.task = task;
     *     }
     * }
     *
     * TaskManager is a singleton by default.
     *
     * During TaskManager creation, Spring resolves Task once
     * and injects that instance.
     *
     * Therefore, repeated calls to TaskManager do not
     * automatically create a new Task instance.
     *
     * The prototype dependency is effectively captured by
     * the singleton at its creation time.
     *
     *
     * 22. SOLVING THE SINGLETON-PROTOTYPE DEPENDENCY PROBLEM
     *
     * We can use ObjectProvider.
     *
     * Example:
     *
     * @Component
     * @Scope("prototype")
     * public class Task {
     * }
     *
     * @Component
     * public class TaskManager {
     *
     *     private final ObjectProvider<Task> taskProvider;
     *
     *     public TaskManager(ObjectProvider<Task> taskProvider) {
     *         this.taskProvider = taskProvider;
     *     }
     *
     *     public void execute() {
     *         Task task = taskProvider.getObject();
     *     }
     * }
     *
     * Each getObject() call resolves the prototype bean again.
     *
     * Other possible approaches include:
     *
     * - ObjectFactory.
     * - Provider.
     * - Lookup method injection.
     * - Scoped proxies, where appropriate.
     *
     *
     * 23. SCOPED PROXIES
     *
     * A scoped proxy allows a bean with a shorter web scope
     * to be injected into a bean with a longer scope.
     *
     * Example:
     *
     * @Component
     * @RequestScope
     * public class RequestData {
     * }
     *
     * @Service
     * public class EmployeeService {
     *
     *     private final RequestData requestData;
     *
     *     public EmployeeService(RequestData requestData) {
     *         this.requestData = requestData;
     *     }
     * }
     *
     * Spring uses a proxy so that the correct request-scoped
     * instance is resolved when the target is accessed.
     *
     * A proxy is an object that controls or delegates access
     * to another object.
     *
     * Important:
     *
     * Scoped proxies are useful for injecting request or session
     * scoped dependencies into longer-lived beans.
     *
     *
     * 24. LAZY INITIALIZATION
     *
     * By default, singleton beans are generally created eagerly
     * during ApplicationContext startup.
     *
     * Lazy initialization delays bean creation until it is needed.
     *
     * Example:
     *
     * @Component
     * @Lazy
     * public class ReportService {
     * }
     *
     * Or:
     *
     * @Bean
     * @Lazy
     * public ReportService reportService() {
     *     return new ReportService();
     * }
     *
     * Benefits:
     *
     * - May reduce startup work.
     * - Avoids creating unused beans immediately.
     *
     * Limitations:
     *
     * - First access may take longer.
     * - Some configuration errors appear later.
     *
     * Lazy initialization does not change the bean's scope.
     *
     *
     * 25. CIRCULAR DEPENDENCIES AND LIFECYCLE
     *
     * A circular dependency occurs when two or more beans
     * depend on one another.
     *
     * Example:
     *
     * EmployeeService depends on EmployeeManager.
     *
     * EmployeeManager depends on EmployeeService.
     *
     * This creates a dependency cycle.
     *
     * Constructor-based circular dependencies cannot be resolved
     * through normal constructor instantiation.
     *
     * Spring commonly reports:
     *
     * BeanCurrentlyInCreationException
     *
     * Best solution:
     *
     * - Redesign the dependency relationship.
     * - Extract shared logic into another service.
     * - Use event-based communication when appropriate.
     *
     * Do not use lazy injection simply to hide a poor dependency design.
     *
     *
     * 26. BEANFACTORYPOSTPROCESSOR VS BEANPOSTPROCESSOR
     *
     * BeanFactoryPostProcessor:
     *
     * - Works with bean definitions and bean factory metadata.
     * - Executes before normal bean instantiation is completed.
     * - Can modify bean definitions.
     *
     * BeanPostProcessor:
     *
     * - Works with bean instances.
     * - Processes objects before and after initialization callbacks.
     * - Can wrap beans with proxies.
     *
     * Remember:
     *
     * BeanFactoryPostProcessor = Bean definitions.
     *
     * BeanPostProcessor = Bean instances.
     *
     *
     * 27. COMMON LIFECYCLE MISTAKES
     *
     * Mistake 1:
     * Thinking @PostConstruct runs before dependency injection.
     *
     * Correction:
     * It runs after dependency injection and before normal
     * post-initialization processing.
     *
     * Mistake 2:
     * Assuming prototype destruction callbacks are automatically
     * managed by Spring.
     *
     * Correction:
     * Spring does not manage the complete destruction lifecycle
     * of prototype beans.
     *
     * Mistake 3:
     * Assuming singleton means thread-safe.
     *
     * Correction:
     * Singleton controls instance creation, not thread safety.
     *
     * Mistake 4:
     * Assuming prototype means a new object for every method call.
     *
     * Correction:
     * A new object is created when the container resolves the bean.
     *
     * Mistake 5:
     * Using mutable instance fields for request-specific state
     * inside singleton services.
     *
     * Correction:
     * Keep shared singleton services stateless whenever possible.
     *
     * Mistake 6:
     * Assuming destruction callbacks always execute when the JVM
     * terminates.
     *
     * Correction:
     * They require proper container shutdown.
     *
     *
     * 28. REAL-WORLD BACKEND SCENARIOS
     *
     * SCENARIO 1: DATABASE CONNECTION MANAGER
     *
     * A database connection manager is generally a long-lived
     * infrastructure component.
     *
     * Singleton scope is appropriate for many such managed
     * infrastructure components, although actual connection
     * pooling is normally handled by a dedicated DataSource.
     *
     *
     * SCENARIO 2: REQUEST-SPECIFIC INFORMATION
     *
     * A request-scoped bean can hold information associated
     * with one HTTP request.
     *
     * Example:
     * Request correlation metadata.
     *
     *
     * SCENARIO 3: USER SESSION INFORMATION
     *
     * Session scope can hold temporary information associated
     * with an HTTP session.
     *
     *
     * SCENARIO 4: REPORT GENERATION
     *
     * A prototype bean can be useful when a separate stateful
     * object is required for each independently resolved task.
     *
     *
     * SCENARIO 5: CLEANING UP RESOURCES
     *
     * @PreDestroy can release resources when the application
     * context shuts down.
     *
     *
     * 29. INTERVIEW QUESTIONS
     *
     * BASIC:
     *
     * 1. What is the Spring Bean Lifecycle?
     * 2. What is bean instantiation?
     * 3. What is dependency injection?
     * 4. What is @PostConstruct?
     * 5. What is @PreDestroy?
     * 6. What is the default Spring bean scope?
     * 7. What is singleton scope?
     * 8. What is prototype scope?
     *
     * INTERMEDIATE:
     *
     * 9. Explain the Spring Bean Lifecycle step by step.
     * 10. What is BeanPostProcessor?
     * 11. What is InitializingBean?
     * 12. What is DisposableBean?
     * 13. What is the difference between singleton and prototype?
     * 14. What are request and session scopes?
     * 15. What is lazy initialization?
     * 16. Why are singleton beans not automatically thread-safe?
     *
     * ADVANCED:
     *
     * 17. Explain the order of initialization callbacks.
     * 18. Explain the order of destruction callbacks.
     * 19. What happens when a prototype bean is injected into
     *     a singleton bean?
     * 20. How does ObjectProvider solve that problem?
     * 21. What is a scoped proxy?
     * 22. What is the difference between BeanFactoryPostProcessor
     *     and BeanPostProcessor?
     * 23. Why are constructor circular dependencies problematic?
     * 24. What happens to prototype beans during container shutdown?
     *
     *
     * 30. PRACTICE EXERCISES
     *
     * Exercise 1:
     * Create a Spring bean with a constructor and @PostConstruct.
     *
     * Exercise 2:
     * Implement InitializingBean.
     *
     * Exercise 3:
     * Define a custom initMethod using @Bean.
     *
     * Exercise 4:
     * Implement @PreDestroy and observe the callback during
     * application shutdown.
     *
     * Exercise 5:
     * Compare singleton and prototype instances using object
     * identity.
     *
     * Exercise 6:
     * Inject a prototype bean into a singleton bean and observe
     * the behavior.
     *
     * Exercise 7:
     * Use ObjectProvider to obtain a new prototype instance.
     *
     * Exercise 8:
     * Create a request-scoped bean in a web application.
     *
     * Exercise 9:
     * Create a BeanPostProcessor and observe its callback order.
     *
     * Exercise 10:
     * Investigate a circular dependency and redesign it.
     *
     *
     * 31. QUICK REVISION
     *
     * - Bean lifecycle describes creation, initialization,
     *   usage, and destruction.
     * - Instantiation creates the object.
     * - Dependency injection supplies required dependencies.
     * - Aware interfaces expose selected container infrastructure.
     * - BeanPostProcessor processes bean instances.
     * - @PostConstruct is an initialization callback.
     * - InitializingBean defines afterPropertiesSet().
     * - initMethod provides a custom initialization callback.
     * - @PreDestroy is a destruction callback.
     * - DisposableBean defines destroy().
     * - Singleton is the default scope.
     * - Prototype creates a new instance for each container lookup.
     * - Request scope creates one instance per HTTP request.
     * - Session scope creates one instance per HTTP session.
     * - Application scope is per ServletContext.
     * - WebSocket scope is per WebSocket session.
     * - Singleton does not mean thread-safe.
     * - ObjectProvider can resolve prototype beans on demand.
     * - Scoped proxies help inject shorter-lived web-scoped beans.
     * - Lazy initialization delays bean creation.
     *
     * ============================================================
     *                    END OF NOTES
     * ============================================================
     */

    public static void main(String[] args) {
        System.out.println("Spring Bean Lifecycle and Scopes - Learning Notes");
    }

}
