import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * This is the backend interface that will integrate with a frontend developer's code that can make
 * use of this functionality. It makes use of a GraphADT to perform shortest path computations.
 */
public class Backend implements BackendInterface {

  private GraphADT<String, Double> graph;

  /*
   * Implementing classes should support the constructor below.
   * @param graph object to store the backend's graph data
   */
  public Backend(GraphADT<String, Double> graph) {
    this.graph = graph;
  }

  /**
   * Loads graph data from a dot file. If a graph was previously loaded, this method should first
   * delete the contents (nodes and edges) of the existing graph before loading a new one.
   *
   * @param filename the path to a dot file to read graph data from
   * @throws IOException if there was any problem reading from this file
   */
  @Override
  public void loadDotFile(String filename) throws IOException {
    // reject blank filename
    if (filename == null || filename.isBlank()) {
      throw new IOException("Filename cannot be null or empty");
    }

    Pattern headerPattern = Pattern.compile("\\s*digraph\\b.*\\{\\s*");

    // create pattern to match
    //   \\s*                               optional leading whitespace
    //   \"(.+?)\"                          source name inside quotes
    //   \\s*->\\s*                         arrow with optional spaces
    //   \"(.+?)\"                          destination name inside quotes
    //   \\s*\\[seconds=                    the "[seconds=" label
    //   ([0-9]{1,9}(?:\\.[0-9]{1,9})?)     weight: 1-9 digits with an optional decimal
    //   \\]\\s*;?\\s*                      closing bracket, optional semicolon, optional trailing
    // whitespace
    Pattern edgePattern =
        Pattern.compile(
            "\\s*\"(.+?)\"\\s*->\\s*\"(.+?)\"\\s*\\[seconds=([0-9]{1,9}(?:\\.[0-9]{1,9})?)\\]\\s*;?\\s*");

    List<String> sources = new ArrayList<>();
    List<String> dests = new ArrayList<>();
    List<Double> times = new ArrayList<>();

    boolean sawHeader = false;
    boolean sawClose = false;

    // read file
    try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
      String line;
      int lineNum = 0;
      while ((line = reader.readLine()) != null) {
        lineNum++;

        // skip blank lines
        if (line.isBlank()) {
          continue;
        }

        // find digraph header
        if (!sawHeader) {
          if (!headerPattern.matcher(line).matches()) {
            throw new IOException("Invalid DOT file: expected 'digraph {' on line " + lineNum);
          }
          sawHeader = true;
          continue;
        }

        // only blank lines afterclosing brace
        if (sawClose) {
          throw new IOException("Invalid DOT file: content after closing '}' on line " + lineNum);
        }

        // closing brace ends the graph
        if (line.trim().equals("}")) {
          sawClose = true;
          continue;
        }

        // skip non edge lines
        if (!line.contains("->")) {
          continue;
        }
        // check against pattern
        Matcher match = edgePattern.matcher(line);
        if (!match.matches()) {
          throw new IOException("Malformed edge on line " + lineNum + ": " + line);
        }
        try {
          times.add(Double.parseDouble(match.group(3)));
        } catch (NumberFormatException e) {
          throw new IOException("Invalid seconds value on line " + lineNum + ": " + line, e);
        }
        sources.add(match.group(1));
        dests.add(match.group(2));
      }
    }

    // throw exception if file is incorrect format
    if (!sawHeader || !sawClose) {
      throw new IOException("Invalid DOT file: missing 'digraph {' header or closing '}'");
    }

    // clear graph
    for (String node : new ArrayList<>(graph.getAllNodes())) {
      graph.removeNode(node);
    }

    // add new edges
    for (int i = 0; i < sources.size(); i++) {
      graph.addNode(sources.get(i));
      graph.addNode(dests.get(i));
      graph.addEdge(sources.get(i), dests.get(i), times.get(i));
    }
  }

  /**
   * Returns a list of all locations in the graph.
   *
   * @return list of all location names
   */
  @Override
  public List<String> getAllLocations() {
    // use getAllNodes from GraphADT
    return new ArrayList<>(graph.getAllNodes());
  }

  /**
   * Return the sequence of locations along the shortest path from start to end, or an empty list if
   * no such path exists.
   *
   * @param start the start of the path
   * @param end the end of the path
   * @return a list with the nodes along the shortest path from start to end, or an empty list if no
   *     such path exists
   */
  @Override
  public List<String> findShortestPathLocations(String start, String end) {
    // use shortestPathNodes from GraphADT and catch exception
    try {
      return graph.shortestPathNodes(start, end);
    } catch (NoSuchElementException error) {
      return new ArrayList<>();
    }
  }

  /**
   * Return the times in seconds between each two nodes on the shortest path from start to end, or
   * an empty list if no such path exists.
   *
   * @param start the start of the path
   * @param end the end of the path
   * @return a list with the times in seconds between two nodes along the shortest path from start
   *     to end, or an empty list if no such path exists
   */
  @Override
  public List<Double> findShortestPathTimes(String start, String end) {
    // get list of nodes on shortest path
    List<String> path = findShortestPathLocations(start, end);
    List<Double> times = new ArrayList<>();

    // get edge weight between each set of nodes
    for (int i = 0; i < path.size() - 1; i++) {
      times.add(graph.getEdge(path.get(i), path.get(i + 1)));
    }
    return times;
  }

  /**
   * Returns the list of locations that can be reached when starting from the provided start, and
   * travelling maxTime in seconds.
   *
   * @param start the location to find the reachable locations from
   * @param maxTime is the maximum time it can take to get from from the start to report a location
   * @return the list of locations that can be reached from start in maxTime or fewer seconds
   * @throws NoSuchElementException if start does not exist
   */
  @Override
  public List<String> getReachableWithin(String start, double maxTime)
      throws NoSuchElementException {
    // catch incorrect start entered
    if (!graph.containsNode(start)) {
      throw new NoSuchElementException("Start location not found: " + start);
    }

    List<String> reachable = new ArrayList<>();

    // loop over all nodes
    for (String location : graph.getAllNodes()) {
      if (location.equals(start)) {
        continue;
      }
      try {
        // check if path is shorter than maxTime
        if (graph.shortestPathCost(start, location) <= maxTime) {
          reachable.add(location);
        }
      } catch (NoSuchElementException error) {
        // no path exists to this location
      }
    }
    return reachable;
  }
}
