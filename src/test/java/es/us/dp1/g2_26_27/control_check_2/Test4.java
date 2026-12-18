package es.us.dp1.g2_26_27.control_check_2;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.core.ResolvableType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.us.dp1.g2_26_27.control_check_2.booking.Classroom;
import es.us.dp1.g2_26_27.control_check_2.booking.ClassroomController;
import es.us.dp1.g2_26_27.control_check_2.booking.ClassroomRepository;
import es.us.dp1.g2_26_27.control_check_2.booking.RoomBooking;
import es.us.dp1.g2_26_27.control_check_2.booking.RoomBookingRepository;
import es.us.dp1.g2_26_27.control_check_2.course.ChessCourse;
import es.us.dp1.g2_26_27.control_check_2.user.SchoolMember;
import jakarta.persistence.Entity;

/**
 * Test of exercise 4: agenda of a classroom exposed by the API with a structure
 * different from the one of the model. The repositories of the classrooms and the
 * bookings are mocked, so the test only depends on the endpoint, the response it
 * declares and the JSON it returns.
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
public class Test4 extends ReflexiveTest {

    private static final String URL = "/api/v1/classrooms";
    private static final String AGENDA_PATTERN = "/api/v1/classrooms/{id}/agenda";
    private static final Set<String> AGENDA_FIELDS = Set.of("classroom", "capacity", "bookings", "bookedHours");
    private static final Set<String> BOOKING_FIELDS = Set.of("start", "end", "teacher", "course");
    private static final String APP_PACKAGE = "es.us.dp1.g2_26_27.control_check_2.";
    private static final List<Class<?>> GENERIC_RESPONSES = List.of(Map.class, Collection.class, CharSequence.class,
            JsonNode.class, Optional.class);

    @Autowired
    private WebApplicationContext context;

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private RequestMappingHandlerMapping handlerMapping;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ClassroomRepository classroomRepository;

    @MockitoBean
    private RoomBookingRepository roomBookingRepository;

    private MockMvc mockMvc;

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity()).build();

        SchoolMember teacher1 = member(4, "teacher1");
        SchoolMember teacher2 = member(5, "teacher2");
        ChessCourse openings = course(1, "Openings for beginners");
        ChessCourse endgames = course(2, "Endgame technique");

        // Classroom 1: the example of the statement (unsorted, with a cancelled booking)
        Classroom capablanca = classroom(1, "Capablanca", 12);
        when(classroomRepository.findById(1)).thenReturn(Optional.of(capablanca));
        when(roomBookingRepository.findByClassroom(capablanca)).thenReturn(List.of(
                booking(1, capablanca, "2026-12-14T10:00", "2026-12-14T12:00", false, teacher1, openings),
                booking(2, capablanca, "2026-12-14T17:00", "2026-12-14T18:30", true, teacher2, endgames),
                booking(3, capablanca, "2026-12-15T16:00", "2026-12-15T19:30", false, teacher2, null),
                booking(4, capablanca, "2026-12-12T09:00", "2026-12-12T10:00", false, teacher1, openings)));

        // Classroom 6: no cancelled bookings, already sorted
        Classroom tal = classroom(6, "Tal", 6);
        when(classroomRepository.findById(6)).thenReturn(Optional.of(tal));
        when(roomBookingRepository.findByClassroom(tal)).thenReturn(List.of(
                booking(10, tal, "2027-01-11T10:00", "2027-01-11T11:30", false, teacher2, endgames),
                booking(11, tal, "2027-01-11T16:00", "2027-01-11T18:00", false, teacher1, null)));

        // Classroom 7: no bookings at all
        Classroom polgar = classroom(7, "Polgar", 20);
        when(classroomRepository.findById(7)).thenReturn(Optional.of(polgar));
        when(roomBookingRepository.findByClassroom(polgar)).thenReturn(List.of());

        when(classroomRepository.findById(474629)).thenReturn(Optional.empty());
    }

    @Test
    @WithMockUser(username = "teacher1", authorities = { "PLAYER" })
    public void test4ReturnsTheClassroomAndItsBookings() throws Exception {
        findAgendaHandler();
        mockMvc.perform(get(URL + "/6/agenda"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.classroom").value("Tal"))
                .andExpect(jsonPath("$.capacity").value(6))
                .andExpect(jsonPath("$.bookings", hasSize(2)))
                .andExpect(jsonPath("$.bookings[*].start",
                        containsInAnyOrder("2027-01-11T10:00:00", "2027-01-11T16:00:00")))
                .andExpect(jsonPath("$.bookings[*].end",
                        containsInAnyOrder("2027-01-11T11:30:00", "2027-01-11T18:00:00")))
                .andExpect(jsonPath("$.bookings[*].teacher", containsInAnyOrder("teacher2", "teacher1")))
                .andExpect(jsonPath("$.bookings[*].course", containsInAnyOrder("Endgame technique", null)));
    }

    @Test
    @WithMockUser(username = "teacher1", authorities = { "PLAYER" })
    public void test4DoesNotExposeTheStructureOfTheModel() throws Exception {
        findAgendaHandler();
        String json = mockMvc.perform(get(URL + "/6/agenda"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").doesNotExist())
                .andExpect(jsonPath("$.hourlyRate").doesNotExist())
                .andExpect(jsonPath("$.bookings[0].id").doesNotExist())
                .andExpect(jsonPath("$.bookings[0].teacher.id").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        Map<String, Object> body = objectMapper.readValue(json, new TypeReference<Map<String, Object>>() { });
        assertEquals(AGENDA_FIELDS, body.keySet(), "The agenda must contain exactly the attributes " + AGENDA_FIELDS);
        assertInstanceOf(String.class, body.get("classroom"), "The classroom must be exposed as its name");
        for (Object booking : (List<?>) body.get("bookings")) {
            assertInstanceOf(Map.class, booking, "Each booking must be a JSON object");
            Map<?, ?> fields = (Map<?, ?>) booking;
            assertEquals(BOOKING_FIELDS, fields.keySet(),
                    "Each booking of the agenda must contain exactly the attributes " + BOOKING_FIELDS);
            assertInstanceOf(String.class, fields.get("teacher"), "The teacher must be exposed as its username");
        }
    }

    @Test
    @WithMockUser(username = "teacher1", authorities = { "PLAYER" })
    public void test4ExcludesCancelledBookingsAndSortsByStart() throws Exception {
        findAgendaHandler();
        mockMvc.perform(get(URL + "/1/agenda"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bookings", hasSize(3)))
                .andExpect(jsonPath("$.bookings[0].start").value("2026-12-12T09:00:00"))
                .andExpect(jsonPath("$.bookings[1].start").value("2026-12-14T10:00:00"))
                .andExpect(jsonPath("$.bookings[2].start").value("2026-12-15T16:00:00"))
                .andExpect(jsonPath("$.bookings[2].teacher").value("teacher2"));
    }

    @Test
    @WithMockUser(username = "teacher1", authorities = { "PLAYER" })
    public void test4ComputesTheBookedHours() throws Exception {
        findAgendaHandler();
        mockMvc.perform(get(URL + "/6/agenda")).andExpect(status().isOk())
                .andExpect(jsonPath("$.bookedHours").value(3.5));
        mockMvc.perform(get(URL + "/7/agenda")).andExpect(status().isOk())
                .andExpect(jsonPath("$.bookedHours").value(0.0))
                .andExpect(jsonPath("$.bookings", hasSize(0)));
    }

    @Test
    public void test4ResponseTypeDoesNotReferenceEntities() throws Exception {
        Class<?> type = responseType(findAgendaHandler());
        assertFalse(type.isAnnotationPresent(Entity.class), "The endpoint must not return an entity");
        for (Class<?> generic : GENERIC_RESPONSES)
            assertFalse(generic.isAssignableFrom(type), "The endpoint must declare a specific response type, not a "
                    + generic.getSimpleName() + " built by hand");
        checkNoEntities(type, new HashSet<>());
    }

    @Test
    @WithMockUser(username = "teacher1", authorities = { "PLAYER" })
    public void test4EndpointDeclaresItsResponseTypeOrNotFound() throws Exception {
        HandlerMethod handler = findAgendaHandler();
        assertEquals(ClassroomController.class, handler.getBeanType(),
                "The endpoint must be implemented in ClassroomController");
        Class<?> type = responseType(handler);
        assertTrue(type.getName().startsWith(APP_PACKAGE),
                "The endpoint must declare as its response type a class of the application, not " + type.getName());
        mockMvc.perform(get(URL + "/474629/agenda")).andExpect(status().isNotFound());
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    /**
     * No attribute of the type (nor of the classes of the application it uses, such
     * as the type of the elements of a list) references an entity or a generic
     * structure built by hand.
     */
    private void checkNoEntities(Class<?> type, Set<Class<?>> visited) {
        if (!visited.add(type))
            return;
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass())
            for (Field field : c.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(field.getModifiers()))
                    continue;
                for (Class<?> t : typesOf(field.getGenericType())) {
                    assertFalse(t.isAnnotationPresent(Entity.class), "The attribute " + field.getName() + " of "
                            + c.getSimpleName() + " must not reference the entity " + t.getSimpleName());
                    assertFalse(Map.class.isAssignableFrom(t) || JsonNode.class.isAssignableFrom(t),
                            "The attribute " + field.getName() + " of " + c.getSimpleName()
                                    + " must not be a generic structure built by hand");
                    if (t.getName().startsWith(APP_PACKAGE) && !t.isEnum())
                        checkNoEntities(t, visited);
                }
            }
    }

    private List<Class<?>> typesOf(Type type) {
        List<Class<?>> result = new ArrayList<>();
        if (type instanceof Class<?> c)
            result.add(c.isArray() ? c.getComponentType() : c);
        else if (type instanceof ParameterizedType p) {
            result.add((Class<?>) p.getRawType());
            for (Type arg : p.getActualTypeArguments())
                result.addAll(typesOf(arg));
        }
        return result;
    }

    /** The response type declared by the handler (the body type when it returns a ResponseEntity). */
    private Class<?> responseType(HandlerMethod handler) {
        ResolvableType returnType = ResolvableType.forMethodReturnType(handler.getMethod());
        if (ResponseEntity.class.equals(returnType.resolve()))
            returnType = returnType.getGeneric(0);
        Class<?> type = returnType.resolve();
        if (type == null || type == Object.class || type == Void.class || type == void.class)
            fail("The endpoint must declare the type of the agenda it returns, not " + returnType);
        return type;
    }

    private HandlerMethod findAgendaHandler() {
        for (Map.Entry<RequestMappingInfo, HandlerMethod> entry : handlerMapping.getHandlerMethods().entrySet()) {
            RequestMappingInfo info = entry.getKey();
            boolean isGet = info.getMethodsCondition().getMethods().isEmpty()
                    || info.getMethodsCondition().getMethods().stream().anyMatch(m -> m.name().equals("GET"));
            boolean matchesPath = info.getPatternValues().stream()
                    .map(p -> p.replaceAll("\\{[^}]*\\}", "{id}"))
                    .anyMatch(AGENDA_PATTERN::equals);
            if (isGet && matchesPath)
                return entry.getValue();
        }
        fail("There is no controller method responding to GET " + AGENDA_PATTERN);
        return null;
    }

    private SchoolMember member(Integer id, String username) {
        SchoolMember m = new SchoolMember();
        m.setId(id);
        m.setUsername(username);
        m.setPassword("secret");
        m.setRating(1500);
        return m;
    }

    private ChessCourse course(Integer id, String title) {
        ChessCourse c = new ChessCourse();
        c.setId(id);
        c.setTitle(title);
        return c;
    }

    private Classroom classroom(Integer id, String name, int capacity) {
        Classroom c = new Classroom();
        c.setId(id);
        c.setName(name);
        c.setCapacity(capacity);
        c.setHourlyRate(20.0);
        c.setDemoBoard(true);
        return c;
    }

    private RoomBooking booking(Integer id, Classroom classroom, String start, String end, boolean cancelled,
            SchoolMember teacher, ChessCourse course) {
        RoomBooking b = new RoomBooking();
        b.setId(id);
        b.setClassroom(classroom);
        b.setStartTime(LocalDateTime.parse(start));
        b.setEndTime(LocalDateTime.parse(end));
        b.setCancelled(cancelled);
        b.setBookedBy(teacher);
        b.setCourse(course);
        return b;
    }
}
