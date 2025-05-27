## Project 1.2: Stopocalypse Now

## Department of Advanced Computing Sciences

## Maastricht University

         - CS Year 1 Project
- 1 Transitor Table of contents
- 2 Project Description
   - 2.1 Generic routing engine
      - 2.1.1 Deliverable project structure
      - 2.1.2 Building the project
      - 2.1.3 Starting the routing engine
      - 2.1.4 Interacting with the routing engine
      - 2.1.5 Format of routeStep objects
      - 2.1.6 Format of routeInfo objects
      - 2.1.7 Format of timeString values
      - 2.1.8 Format of point objects
   - 2.2 GUI navigation application
   - 2.3 Closure analysis
- 3 Phasing
   - 3.1 Phase
   - 3.2 Phase
   - 3.3 Phase
- A General Transit Feed Specification (GTFS)
      - Understanding GTFS
      - GeoJSON files
      - Calculating transit times when bus transfers are included
- B Example Routing Engine Sessions


**C Example Routing Engine source files 12**
C.1 **pom.xml**....................................... 12
C.2 **src/main/java/RoutingAlgorithm.java**...................... 13

## 1 Transitor

We live in interesting times. In the era of wars, tariffs, aging populations, etc., government
budgets in Europe are likely to come under pressure, inevitably leading to cuts in public service
funding, including public transport. In this project, you will develop some tools to help public
authorities decide where to cut services while minimising the impact on travellers.

## 2 Project Description

The project has three deliverables:

```
1.A generic routing engine to find a public transport route between two points, given a
dataset on public transport connections in the standard ‘GTFS’ format^1.
```
2. A GUI navigation application for a city of your choice, with three functionalities:
    a)Allow the user to specify a start and end point, and find and display public transport
       routing (including transfers) from the start point to the end point.
b)Allow the user to specify a start point and display a ‘heat map’ of journey times (by
public transport) from that start point to the rest of the city.
    c)Allow the user to specify a bus/train stop as out of service and show the effect of
       this on public transport journey times.
3. For the same city as chosen in 2, an analysis of which public transport stops could most
    appropriately be closed if necessary, presented in the form of a report.

For the second and third deliverable you will need to choose a city to focus on. The city you
choose must be one of the 27 EU capitals; at the end of phase 1 you will need to ‘pitch’ your
city to the examiners to show that you will be able to obtain appropriate data.

(^1) The General Transit Feed Specification (GTFS) is a standard format for public transportation schedules and
associated geographic information. It allows transit agencies to publish their data in a format that can be
used by applications like Google Maps, OpenTripPlanner, and other transit tools.


### 2.1 Generic routing engine

Your routing engine will be a command line tool, written in Java, which will allow the user
to input a start and end location (as latitude and longitude co-ordinates), and a departure
time, and finds the quickest route from the start to the end using public transport (or walking
at 5km/h, assuming that walking is possible ‘as the crow flies’ rather than being affected by
obstacles such as rivers, streets, etc.).

Your engine must be location-agnostic, meaning that the user can provide public transport
information in GTFS format for any location on earth.

Note that it is essential that once your solution is delivered to the client, it works automatically
and out-of-the-box with new GTFS datasets. You will therefore need to carefully plan a testing
and validation strategy, ensuring that your product will work with any standard-compliant
GTFS data (and failing gracefully if given non-compliant data). This will require testing on
various datasets, and generating synthetic test data to ensure edge cases are handled correctly.

#### 2.1.1 Deliverable project structure

Your routing engine will be delivered as a **Git repository** on the in-house Maastricht University
gitlabinstance.^2 We will create your repository for you and will automatically add your group
members. We will periodically take snapshots of each repository as the project progresses.

Your repository must contain all source code and other resources needed to compile and run
the program. Required elements of the repository:

- README.md— repository overview, including a brief description of the software and of
    the layout of its files and folders.
- pom.xml— control file for the Maven Java build tool.
- src/main/java/RoutingAlgorithm.java— entry point to the routing engine, including a
    staticmainfunction. See below for specification of how the routing engine will be started
    and queried.
- src/test/java/— unit tests

See Appendix C for an examplepom.xmlandRoutingEngine.javato get you started.

#### 2.1.2 Building the project

The client expects to be able to build your project by runninggit clone, changing into the
resulting folder, and running the Maven commandmvn compile. Other standard targets such
asmvn cleanare also expected to work as usual.

(^2) The UM gitlab is available at gitlab.maastrichtuniversity.nl.


#### 2.1.3 Starting the routing engine

The client expects to be able to start the routing engine using the standard Maven command
mvn -q exec:java(after a successfulmvn compile). Once started, the routing engine is
expected to run stably until terminated (either by the operator, or because of a fatal error as
specified below) and to interact with the user via the protocols described in section 2.1.4.

#### 2.1.4 Interacting with the routing engine

The routing engine accepts requests on its standard input (“System.in”) and writes responses
to its standard output (“System.out”). Any output from the engine on its standard error
stream (“System.err”) is ignored; debugging and diagnostic information must, therefore, be
sent toSystem.errinstead ofSystem.out.

All requests and responses are formatted as JSON objects, using the “JSON Lines” transport
format (see https://jsonlines.org/). That is, each newline-separated input or output must be a
single JSON object.

See Appendix B for an example session.

Requests to be accepted by the engine are as follows:

- {"load": _filenameString_ }— causes the engine to load GTFS data from the given filename,
    which will point to a readable ZIP file somewhere on the local file system.
       **-** In response, the engine must discard all previously-loaded data and ingest the new
          GTFS dataset.
       **-** If successful, the engine will reply with{"ok":"loaded"}and await further input.
       **-** If an error occurs (e.g. the named file was not found, or contained invalid data,
          or some other problem), the engine will reply with{"error": _errorString_ }, where
_errorString_ is a human-readable message describing the problem.
       **-** Errors during loading are considered fatal: after reporting a loading error, the engine
          should **terminate**.
       **-** The engine must finish loading and be ready for subsequent queries within at most
          **two minutes** of receiving a"load"request. If it takes longer than this, the engine
          is considered to have failed and will likely be abruptly terminated and restarted.
- {"routeFrom": _sourcePoint_ ,"to": _targetPoint_ ,"startingAt": _timeString_ }where both
    _sourcePoint_ and _targetPoint_ are _point_ objects (section 2.1.8) — causes the engine to
       compute and print the **best available** route.
          **-** The engine computes a public transport route between the two points, including
             walking and transfers.


**-** The resulting route will usually, but not always, start and end with a short walk to
    or from the nearest public transport stop from the active GTFS dataset.
**-** If successful, the engine will reply with{"ok":[ _routeStep, routeStep, ..._ ]}, with at
    least one _routeStep_ , formatted as described in section 2.1.5.
**-** The returned route must be the best (i.e. shortest travel time) route the engine can
    produce.
**-** If route computation fails for some reason, the engine should reply with
    {"error": _errorString_ }, where _errorString_ is a human-readable message describing
    the problem.
**-** Errors during routing are _not_ considered fatal: after reporting such an error, the
    engine should continue running normally, awaiting subsequent requests.
**-** The engine must reply to a routing request within at most **two minutes**. If it takes
    longer than this, the engine is considered to have failed and will likely be abruptly
    terminated and restarted.
- Any other JSON input is an erroneous request.
**-** In response, the engine must do nothing except report the error by replying with
{"error": _errorString_ }, where _errorString_ is a human-readable message describing
the problem (for example, _errorString_ could be"Bad request").
**-** These invalid requests are _not_ considered fatal: after reporting such an error, the
engine should continue running normally, awaiting subsequent requests.
- Input that does not conform to JSON syntax is a fatal error: the engine must print
{"error": _errorString_ }, where _errorString_ is a human-readable message describing the
problem (for example, _errorString_ could be"Bad JSON input") and then **terminate**.

#### 2.1.5 Format of routeStep objects

Successful routing between two locations results in an object containing a JSON array of one
or more _routeStep_ JSON objects. Every _routeStep_ in the array must be one of:

- {"mode":"walk", "to": _point_ , "duration": _minutesNumber_ , "startTime": _timeString_ }
    — a step where the traveller is to walk to another point, starting at the given time, and
       taking the given number of minutes. The system always assumes a fixed walking speed of
       5km/h.


- {"mode":"ride", "to": _point_ , "duration": _minutesNumber_ , "startTime": _timeString_ ,
    "stop": _stopNameString_ , "route": _routeInfo_ }— a step where the traveller is to ride
    to another point, starting at the given time, and taking the given number of minutes,
    travelling via the public transport service described by _routeInfo_ (section 2.1.6) and
    arriving at the stop named _stopNameString_.

#### 2.1.6 Format of routeInfo objects

A _routeInfo_ is a JSON object of the form{"operator": _operatorNameString_ , "shortName":
_shortNameString_ , "longName": _longNameString_ , "headSign": _headSignString_ }, where

- _operatorNameString_ isagency_namefromagency.txtin the active GTFS dataset;
- _shortNameString_ isroute_short_namefromroutes.txt;
- _longNameString_ isroute_long_namefromroutes.txt; and
- _headSignString_ istrip_headsignfromtrips.txt.

#### 2.1.7 Format of timeString values

A _timeString_ is a JSON string representing a moment on the 24-hour clock.

**Examples.** Midnight would be"00:00". Noon,"12:00". Fourteen minutes past three in the
afternoon,"15:14".

#### 2.1.8 Format of point objects

A _point_ JSON object has the form{"lat": _latitudeNumber_ , "lon": _longitudeNumber_ }.

**Example.** A _point_ near Maastricht’s “Markt” stop is{"lat":50.851383,"lon":5.69002}.

### 2.2 GUI navigation application

For this deliverable you will need to create a GUI navigation app, in the style of Google Maps,
for your chosen city. The two key features are:

(a) Allowing the user to plan a journey in your city.

(b)Allowing the user to input a location and see a heatmap of public transport journey times
from that location to the rest of the city, and the effect of removing a public transport
stop. The time from entry of the location to display of the heatmap must be no more than
15 seconds.


You should use the routing engine from the first deliverable as the backend for your application,
but some other issues you will need to think about are:

- How to allow the user to specify the start and end points in a more user-friendly way
    than latitude and longitude co-ordinates.
- How to display the route in a way that makes it easy to understand and follow. This
    must include the route being displayed graphically on a map of the chosen city.
- For the second feature, again how to allow the user to specify the location (and the stop
    to be removed if any) in a user-friendly way, and how to scale the colours of your heatmap
    so that it is easy to understand.

### 2.3 Closure analysis

You should write a report analysing which public transport stops can be closed with the lowest
impact on passengers. Your analysis should be algorithmic and quantitative, but precisely
how to conduct it is up to you. You will want to come up with some model for the journeys
passengers want to take, and then use the routing engine from the first deliverable to evaluate
the effect on journey time of removing different stops.

There are a variety of sources you could use to make this model. If your city makes available
ridership data you may be able to base your work on that (but do consider the issue of
connecting journeys). Alternatively, you may be able to find data on population density and
destinations such as shops, schools, workplaces, etc., on which you can base a model of people’s
journeys to work, school, etc. You will need to explain and justify your modelling choices in
the report.

Two outputs that the ‘client’ wants from your report are:

- A list of the three most suitable public transport stops to close
- A map of the city’s public transport stops colour-coded by the impact of their closure.

For a higher grade, you may choose to also address other issues such as cost-benefit analysis or
changes to services rather than changes to stops.

## 3 Phasing

### 3.1 Phase

In this phase, your main task is to select a city, make a preliminary plan for the modelling
methodology you will adopt in your report and ensure that you can obtain appropriate data. For
this phase you must submit a very brief report (maximum 1 page) outlining your methodology


and ‘pitching’ your city by demonstrating that sufficient data is available. If the examiners are
satisfied with your pitch you will be able to continue with your chosen city; otherwise, you will
have to use Amsterdam.

You should also plan the architecture of the technical deliverables, and undertake some
preliminary development. For the first deliverable, you should aim to write code to implement
the command line interface, and to read in GTFS files and store them in an appropriate
database. You should also begin to develop your GUI.

### 3.2 Phase

In this phase you should implement the generic routing engine, and the GUI application with
the route finding feature. At the end of this phase you will give a presentation demonstrating
your application and routing engine, and outlining your planned approach for phase 3.

### 3.3 Phase

In this phase you will complete the remaining parts of the project, in particular part (b) of the
second deliverable and the third deliverable.

The final assessment will consist of the following:

- Automated evaluation of your back-end routing engine, using the interface as described
    above.
- A final presentation in which you describe your application, describe and defend your
    methodology for analysing station closures and present your findings. This will be followed
    by questions from the examiners and a demo of your GUI application.
- A final research report presenting and defending in detail your methodology for analysing
    stop closures, and presenting your findings. Your report should **not** include a detailed
    description of the software produced as the first and second deliverables.


## A General Transit Feed Specification (GTFS)

The primary data format you’ll work with is the General Transit Feed Specification (GTFS).
GTFS is a common format for public transportation schedules and associated geographic
information. It’s used worldwide to power trip planners and transit applications, making public
transport data universally accessible and useful. GTFS helps various stakeholders from transit
agencies to developers and passengers in planning, analyzing, and using public transport more
effectively.

#### Understanding GTFS

GTFS consists of a series of text files (.txt) zipped into a single archive. Each file Models a
particular aspect of the transit system:

- **agency.txt** : Details about the transit agency, including name, URL, and time zone.
- **stops.txt** : Information about individual stops, stations, or areas where vehicles pick up
    or drop off passengers.
- **routes.txt** : Descriptions of routes in terms of long and short names, route type (bus,
    tram, etc.), and route ID linking to other files.
- **trips.txt** : RoutingAlgorithm for each route, including trip IDs and headsigns, linked to schedules and
    sequences of stops.
- **stop_times.txt** : Times that a vehicle arrives at and departs from individual stops for
    each trip.
- **calendar.txt** or **calendar_dates.txt** : Service dates, showing when services are available
    or exceptions occur.
- ... and potentially more, depending on the agency’s data.

GTFS data allows you to map out routes, calculate distances and travel times, and understand
service patterns. In this phase, you’ll develop algorithms to parse GTFS data, find the closest
bus stops, and calculate the fastest routes.

The full specification for GTFS can be found at https://gtfs.org/documentation/schedule/refe
rence/.


#### GeoJSON files

GeoJSON is a standard format for encoding geographic data structures, making it an essential
asset for mapping and spatial analysis. You’ll use this data to identify amenities, shops, tourism
spots, and other points of interest, understanding how they contribute to the socio-economic
landscape of an urban area.

#### Calculating transit times when bus transfers are included

In our example, at some time "start", a user is attempting to travel from alpha to beta by
taking bus b1 to transfer point T, where they exit b1 and board bus b2 for the rest of the trip
to beta.

Informally, the below paragraphs state: You can assume the user will take the buses and
transfers that minimize the time required to get from alpha to beta.

More formally, let us assume we have a function spot(b, pc), which returns the time at which
bus b is at location pc and is undefined if b is never at pc. If we stick to just those (b, pc)
where spot is defined, we can now define:

- wait = spot(b1, alpha) - start where wait >= 0
- t1 = spot(b1, T) - spot(b1, alpha) where t1 > 0
- transfer = spot(b2, T) - spot(b1, T) where wait >= 0
- t2 = spot(b2, beta) - spot(b2, T) where t2 > 0

If we assume that the user will minimize wait, t1, transfer, and t2 (e.g., by not aimlessly riding
the bus around all day) then we can define:

- tot = wait + t1 + transfer + t

Note that tot is a function with 6 parameters (alpha, start, b1, T, b2, beta). In order to find
the shortest travel time you must minimize tot. You will be given alpha, beta, and start, you
can choose any value for the other parameters (b1, T, b2) given the restrictions described
above.

Note that the term "bus" is being used in a technical sense here. For example, if the Number 6
bus stops in alpha at 9:45 and 10:12, they are considered two separate buses for the purposes
of this calculation.

**Start-independent total time:** What if the user does not care when they leave, but just
wants to know the shortest time it takes to get from alpha to beta whenever that may be?


In that case, wait is always 0^3. As before, you will be given alpha and beta. tot is now
obtained by calculating tot over all values of (b1, T, b2) and taking the minimum result.

## B Example Routing Engine Sessions

In the following session transcripts, lines prefixed with “>” are _inputs_ to the engine, and lines
prefixed with “<” are _outputs_ from the engine.

### Missing input file

> {"load":"/dev/null"}
< {"error":"File not found"}
[engine terminates]

### Successful GTFS load

> {"load":"gtfs-amsterdam-202412.zip"}
< {"ok":"loaded"}
[engine awaits next request]

### Non-JSON input

> hello there
< {"error":"Bad JSON input"}
[engine terminates]

### Non-object input, but valid JSON

##### > 1234

< {"error":"Bad request"}
[engine awaits next request]

(^3) This can be best understood as setting start == spot(b1, alpha) in the appropriate equation


### Routing request

Here we imagine some suitable GTFS dataset having been loaded. Note that lines neither
prefixed with “>” nor “<” are run-on-lines. The output format is “JSON Lines”, which is
sensitive to newlines!

> {"routeFrom":{"lat":1,"lon":1},"to":{"lat":2,"lon":2},"startingAt":"08:30"}
< {"ok":[{"mode":"walk","to":{"lat":3,"lon":3},"duration":1,"startTime":"08:30"},
{"mode":"ride","to":{"lat":2,"lon":2},"duration":6,"startTime":"08:35",
"stop":"Hoofdstraat","route":{"operator":"My Bus Company","shortName":"5",
"longName":"Bus number 5","headSign":"Naar Hoofdstraat"}}]}
[engine awaits next request]

## C Example Routing Engine source files

### C.1 pom.xml

<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
xsi:schemaLocation="http://maven.apache.org/POM/4.0.
[http://maven.apache.org/xsd/maven-4.0.0.xsd">](http://maven.apache.org/xsd/maven-4.0.0.xsd">)
<modelVersion>4.0.0</modelVersion>

```
<groupId>nl.maastrichtuniversity.fse.dacs.bcs1600</groupId>
<artifactId>bcs1600</artifactId>
<version>2025</version>
```
```
<properties>
<project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
<maven.compiler.release>23</maven.compiler.release>
<exec.mainClass>RoutingAlgorithm</exec.mainClass>
</properties>
```
```
<dependencyManagement>
<dependencies>
<dependency>
<groupId>org.junit</groupId>
<artifactId>junit-bom</artifactId>
<version>5.11.3</version>
<type>pom</type>
```

```
<scope>import</scope>
</dependency>
</dependencies>
</dependencyManagement>
```
```
<dependencies>
<dependency>
<groupId>com.leastfixedpoint</groupId>
<artifactId>leastfixedpoint-json</artifactId>
<version>1.2</version>
</dependency>
```
```
<dependency>
<groupId>org.junit.jupiter</groupId>
<artifactId>junit-jupiter</artifactId>
<scope>test</scope>
</dependency>
</dependencies>
```
<build>
<plugins>
<plugin>
<artifactId>maven-surefire-plugin</artifactId>
<version>3.5.1</version>
</plugin>
</plugins>
</build>
</project>

### C.2 src/main/java/RoutingAlgorithm.java

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.Map;

import com.leastfixedpoint.json.JSONReader;
import com.leastfixedpoint.json.JSONSyntaxError;
import com.leastfixedpoint.json.JSONWriter;

public class RoutingAlgorithm {


private JSONReader requestReader =
new JSONReader(new InputStreamReader(System.in));
private JSONWriter<OutputStreamWriter> responseWriter =
new JSONWriter<>(new OutputStreamWriter(System.out));

public static void main(String[] args) throws IOException {
new RoutingAlgorithm().run();
}

public void run() throws IOException {
System.err.println("Starting");
while (true) {
Object json;
try {
json = requestReader.read();
} catch (JSONSyntaxError e) {
sendError("Bad JSON input");
break;
} catch (EOFException e) {
System.err.println("End of input detected");
break;
}

```
if (json instanceof Map<?,?>) {
Map<?,?> request = (Map<?,?>) json;
if (request.containsKey("ping")) {
sendOk(Map.of("pong", request.get("ping")));
continue;
}
// ... process other requests here
}
```
sendError("Bad request");
}
}

private void sendOk(Object value) throws IOException {
responseWriter.write(Map.of("ok", value));
responseWriter.getWriter().write('\n');
responseWriter.getWriter().flush();
}

private void sendError(String message) throws IOException {


responseWriter.write(Map.of("error", message));
responseWriter.getWriter().write('\n');
responseWriter.getWriter().flush();
}
}