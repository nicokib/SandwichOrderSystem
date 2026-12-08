package be.sos.config;

import be.sos.mapper.SandwichMapper;
import be.sos.parser.*;
import be.sos.repository.*;
import be.sos.service.*;
import be.sos.utils.CurrentUser;

public final class AppContext {

    private final AppConfig config;
    private final TypeSandwichService typeSandwichService;
    private final SandwichService sandwichService;
    private final CourseService courseService;
    private final SessionService sessionService;
    private final PersonService personService;
    private final OrderService orderService;
    private final CurrentUser currentUser;

    // Constructeur privé : l'instanciation passe obligatoirement par initialize()
    private AppContext(
            AppConfig config,
            TypeSandwichService typeSandwichService,
            SandwichService sandwichService,
            CourseService courseService,
            SessionService sessionService,
            PersonService personService,
            OrderService orderService,
            CurrentUser currentUser) {
        this.config = config;
        this.typeSandwichService = typeSandwichService;
        this.sandwichService = sandwichService;
        this.sessionService = sessionService;
        this.courseService = courseService;
        this.personService = personService;
        this.orderService = orderService;
        this.currentUser = currentUser;
    }

    // Point d'entrée unique pour assembler toute l'application
    public static AppContext initialize() {

        // 1 . Load Config
        AppConfig config = AppConfig.load();

        // 2. Repositories (access to data)
        TypeSandwichFileRepository typeSandwichRepository = new TypeSandwichFileRepository(config.getPathTypeSandwiches());
        SandwichFileRepository sandwichRepository = new SandwichFileRepository(config.getPathSandwiches());
        CourseFileRepository courseRepository = new CourseFileRepository(config.getPathCourses());
        SessionFileRepository sessionRepository = new SessionFileRepository(config.getPathSessions());
        PersonFileRepository personRepository = new PersonFileRepository(config.getPathPersons());
        OrderFileRepository orderRepository = new OrderFileRepository(config.getPathOrders());

        // 2.5 Parsers
        TypeSandwichParser typeSandwichParser = new TypeSandwichParser();
        SandwichRecordParser sandwichParser = new SandwichRecordParser();
        CourseParser courseParser = new CourseParser();
        SessionRecordParser sessionParser = new SessionRecordParser();
        PersonParser personParser = new PersonParser();
        OrderParser orderParser = new OrderParser();


        SandwichMapper sandwichMapper = new SandwichMapper();


        // 3. Services métiers (injection by constructor)
        TypeSandwichService typeSandwichService = new TypeSandwichService(typeSandwichRepository);
        SandwichService sandwichService = new SandwichService(sandwichRepository, typeSandwichRepository);
        CourseService courseService = new CourseService(courseRepository);
        SessionService sessionService = new SessionService(sessionRepository, courseRepository, personRepository);
        PersonService personService = new PersonService(personRepository);
        CurrentUser currentUser = new CurrentUser(sessionService);
        OrderService orderService = new OrderService(orderRepository, currentUser);

        return new AppContext(config,
                typeSandwichService,
                sandwichService,
                courseService,
                sessionService,
                personService,
                orderService,
                currentUser);
    }

    // Getters (aucun setter pour garantir l'immuabilité)
    public AppConfig getConfig() {
        return config;
    }


    public TypeSandwichService getTypeSandwichService() {
        return typeSandwichService;
    }

    public SandwichService getSandwichService() {
        return sandwichService;
    }

    public CourseService getCourseService() {
        return courseService;
    }

    public SessionService getSessionService() {
        return sessionService;
    }

    public PersonService getPersonService() {
        return personService;
    }

    public OrderService getOrderService() {
        return orderService;
    }

    public CurrentUser getCurrentUser() {
        return currentUser;
    }
}