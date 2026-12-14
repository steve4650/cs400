import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.util.NoSuchElementException;
import java.io.IOException;

public class BackendTests {

    private GraphADT<String, Double> graph;
    private Backend backend;
	private static final String CAMPUS_FILE = "campus.dot";


	//temp folder JUnit creates and deletes for the malformed file test
    @TempDir
    Path tempDir;
	
	/**
     * Builds backend with DijkstraGraph and loads campus.dot
     * @return the backend
     */
    private Backend loadCampusBackend() throws IOException {
        Backend realBackend = new Backend(new DijkstraGraph<>());
        realBackend.loadDotFile(CAMPUS_FILE);
        return realBackend;
    }

    @BeforeEach
    public void setUp() {
        graph = new Graph_Placeholder();
        backend = new Backend(graph);
    }

	/**
     * Integration test: checks that the Frontend's
     * shortest path response contains the correct list of locations and shows the correct total time.
     */
    @Test
    public void testIntegrationShortestPath() throws IOException {
        //build backend and frontend
        Backend realBackend = loadCampusBackend();
        Frontend frontend = new Frontend(realBackend);

        //get response for the path
        String html = frontend.createHTMLShortestPathResponse("Union South", "University St. & Charter St.");

        //check the list matches expected
        assertTrue(html.contains("<ol>"
                + "<li class=\"intermediate-location\">Union South</li>"
                + "<li class=\"intermediate-location\">Computer Sceinces Building</li>"
                + "<li class=\"intermediate-location\">Meiklejohn House</li>"
                + "<li class=\"intermediate-location\">The Crossing</li>"
                + "<li class=\"intermediate-location\">University St. & Charter St.</li>"
                + "</ol>"));

        //check total time matches
        assertTrue(html.contains("Total Time: "));
    }

    /**
     * Integration test: checks that the frontend's reachable-within
     * response lists the correct reachable locations
     */
    @Test
    public void testIntegrationReachableWithin() throws IOException {
        //build frontend and backend
        Backend realBackend = loadCampusBackend();
        Frontend frontend = new Frontend(realBackend);

        //ask for locations within 160 seconds of Union South
        String html = frontend.createHTMLReachableWithinResponse("Union South", 160);

        //result should be an unordered list
        assertTrue(html.contains("<ul>"));
        assertFalse(html.contains("Error:"));

        //5 locations within 160s should be listed
        assertTrue(html.contains("<li class=\"intermediate-location\">Wendt Commons</li>"));
        assertTrue(html.contains("<li class=\"intermediate-location\">Memorial Arch</li>"));
        assertTrue(html.contains("<li class=\"intermediate-location\">Computer Sceinces Building</li>"));
        assertTrue(html.contains("<li class=\"intermediate-location\">Atmospheric & Oceanic Sciences</li>"));
        assertTrue(html.contains("<li class=\"intermediate-location\">Rust-Schreiner Hall</li>"));

        //check no extra locations are included
        assertEquals(5, html.split("<li ", -1).length - 1);
        assertFalse(html.contains("Engineering Hall"));
    }

    /**
     * Integration test: tries to load a malformed DOT file
     * (missing the closing brace). It should throw an IOException.
	 * The frontend should still show results from the original campus graph.
     */
    @Test
    public void testIntegrationInvalidLoad() throws IOException {
        //build backend nad frontend
        Backend realBackend = loadCampusBackend();
        Frontend frontend = new Frontend(realBackend);

        //test malformed file
        Path badFile = tempDir.resolve("bad.dot");
        Files.writeString(badFile, "digraph campus {\n  \"Library\" -> \"Gym\" [seconds=5.0];\n");
        assertThrows(IOException.class, () -> realBackend.loadDotFile(badFile.toString()));

        //original campus graph should be untouched
        assertEquals(271, realBackend.getAllLocations().size());
        assertFalse(realBackend.getAllLocations().contains("Library"));

        //frontend should still find a campus path (146.2s direct edge)
        String html = frontend.createHTMLShortestPathResponse("Union South", "Computer Sceinces Building");
        assertTrue(html.contains("Total Time: 146.2 minutes"));
    }

    /**
     * Integration test: checks that the Frontend shows the correct
     * error messages when there is no path between two real locations, and when the
     * start location does not exist in the graph.
     */
    @Test
    public void testIntegrationNoPathAndUnknownLocation() throws IOException {
        //build backend and frontend
        Backend realBackend = loadCampusBackend();
        Frontend frontend = new Frontend(realBackend);

        //check unreachable locations from Union South
        assertTrue(realBackend.getAllLocations().contains("Nielsen Tennis Stadium"));
        String noPathHtml = assertDoesNotThrow(
                () -> frontend.createHTMLShortestPathResponse("Union South", "Nielsen Tennis Stadium"));
        assertTrue(noPathHtml.contains("No such path was found"));

        //check unknown start location
        String unknownHtml = assertDoesNotThrow(
                () -> frontend.createHTMLReachableWithinResponse("Fake Place", 100));
        assertTrue(unknownHtml.contains("Error: Starting location does not exist."));
    }

    @Test
	/**
	* Tests loadDotFile - loading a non existant file throws exception correctly.
	* Tests getAllLocations returns list of locations.
	*/
    public void roleTest1() {
		assertThrows(IOException.class, () -> backend.loadDotFile("fakeFile.dot"));
 
        List<String> locations = backend.getAllLocations();
        assertEquals(3, locations.size());
        assertTrue(locations.contains("Union South"));
        assertTrue(locations.contains("Computer Sciences and Statistics"));
        assertTrue(locations.contains("Weeks Hall for Geological Sciences"));
	}

    @Test
	/**
	* Tests findShortestPathLocations returns all nodes on path, and empty list if location is missing
	* Tests findShortestPathTimes returns correct times, and empty if location is missing
	*/
    public void roleTest2() {
		//test findShortestPathLocation
		List<String> path = backend.findShortestPathLocations("Union South", "Weeks Hall for Geological Sciences");
        assertEquals(List.of("Union South", "Computer Sciences and Statistics", "Weeks Hall for Geological Sciences"), path);
		
		//test findShortestPathTimes
        List<Double> times = backend.findShortestPathTimes("Union South", "Weeks Hall for Geological Sciences");
        assertEquals(List.of(1.0, 2.0), times);
		
		//test incorrect location entry
        assertTrue(backend.findShortestPathLocations("FakeLocation", "Union South").isEmpty());
        assertTrue(backend.findShortestPathTimes("FakeLocation", "Union South").isEmpty());
	}
	
    @Test
    /**
	* Tests getReachableWithin with variety of inputs
	*/
	public void roleTest3() {
		List<String> reachable = backend.getReachableWithin("Union South", 2);
        assertEquals(List.of("Computer Sciences and Statistics"), reachable);
 
        reachable = backend.getReachableWithin("Union South", 3);
        assertEquals(List.of("Computer Sciences and Statistics", "Weeks Hall for Geological Sciences"), reachable);
 
        assertThrows(NoSuchElementException.class, () -> backend.getReachableWithin("FakeLocation", 10));
    }
	
}
